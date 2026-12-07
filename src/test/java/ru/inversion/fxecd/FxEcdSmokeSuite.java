package ru.inversion.fxecd;

import ru.inversion.fxecd.load.LoadContextFileSmoke;
import ru.inversion.fxecd.load.LoadParametersSmoke;
import ru.inversion.fxecd.load.LoadResultSmoke;
import ru.inversion.fxecd.load.LoadTransactionSmoke;
import ru.inversion.fxecd.load.ProviderResourceSmoke;
import ru.inversion.fxecd.provider.ProviderRegistrySmoke;
import ru.inversion.fxecd.provider.cda.CdaResourceSmoke;

/** Run with the normal Java 8 test classpath. No database or Stage is required. */
public final class FxEcdSmokeSuite {
    public static void main(String[] args) throws Exception {
        AgrModelSmoke.main(args);
        LoadContextFileSmoke.main(args);
        ProviderResourceSmoke.main(args);
        CdaResourceSmoke.main(args);
        LoadTransactionSmoke.main(args);
        LoadResultSmoke.main(args);
        LoadParametersSmoke.main(args);
        ProviderRegistrySmoke.main(args);
        System.out.println("FxEcdSmokeSuite PASS (8 probes)");
    }
}
