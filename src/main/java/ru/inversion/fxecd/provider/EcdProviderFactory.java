package ru.inversion.fxecd.provider;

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

/** */
public class EcdProviderFactory {

    static private Map<String, IEcdProvider> g_providerMap;

    public static final Logger g_logger = LoggerFactory.getLogger(EcdProviderFactory.class);

    static private void initProviderMap()
    {
        if( g_providerMap == null )
        {
            final String BIC = System.getProperty("ru.inversion.xxi.BIC");

            //g_logger.info("init providerList. bank BIC = {}", BIC);

            final List< URL > urls = new ArrayList<>();
            try( DirectoryStream< Path > stream = Files.newDirectoryStream( Paths.get("."), "*.jar") ) {
                 for( Path entry : stream ) {
                    urls.add(entry.toUri().toURL());
                 }
            } catch (Throwable ex) {
                g_logger.error( "Error on check add provider", ex );
            }

            ServiceLoader<IEcdProvider> loader = ServiceLoader.load(IEcdProvider.class, new URLClassLoader( urls.toArray(new URL[urls.size()])) );

            g_providerMap = new LinkedHashMap<>();

            //IEcdProvider provider = null;

            final boolean needCheckBIC = isNeedCheckBIC();

            for( IEcdProvider provider : loader )
            {
                if( needCheckBIC && BIC != null ) {

                    final Collection<String> bicList = provider.getBICList();

                    if( bicList != null && !bicList.contains(BIC) )
                        continue;
                }

                logProviderInfo( provider );

                g_providerMap.put( provider.getIdentifier(), provider );
            }

            g_providerMap.put( CdaProvider.PROVIDER_ID, new CdaProvider( ) );
//            g_providerMap.put( InvFmtProvider.id, new InvFmtProvider());
//            g_providerMap.put( SgxProvider.id, new SgxProvider() );

            g_logger.info( "providers:" );

            for( IEcdProvider p : g_providerMap.values() ) {
                 g_logger.info( "{}", p.getIdentifier());
            }//end if



        }
    }

    /** */
    public static IEcdProvider getProvider( String providerId ) {
        initProviderMap( );
        return g_providerMap.get(providerId);
    }

    /** */
    public static Collection<IEcdProvider> getProviderList() {
        initProviderMap();
        return g_providerMap.values();
    }

    /** */
    private static void logProviderInfo(IEcdProvider provider)
    {
        String name = provider.getName();
        Collection<String> bicList = provider.getBICList();
        String bicListString = "<none>";
        if( bicList != null )
            bicListString = Arrays.toString( bicList.toArray() );

        g_logger.info( "Провайдер загружен: Имя {} БИК {}", name, bicListString );
    }

    /** */
    private static boolean isNeedCheckBIC( ) {
        return "false".equalsIgnoreCase( System.getProperty("ru.inversion.dev.cda.ignore_check_bic", "false" ) );
    }

}

