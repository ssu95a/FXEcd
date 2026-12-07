package ru.inversion.fxecd.provider;

import ru.inversion.fxecd.load.LoadContext;
import ru.inversion.utils.dco.IDco;
import java.util.*;

/** Registry policy without discovery from external JARs or a JavaFX Stage. */
public final class ProviderRegistrySmoke {
    public static void main(String[] args) {
        IEcdProvider unrestricted = new P("ANY", null);
        IEcdProvider matching = new P("MATCH", Collections.singleton("123"));
        IEcdProvider excluded = new P("NO", Collections.singleton("999"));
        IEcdProvider first = new P("DUP", null);
        IEcdProvider last = new P("DUP", null);
        IEcdProvider externalCda = new P("CDA", null);
        IEcdProvider builtIn = new P("CDA", Collections.emptyList());
        List<IEcdProvider> providers = Arrays.asList(unrestricted, matching, excluded, first, last, externalCda);

        Map<String, IEcdProvider> map = EcdProviderFactory.collectProviders(providers, "123", true, builtIn);
        require(map.get("ANY") == unrestricted && map.get("MATCH") == matching, "allowed providers");
        require(!map.containsKey("NO"), "BIC filter");
        require(map.get("DUP") == last, "legacy duplicate precedence");
        require(map.get("CDA") == builtIn, "built-in precedence");
        require(new ArrayList<>(map.keySet()).equals(Arrays.asList("ANY", "MATCH", "DUP", "CDA")), "order");
        require(EcdProviderFactory.collectProviders(providers, "123", false, builtIn).containsKey("NO"), "filter disabled");
        require(EcdProviderFactory.collectProviders(providers, null, true, builtIn).containsKey("NO"), "no configured BIC");
        try {
            map.values().clear();
            throw new AssertionError("mutable registry");
        } catch (UnsupportedOperationException expected) {
            // Expected: callers cannot mutate the registry.
        }
        System.out.println("ProviderRegistrySmoke PASS");
    }

    private static final class P implements IEcdProvider {
        private final String id;
        private final Collection<String> bic;
        P(String id, Collection<String> bic) { this.id = id; this.bic = bic; }
        public String getIdentifier() { return id; }
        public String getName() { return id; }
        public String getNote() { return ""; }
        public Collection<String> getBICList() { return bic; }
        public String getVersion() { return "test"; }
        public Iterable<IDco> getIterator(LoadContext ctx, IDco params) { return Collections.emptyList(); }
        public IParametersPane getParametersPane(String action) { return null; }
    }
    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
