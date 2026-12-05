package ru.inversion.fxecd;

import ru.inversion.utils.ResourceBundleFactory;
import ru.inversion.utils.S;

import java.util.ResourceBundle;

public class ECDBundles {

    /** */
    public static ResourceBundle getBundle( String bundle ) {

        if( S.isNullOrEmpty(bundle) )
                return null;

        //if( bundle.indexOf('.') > 0 )
             return ResourceBundleFactory.INSTANCE().getBundle(bundle);

        //return ResourceBundleFactory.INSTANCE().getBundle( bundle, DBBundleControl.INSTANCE() );
    }

    /** */
    public static ResourceBundle getBundle( Class<?> classFor ) {
        return ResourceBundleFactory.INSTANCE().getBundle( classFor );
    }

    /** */
    private final static ResourceBundle ecdBundle = ResourceBundleFactory.INSTANCE().getBundle("ru.inversion.fxecd.res.ecd");

    /** */
    public static ResourceBundle ecdBundle( ) {
        return ecdBundle;
    }
}
