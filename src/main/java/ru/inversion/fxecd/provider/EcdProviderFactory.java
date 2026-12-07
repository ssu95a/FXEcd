package ru.inversion.fxecd.provider;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.inversion.fxecd.provider.cda.CdaProvider;

/** Application-lifetime provider registry. The external loader is not hot-reloaded. */
public class EcdProviderFactory {

    private static volatile Map<String, IEcdProvider> g_providerMap;
    // Keep the loader alive for providers that lazily load classes/resources.
    private static URLClassLoader providerLoader;

    public static final Logger g_logger = LoggerFactory.getLogger(EcdProviderFactory.class);

    private static synchronized void initProviderMap() {
        if (g_providerMap != null)
            return;

        final String bic = System.getProperty("ru.inversion.xxi.BIC");
        final List<URL> urls = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(Paths.get("."), "*.jar")) {
            for (Path entry : stream)
                urls.add(entry.toUri().toURL());
        } catch (IOException | RuntimeException ex) {
            g_logger.error("Error on check add provider", ex);
        }

        final URLClassLoader loader = new URLClassLoader(urls.toArray(new URL[urls.size()]));
        try {
            final Map<String, IEcdProvider> providers = collectProviders(
                    ServiceLoader.load(IEcdProvider.class, loader), bic, isNeedCheckBIC(), new CdaProvider());
            providerLoader = loader;
            // Publish only after discovery and registration complete successfully.
            g_providerMap = providers;
        } catch (RuntimeException | Error ex) {
            try {
                loader.close();
            } catch (IOException | RuntimeException closeEx) {
                if (closeEx != ex)
                    ex.addSuppressed(closeEx);
            }
            throw ex;
        }
    }

    /** Existing discovery order and duplicate-ID precedence are preserved. */
    static Map<String, IEcdProvider> collectProviders(Iterable<IEcdProvider> discovered,
                                                       String bic, boolean checkBic, IEcdProvider builtIn) {
        final Map<String, IEcdProvider> providers = new LinkedHashMap<>();
        for (IEcdProvider provider : discovered) {
            if (checkBic && bic != null) {
                final Collection<String> allowed = provider.getBICList();
                if (allowed != null && !allowed.contains(bic))
                    continue;
            }

            logProviderInfo(provider);
            register(providers, provider);
        }
        register(providers, builtIn);
        for (IEcdProvider provider : providers.values())
            g_logger.info("Provider: {}", provider.getIdentifier());
        return Collections.unmodifiableMap(providers);
    }

    private static void register(Map<String, IEcdProvider> providers, IEcdProvider provider) {
        String id = provider.getIdentifier();
        if (providers.put(id, provider) != null)
            g_logger.warn("Duplicate provider ID: {}. Using last registered provider.", id);
    }

    public static IEcdProvider getProvider(String providerId) {
        initProviderMap();
        return g_providerMap.get(providerId);
    }

    public static Collection<IEcdProvider> getProviderList() {
        initProviderMap();
        return g_providerMap.values();
    }

    private static void logProviderInfo(IEcdProvider provider) {
        final Collection<String> bicList = provider.getBICList();
        g_logger.info("Провайдер загружен: Имя {} БИК {}",
                provider.getName(), bicList == null ? "<none>" : Arrays.toString(bicList.toArray()));
    }

    private static boolean isNeedCheckBIC() {
        return "false".equalsIgnoreCase(System.getProperty("ru.inversion.dev.cda.ignore_check_bic", "false"));
    }
}
