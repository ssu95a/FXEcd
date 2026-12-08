package ru.inversion.fxecd.provider.agr;

import ru.inversion.fxecd.AgrModel;
import ru.inversion.fxecd.load.LoadContext;
import ru.inversion.fxecd.provider.IEcdProvider;
import ru.inversion.fxecd.provider.IParametersPane;
import ru.inversion.utils.Checks;
import ru.inversion.utils.dco.Dco;
import ru.inversion.utils.dco.IDco;

import java.util.Collection;
import java.util.Collections;

public class AgrProvider implements IEcdProvider {

    public static final String name = "Inversion CDA form input Format";
    public static final String PROVIDER_ID = "AGR";

    private final IDco prepared;

    public AgrProvider() {
        prepared = null;
    }

    /** Single-operation provider: capture XML before passing work to a worker. */
    public AgrProvider(AgrModel agr) {
        prepared = createDocument(Checks.Require.object(agr, "agr"));
    }

    private static IDco createDocument(AgrModel agr) {
        final IDco dco = new Dco("XXI_DATA_PARK");
        agr.saveXml(dco);
        return dco;
    }

    @Override
    public String getIdentifier() {
        return PROVIDER_ID;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getNote() {
        return null;
    }

    @Override
    public Collection<String> getBICList() {
        return null;
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public IParametersPane getParametersPane(String ICdaActionDescr) {
        return null;
    }

    @Override
    public Iterable<IDco> getIterator( LoadContext context, IDco properties ) {

        if (prepared != null)
            return Collections.singletonList(prepared);

        final AgrModel agr = Checks.Require.object(context.parameters().getAgr(), "agr");
        return Collections.singletonList(createDocument(agr));
    }

}
