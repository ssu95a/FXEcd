package ru.inversion.fxecd;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import ru.inversion.bicomp.util.RootWindowUtil;
import ru.inversion.dataset.ArrayDataSet;
import ru.inversion.dataset.fx.DSFXAdapter;
import ru.inversion.fxecd.provider.EcdProviderFactory;
import ru.inversion.fxecd.provider.IEcdProvider;
import ru.inversion.fx.form.ActionFactory;
import ru.inversion.fx.form.FXFormLauncher;
import ru.inversion.fx.form.JInvFXBrowserController;
import ru.inversion.fx.form.action.ActionBuilder;
import ru.inversion.fx.form.controls.JInvTable;
import ru.inversion.fx.form.controls.JInvToolBar;
import ru.inversion.icons.IconDescriptorBuilder;
import ru.inversion.icons.enums.FontAwesome;
import ru.inversion.utils.U;

import static ru.inversion.dataset.IDataSet.InsertRowModeEnum.LAST;
import static ru.inversion.fx.form.AbstractBaseController.FormModeEnum.*;
import static ru.inversion.fx.form.ActionFactory.ActionTypeEnum.*;

/**
 *
 * @author  ssu
 * @since   Fri Jun 01 16:27:42 MSK 2018
 */
public class ViewPrvdListController extends JInvFXBrowserController
{
    @FXML private JInvTable<IEcdProvider> tbPrvdList;
    @FXML private JInvToolBar toolBar;

    private final ArrayDataSet<IEcdProvider> dsPrvdList = new ArrayDataSet<>( IEcdProvider.class );

    /** */
    @Override
    protected void init() throws Exception
    {
        RootWindowUtil.setTitle( this, getBundleString ("PRVD_LIST_TITLE") );

        EcdProviderFactory.getProviderList().forEach( p->dsPrvdList.insertRow( p, LAST, false ) );

        DSFXAdapter.bind ( dsPrvdList, tbPrvdList, null, false);

        initToolBar( );

        Platform.runLater( ()->dsPrvdList.setCurrentRowNum(0) );
    }

    /** */
    private void initToolBar ()
    {
        toolBar.getItems().addAll(
            ActionFactory.createButton(
                new ActionBuilder()
                    .handler( this::prvdPrefs )
                    .setActionType( CONFIG )
                    //.icon(IconDescriptorBuilder.of(FontAwesome.fa_file_text_o))
                    .toolTipText(getBundleString("PRP.VALUE.VM_EDIT.TITLE"))
                .build()
            ),
            ActionFactory.createButton(
                new ActionBuilder()
                    .handler( this::settings )
                    .icon(IconDescriptorBuilder.of(FontAwesome.fa_eraser))
                    .toolTipText(getBundleString("PRP.VALUE.VM_DEL.TITLE"))
                .build()
            )
        );

    }

    /** */
    private void prvdPrefs( ActionEvent e ) {
        try {

            final IEcdProvider selected = dsPrvdList.getCurrentRow();
            if (selected == null)
                return;
            final String prvdId = selected.getIdentifier();

            if( prvdId != null )
                new FXFormLauncher<>( getTaskContext (), getViewContext (), ViewI2IController.class, ECDBundles.ecdBundle() )
                    .dialogMode (VM_SHOW )
                        .initProperties(U.toMap("CPROV_ID", prvdId ))
                            .modal( true )
                        .show( );


        }
        catch( Throwable th ) {
            handleException(th);
        }
    }

    /** */
    private void settings( ActionEvent e ) {

    }
}

