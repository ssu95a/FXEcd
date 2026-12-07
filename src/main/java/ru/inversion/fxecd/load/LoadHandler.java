package ru.inversion.fxecd.load;

import ru.inversion.datacall.IDataCall;
import ru.inversion.datacall.SQLCallBuilder;
import ru.inversion.dataset.SQLDataSet;
import ru.inversion.fxecd.PEcdRet;
import ru.inversion.fx.app.es.JInvErrorService;
import ru.inversion.tc.TaskContext;
import ru.inversion.utils.dco.IDco;

import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.Iterator;
import java.util.Optional;
import java.util.function.Consumer;

import static ru.inversion.fxecd.ECDMain.defXml;

/** */
public class LoadHandler {

    private final TaskContext tc;
    private final LoadContext loadContext;
    private final IDco        parameters;
    private final IDataCall   callLoader ;

    private final String      xmlParameters;

    private final Consumer<String> listener;

    /** */
    private LoadHandler( LoadContext loadContext, IDco parameters, Consumer<String> listener )
    {
        this.tc            = loadContext.taskContext();
        this.loadContext   = loadContext;
        this.parameters    = parameters;
        this.listener      = listener;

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

    private void load(Iterator<IDco> dataIter) throws Exception {
        final PrintWriter logWriter   = loadContext.log( );

        boolean isCreateEcdXml = parameters.e("create_ecd_xml").getOrDefault(0) == 1;

        //ID Портфеля покупки, из выбранного на форме
        final Optional<Long> op_saleId = parameters.single("sale_id").map( d->d.value(Long.class) );

        //Подставлять внешний ID как текущий
        boolean isUsedExtId = parameters.e("use_ext_id").getOrDefault( Boolean.class, Boolean.FALSE );

        while( dataIter.hasNext() )
        {
            final IDco x = dataIter.next();
            final String s_num = x.single( "identifier", IDco::<String>value ).orElse(null);

            listener.accept( s_num );

            String xmlAgr = null;

            try {

                logWriter.println("Загрузка договора: " + s_num );

                op_saleId.ifPresent( id->x.setIfExists( "sale_id", id ) );

                if( isUsedExtId )
                {
                    x.single("external_id").map( IDco::<String>value ).ifPresent(new Consumer< String >() {
                        @Override
                        public void accept( String s ) {
                            try {
                                x.a("NCDAAGRID").set( Long.parseLong(s) );
                            }
                            catch( Exception ignored ) {
                            }
                        }
                    });
                }

                xmlAgr = x.asXml( );

                // Сохраняем файл с XML-договором
                if( isCreateEcdXml )
                    loadContext.saveXml( s_num, xmlAgr );

                logWriter.println( "send CDA to DB: identifier = {" + s_num + "} ..." );

                Integer
                     ret =
                        callLoader
                            //.set( "CDATA_XML",      new ByteArrayInputStream( x.asBytes(StandardCharsets.UTF_8) )  )
                            .set("CDATA_XML", xmlAgr)
                            .set("PRVD_ID", loadContext.provider().getIdentifier())
                            .set("PARAMETERS_XML", xmlParameters)
                        .execute()
                            .getReturnValue();

                     new SQLDataSet<>( tc, PEcdRet.class ).queryAllRows().execute().forEach( p -> logWriter.println( p.getCTEXT() ), null );

                if( ret != null && ret == 0 )
                {
                    tc.commit();

                    logWriter.println( "   COMMIT" );
                    logWriter.println( "   Результат : ОК" );
                    logWriter.println( "   Информация: " + callLoader.get("RESULT_INFO") );

                    loadContext.okIncrement();

                    continue;
                }
                else
                {
                    tc.rollback();

                    logWriter.println( "   ROLLBACK" );
                    logWriter.println( "   Результат : ERROR" );
                    logWriter.println( "   Информация: " + callLoader.get("RESULT_INFO") );
                }
            }
            catch( Throwable th ) {
                tc.rollback();
                throw th;
            }

            loadContext.saveBadXml( s_num, xmlAgr );
        }//end for
    }

    /** */
    public static void load( LoadContext loadContext, IDco parameters, Consumer<String> listener ) throws Exception {
        LoadHandler lh = new LoadHandler( loadContext, parameters, listener );
        lh.load();
    }
}
