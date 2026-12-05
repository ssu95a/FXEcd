package ru.inversion.fxecd;

import javafx.util.Callback;
import ru.inversion.fx.form.JInvFXFormController;
import ru.inversion.fx.form.controls.*;
import javafx.fxml.FXML;
import ru.inversion.fx.form.lov.JInvEntityLov;

/**
 * @author  ssu
 * @since   Fri Jun 01 16:27:48 MSK 2018
 */
public class EditI2IController extends JInvFXFormController<PI2I>
{  

    @FXML JInvTextField CI_ID;
    @FXML JInvTextField CNAME;
    @FXML JInvTextField CE_ID;

    /** */
    @Override
    protected void init () throws Exception 
    {
        super.init ();

        CNAME.setReadOnly(true);

        final PI2I pi2i = this.getDataObject();

        JInvEntityLov<PItem,Long> lov = new JInvEntityLov<>( PItem.class );
        lov.setTaskContext    ( getTaskContext() );
        lov.setNativeQueryName( pi2i.getCltlgId().name() );
        lov.bindControl(CNAME, new Callback<PItem, Object>() {
            @Override
            public Object call(PItem p) {
                return p.getNAME();
            }
        });
        //lov.setQueryAlias     ( "a" );

        CI_ID.setLOV( lov );
        CI_ID.setValidateFromLOV(false);

        //new ActionBuilder().toolTipText().title().icon().
    }

    @Override
    protected boolean onOK() {
        return super.onOK();
    }
}

