package ru.inversion.fxecd.load;

import ru.inversion.datacall.IDataCall;
import ru.inversion.datacall.SQLCallBuilder;
import ru.inversion.dataset.SQLDataSet;
import ru.inversion.fxecd.PEcdRet;
import ru.inversion.tc.TaskContext;
import ru.inversion.utils.dco.IDco;

import java.io.PrintWriter;
import java.util.Iterator;
import java.util.Optional;
import java.util.function.Consumer;

import static ru.inversion.fxecd.ECDMain.defXml;

/** */
public class LoadHandler {

    private final TaskContext tc;
    private final LoadContext loadContext;
    private final IDco        parameters;
    private final IDco        options;
    private final IDataCall   callLoader ;

    private final String      xmlParameters;

    private final Consumer<String> listener;
    private final LoadResult result;

    /** */
    private LoadHandler( LoadContext loadContext, IDco options, IDco parameters, Consumer<String> listener, LoadResult result )
    {
        this.tc            = loadContext.taskContext();
        this.loadContext   = loadContext;
        this.parameters    = parameters;
        this.options       = options;
        this.listener      = listener;
        this.result        = result;

        this.xmlParameters = parameters.asXml();

        this.callLoader    = SQLCallBuilder.NEW(tc).url(defXml).name("load").build();
    }

    /** */
    private void load( ) throws Exception
    {
        final Iterable<IDco> data = loadContext.provider().getIterator( loadContext, parameters );
        withIterator(data, this::load);
    }

    @FunctionalInterface
    interface IteratorAction {
        void run(Iterator<IDco> iterator) throws Exception;
    }

    /** The returned traversal belongs to this load, not the provider instance. */
    static void withIterator(Iterable<IDco> data, IteratorAction action) throws Exception {
        try (AutoCloseable source = closeable(data)) {
            final Iterator<IDco> iterator = data.iterator();
            try (AutoCloseable cursor = iterator == data ? null : closeable(iterator)) {
                action.run(iterator);
            }
        }
    }

    private static AutoCloseable closeable(Object value) {
        return value instanceof AutoCloseable ? (AutoCloseable) value : null;
    }

    /** Prefer client options in the envelope; legacy providers may put them in the payload. */
    static Optional<IDco> clientOption(IDco options, IDco parameters, String name) {
        Optional<IDco> value = options.single(name);
        return value.isPresent() || options == parameters ? value : parameters.single(name);
    }

    private void load(Iterator<IDco> dataIter) throws Exception {
        final PrintWriter logWriter   = loadContext.log( );

        boolean isCreateEcdXml = clientOption(options, parameters, "create_ecd_xml")
                .map(d -> d.getOrDefault(0)).orElse(0) == 1;

        //ID Портфеля покупки, из выбранного на форме
        final Optional<Long> op_saleId = clientOption(options, parameters, "sale_id").map(d -> d.value(Long.class));

        //Подставлять внешний ID как текущий
        boolean isUsedExtId = clientOption(options, parameters, "use_ext_id")
                .map(d -> d.getOrDefault(Boolean.class, Boolean.FALSE)).orElse(Boolean.FALSE);

        while( dataIter.hasNext() )
        {
            final IDco x = dataIter.next();
            final String s_num = x.single( "identifier", IDco::<String>value ).orElse(null);

            listener.accept( s_num );

            logWriter.println("Загрузка договора: " + s_num);
            op_saleId.ifPresent(id -> x.setIfExists("sale_id", id));

            if (isUsedExtId) {
                x.single("external_id").map(IDco::<String>value).ifPresent(value -> {
                    try {
                        x.a("NCDAAGRID").set(Long.parseLong(value));
                    } catch (Exception ignored) {
                        // Preserve the legacy external identifier policy.
                    }
                });
            }

            final String xmlAgr = x.asXml();
            if (isCreateEcdXml)
                loadContext.saveXml(s_num, xmlAgr);

            logWriter.println("send CDA to DB: identifier = {" + s_num + "} ...");

            // Parameter preparation must not roll back an unrelated transaction.
            callLoader.set("CDATA_XML", xmlAgr)
                      .set("PRVD_ID", loadContext.provider().getIdentifier())
                      .set("PARAMETERS_XML", xmlParameters);

            final LoadTransaction.Outcome outcome = LoadTransaction.run(() -> {
                Integer ret = callLoader.execute().getReturnValue();
                String info = callLoader.get("RESULT_INFO");
                SQLDataSet<PEcdRet> results = new SQLDataSet<>(tc, PEcdRet.class);
                try (AutoCloseable resource = closeable(results)) {
                    results.queryAllRows().execute().forEach(p -> logWriter.println(p.getCTEXT()), null);
                }
                return new LoadTransaction.Reply(ret, info);
            }, tc::commit, tc::rollback);

            result.record(outcome);
            // The database outcome is final before any reporting or file I/O.
            switch (outcome.state) {
                case COMMITTED:
                    loadContext.okIncrement();
                    logWriter.println("   COMMIT");
                    logWriter.println("   Результат : ОК");
                    break;
                case REJECTED:
                    loadContext.saveBadXml(s_num, xmlAgr);
                    logWriter.println("   ROLLBACK");
                    logWriter.println("   Результат : ERROR");
                    break;
                case UNKNOWN:
                case FAILED:
                    throw outcome.failure;
                default:
                    throw new AssertionError(outcome.state);
            }
            logWriter.println("   Информация: " + outcome.reply.info);
        }//end for
    }

    /** */
    public static void load( LoadContext loadContext, IDco parameters, Consumer<String> listener ) throws Exception {
        LoadResult result = loadResult(loadContext, parameters, listener);
        if (result.getStatus() == LoadResult.Status.UNKNOWN)
            throw new IllegalStateException("Результат транзакции неизвестен. Не повторяйте загрузку до проверки БД.", result.getFailure());
        if (result.getFailure() != null)
            throw result.getFailure();
    }

    /** Explicit result, including committed contracts even when a later step fails. */
    public static LoadResult loadResult(LoadContext loadContext, IDco parameters, Consumer<String> listener) {
        return loadResult(loadContext, parameters, parameters, listener);
    }

    /** Client-only options and the unchanged server/provider payload have distinct roots. */
    public static LoadResult loadResult(LoadContext loadContext, IDco options, IDco parameters,
                                        Consumer<String> listener) {
        final LoadResult result = new LoadResult();
        try {
            if (loadContext.taskContext().getConnection().getAutoCommit())
                throw new IllegalStateException("Загрузка требует autoCommit=false");
            LoadHandler lh = new LoadHandler(loadContext, options, parameters, listener, result);
            try (AutoCloseable resource = closeable(lh.callLoader)) {
                lh.load();
            }
        } catch (Exception ex) {
            result.fail(ex);
        }
        return result;
    }
}
