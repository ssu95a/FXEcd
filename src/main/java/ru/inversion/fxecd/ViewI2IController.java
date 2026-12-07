package ru.inversion.fxecd;

import javafx.fxml.FXML;
import javafx.scene.control.Separator;
import ru.inversion.dataset.IDataSet;
import ru.inversion.dataset.XXIDataSet;
import ru.inversion.dataset.fx.DSFXAdapter;
import ru.inversion.fxecd.provider.cda.CdaProvider;

import ru.inversion.fx.form.*;
import ru.inversion.fx.form.controls.*;

import static ru.inversion.fx.form.ActionFactory.ActionTypeEnum.*;

/**
 *
 * @author  ssu
 * @since   Fri Jun 01 16:27:42 MSK 2018
 */
public class ViewI2IController extends JInvFXBrowserController 
{
    @FXML private JInvTable<PI2I> ECD_I2I;   
    @FXML private JInvToolBar     toolBar;

    private JInvComboBox< EcdCtlgEnum, EcdCtlgEnum > comboboxCtlg = new JInvComboBox<>();
    private JInvLabel   labelCtlg = new JInvLabel();

    private final XXIDataSet<PI2I> dsECD_I2I = new XXIDataSet<>( PI2I.class );

    /** */
    private void initDataSet() throws Exception
    {
        dsECD_I2I.setTaskContext( getTaskContext() );
        dsECD_I2I.set("CPROV_ID", getInitParameter("CPROV_ID") );
    }

    /** */
    @Override
    protected void init() throws Exception
    {
        setTitle( getBundleString ("TITLE_MAPPING_SETTINGS") );

        labelCtlg.setText( getBundleString("LABEL_MAPPING_SETTINGS_CTLG") );

        comboboxCtlg.setLabel( labelCtlg );
        comboboxCtlg.getItems().addAll( EcdCtlgEnum.values() );
        comboboxCtlg.valueProperty().addListener(( observable, oldValue, newValue ) -> {
            if (newValue == null)
                return;
            dsECD_I2I.nativeQueryName( newValue.name());
            ECD_I2I.executeQuery();
        });

        initDataSet();
        DSFXAdapter<PI2I> dsfx = DSFXAdapter.bind (dsECD_I2I, ECD_I2I, null, false); 
        dsfx.setEnableFilter( true, "vI2I", "dI2I" );

        initToolBar( );

        ECD_I2I.setToolBar( toolBar);
        ECD_I2I.setAction ( CREATE, (a)->doOperation(FormModeEnum.VM_INS ) );
        ECD_I2I.setAction ( UPDATE, (a)->doOperation(FormModeEnum.VM_EDIT) );
        ECD_I2I.setAction ( DELETE, (a)->doOperation(FormModeEnum.VM_DEL ) );
        ECD_I2I.setAction ( ActionFactory.ActionTypeEnum.REFRESH,(a)->doRefresh() );

        doRefresh();

    }

    /** */
    private void doRefresh ()
    {
        ECD_I2I.executeQuery ();
    }

    /** */
    private void initToolBar ()
    {
        toolBar.setStandartActions( CREATE, UPDATE, DELETE, REFRESH );
        
//        toolBar.getItems ().add (ActionFactory.createButton(ActionFactory.ActionTypeEnum.SETTINGS, (a) -> JInvMainFrame.showSettingsPane ()));
        toolBar.getItems().addAll ( new Separator(), labelCtlg, comboboxCtlg );

        comboboxCtlg.setSelectedValue( EcdCtlgEnum.IDENT_DOC );
    }

    /** */
    private void doOperation ( JInvFXFormController.FormModeEnum mode )
    {
        PI2I p = null;

        switch (mode) {
            case VM_INS:
                if (!canInsertMapping() || comboboxCtlg.getValue() == null)
                    return;
                p = new PI2I ();
                p.setCltlgId( comboboxCtlg.getValue() );
                break;
            case VM_EDIT:
            case VM_SHOW:
            case VM_DEL:
                p = dsECD_I2I.getCurrentRow ();
                break;
        }

        if (p != null) 
            new FXFormLauncher<> (getTaskContext (), getViewContext (), EditI2IController.class, ECDBundles.ecdBundle() )
                .dataObject (p)
                .dialogMode (mode)
                .initProperties (getInitProperties ())
                .callback (this::doFormResult)    
                .modal (true)
                .show ();
    }

    /** def.xml PI2I.insert has a literal CDA provider ID in both dialects. */
    private boolean canInsertMapping() {
        if (CdaProvider.PROVIDER_ID.equals(getInitParameter("CPROV_ID")))
            return true;
        Alerts.info(getViewContext(), "Настройка соответствий", "Вставка недоступна",
                "Существующий SQL вставки поддерживает только поставщика CDA.");
        return false;
    }

    /** */
    private void doFormResult ( JInvFXFormController.FormReturnEnum ok, JInvFXFormController<PI2I> dctl )
    {
        if (JInvFXFormController.FormReturnEnum.RET_OK == ok)
        {
            switch (dctl.getFormMode ()) 
            {
                case VM_INS:
                    if (!canInsertMapping())
                        return;
                    dsECD_I2I.insertRow (dctl.getDataObject (), IDataSet.InsertRowModeEnum.AFTER_CURRENT, true);
                    break;
                case VM_EDIT:                
                    dsECD_I2I.updateCurrentRow (dctl.getDataObject ());
                    break;
                case VM_DEL:
                    dsECD_I2I.removeCurrentRow ();
                    break;
                default:
                    break;
            }                
        }    
        ECD_I2I.requestFocus ();
    }        
}

