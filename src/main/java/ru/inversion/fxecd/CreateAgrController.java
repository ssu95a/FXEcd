package ru.inversion.fxecd;

import javafx.application.Platform;
import javafx.beans.property.Property;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Tab;
import javafx.scene.layout.HBox;
import org.controlsfx.control.CheckListView;
import org.controlsfx.control.IndexedCheckModel;
import org.controlsfx.control.PropertySheet;
import ru.inversion.bicomp.util.RootWindowUtil;
import ru.inversion.dataset.ParametersByName;
import ru.inversion.fx.form.ActionFactory;
import ru.inversion.fx.form.FileChooserDialog;
import ru.inversion.fx.form.JInvFXFormController;
import ru.inversion.fx.form.controls.*;
import ru.inversion.fx.form.controls.sheet.JInvPropertySheet;
import ru.inversion.fx.form.lov.JInvEntityLov;
import ru.inversion.fxcdsale.CDSaleApp;
import ru.inversion.fxcdsale.PCDSale;
import ru.inversion.fxcdsale.SaleTypeEnum;
import ru.inversion.fxcus.cuslov.PCusLOV;
import ru.inversion.utils.Pair;
import ru.inversion.utils.S;
import ru.inversion.utils.dco.Dco;
import ru.inversion.utils.dco.IDco;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static ru.inversion.fxecd.LoaderController.g_finResList;

/**
 * @author  Lora
 */
public class CreateAgrController extends JInvFXFormController<AgrModel>
{
    @FXML
    JInvChoiceBox<AgrModel.PurchaseTypeEnum, AgrModel.PurchaseTypeEnum> purchaseChoiceBox;

    @FXML
    JInvBigDecimalField agrNumField;

    @FXML
    JInvLongField md1IdField;
    @FXML
    JInvTextField md1NameField;

    @FXML
    JInvLongField md2IdField;
    @FXML
    JInvTextField md2NameField;

    @FXML
    JInvRadioButton obrRadio;

    @FXML
    JInvTextField initNumField;

    @FXML
    JInvLongField cusIdField;
    @FXML
    JInvTextField cusNameField;

    @FXML
    JInvTextField edNumPfl;

    @FXML
    JInvTextField goalNameField;
    @FXML
    JInvLongField goalIdField;

    @FXML
    HBox pflHBox;

    @FXML
    JInvTextFieldCUR curField;

    @FXML
    JInvCalendar acceptDateCalendar;
    @FXML
    JInvCalendar dateSignCalendar;
    @FXML
    JInvCalendar firstBgnCalendar;
    @FXML
    JInvCalendar firstEndCalendar;

    // Суммы
    @FXML
    JInvMoneyField monthlySumField;
    @FXML
    JInvMoneyField agrSumField;
    @FXML
    JInvMoneyField premiumField;

    // Коэффиценты
    @FXML
    JInvBigDecimalField discountField;
    @FXML
    JInvButton saveXmlButton;
    @FXML
    JInvButton loadXmlButton;
    @FXML
    JInvButton okButton;
    @FXML
    JInvButton cancelButton;

    @FXML
    JInvTextField uuidField;

    @FXML
    CheckListView finResultCheckList;

    @FXML
    JInvTextArea noteArea;

    @FXML
    JInvButton btCreatePfl;
    @FXML
    JInvButton btChoosePfl;
    @FXML
    JInvButton btClearPfl;

    @FXML
    JInvPropertySheet sheet1;

    @FXML
    JInvTabPane partsTabPane;

    @FXML
    JInvButton addPartButton;

    /* */
    final ParametersByName formParameters = new ParametersByName() {
        @Override
        public Object getParameter( String name )
        {
            if( S.isNullOrEmpty(name) )
                return null;

            switch ( name ) {
                case "IMD1NUM":
                    return md1IdField.getValue();
            }
            return null;
        }
    };

    @Override
    public AgrModel configureDataObject() {
        return new AgrModel();
    }

    /** */
    private void initPartsPane()
    {
        refreshPartsPane();
        ActionFactory.initButton( addPartButton, addPartButton.getType(), this::onAddPart );
    }

    private void refreshPartsPane()
    {
        final AgrModel model = getDataObject();
        if( model.getParts().isEmpty() )
            model.addPart();

        final List<Tab> tabs = new ArrayList<>();
        final Tab firstTab = partsTabPane.getTabs().get(0);

        for( AgrPart part : model.getParts() )
        {
            if( tabs.isEmpty() )
            {
                sheet1.getItems().setAll( AgrPartSheetItem.makeList( part ) );
                firstTab.setText( Integer.toString( part.partNum() ) );
                tabs.add( firstTab );
            }
            else
                tabs.add( createPartTab( part ) );
        }

        partsTabPane.getTabs().setAll( tabs );
        partsTabPane.getSelectionModel().selectFirst();
    }

    private Tab createPartTab( AgrPart part )
    {
        final JInvPropertySheet sheet = new JInvPropertySheet();
        sheet.setMode( PropertySheet.Mode.CATEGORY );
        sheet.setModeSwitcherVisible( false );
        sheet.setSearchBoxVisible( false );
        sheet.getItems().setAll( AgrPartSheetItem.makeList( part ) );

        final Tab tab = new Tab( Integer.toString( part.partNum() ), sheet );
        tab.setClosable( false );
        return tab;
    }

    private void onAddPart( ActionEvent unused )
    {
        final Tab tab = createPartTab( getDataObject().addPart() );
        partsTabPane.getTabs().add( tab );
        partsTabPane.getSelectionModel().select( tab );
    }

    @Override
    protected void init() throws Exception {

        RootWindowUtil.setTitle( this, getBundleString("ECM_CREATE_CONTRACT_PANE_TITLE") );

        initNumField.disableProperty().bind( obrRadio.selectedProperty().not() );

        purchaseChoiceBox.setEnumItems(AgrModel.PurchaseTypeEnum.class);

        final List<String> fl = new ArrayList<>( g_finResList.length );
        for( String s : g_finResList )
             fl.add( ECDBundles.ecdBundle().getString(s) );

        finResultCheckList.getItems( ).addAll( fl );

        ActionFactory.initButton( saveXmlButton, saveXmlButton.getType(), this::saveXml );
        ActionFactory.initButton( loadXmlButton, loadXmlButton.getType(), this::loadXml );

        ActionFactory.initButton( btCreatePfl, btCreatePfl.getType(), this::onCreatePfl );
        ActionFactory.initButton( btChoosePfl, btChoosePfl.getType(), this::onChoosePfl );
        ActionFactory.initButton( btClearPfl , btClearPfl. getType(), this::onClearPfl  );

        initPartsPane();

    }

    /** */
    private void onCreatePfl( ActionEvent unused ) {
        try {

            CDSaleApp.showCreateCDSale(getViewContext(), getTaskContext(), SaleTypeEnum.Buy, new Consumer<PCDSale>() {
                @Override
                public void accept( PCDSale cdSale ) {
                    edNumPfl.setText( cdSale.getCCDSALENUM());
                    getDataObject().setSaleId( cdSale.getICDSALEID() );
                }
            });
        }
        catch( Throwable th ) {
            handleException(th);
        }
    }


    /** */
    private void onChoosePfl( ActionEvent event ) {

        try {

            CDSaleApp.showChooseCDSale(getViewContext(), getTaskContext(), SaleTypeEnum.Buy, new Consumer< PCDSale >() {
                @Override
                public void accept( PCDSale cdSale ) {
                    getDataObject().setSaleId(cdSale.getICDSALEID());
                }
            });
        }
        catch( Throwable th ) {
            handleException(th);
        }
    }


    /** */
    private void onClearPfl( ActionEvent event ) {
        getDataObject().setSaleId(0L);
        edNumPfl.setText ( S.EMPTY_STRING);
    }


    /** */
    private void saveXml(ActionEvent e) {

        FileChooserDialog fcd = new FileChooserDialog("agrmodel.xml");
        File f = fcd.addFilter("XML файлы", "*.xml").title("Выбор файла для сохранения данных").showSaveDialog(getViewContext().getWindow());
        if( f != null ) {

            getData();

            IDco dc = new Dco("XXI_DATA_PARK");
            getDataObject().saveXml(dc);
            dc.saveXml(f);
        }

    }

    /** */
    private void loadXml(ActionEvent e) {

        try {

            FileChooserDialog fcd = new FileChooserDialog("agrmodel.xml");
            File f = fcd.addFilter("XML файлы", "*.xml").title("Выбор файла для загузки данных").showOpenDialog(getViewContext().getWindow());
            if (f != null) {
                final IDco dc = Dco.parseXml(f);
                AgrModel.loadXml(dc, getDataObject() );
                refreshPartsPane();
            }
        }
        catch ( Throwable th ) {
            handleException(th);
        }
    }

    final List<Pair<Property,Property>> bindPairs = new ArrayList<>();

    /** */
    private void bindBidirectional( Property p1, Property p2 ) {
        p2.bindBidirectional(p1);
        //bindPairs.add( Pair.makePair(p2,p1) );
    }

    private void unbindBidirectional(  ) {
        bindPairs.forEach( pair->pair.first.unbindBidirectional(pair.second) );
        bindPairs.clear();
    }

    /** */
    @Override
    protected void bindControls() throws Exception {

        AgrModel agrModel = getDataObject();

        bindBidirectional( agrModel.date(AgrModel.DateTypeEnum.accept), acceptDateCalendar.valueProperty());

        bindBidirectional( agrModel.date( AgrModel.DateTypeEnum.original_date     ), firstBgnCalendar.valueProperty() );
        bindBidirectional( agrModel.date( AgrModel.DateTypeEnum.original_date_end ), firstEndCalendar.valueProperty() );

        bindBidirectional( agrModel.sum( AgrModel.SumTypeEnum.premium ), premiumField.valueProperty());
        bindBidirectional( agrModel.sum( AgrModel.SumTypeEnum.agr     ), agrSumField.valueProperty());
        bindBidirectional( agrModel.sum( AgrModel.SumTypeEnum.monthly ), monthlySumField.valueProperty());

        bindBidirectional( agrModel.coefficient(AgrModel.CoefficientTypeEnum.discount),  discountField.valueProperty() );

        bindBidirectional( agrModel.discountProperty(), discountField.valueProperty() );

        bindBidirectional( agrModel.agrIdProperty(), agrNumField.valueProperty() );

        bindBidirectional( agrModel.mdaIdProperty().asObject(), md2IdField.valueProperty() );

        bindBidirectional( agrModel.cusIdProperty().asObject(), cusIdField.valueProperty() );

        bindBidirectional( agrModel.currencyProperty(), curField.curValueProperty() );

        bindBidirectional( agrModel.uuidProperty(), uuidField.textProperty() );

        bindBidirectional( agrModel.purchaseTypeProperty(),  purchaseChoiceBox.valueProperty() );

        bindBidirectional( agrModel.noteProperty(), noteArea.textProperty());
    }

    /** */
    @Override
    protected void afterInit ()
    {
        Platform.runLater( this::initLovs );
    }

    private void initLovs()
    {
        JInvEntityLov<PMd2,Long> md2Lov = (JInvEntityLov)md2IdField.getLOV();
        md2Lov.setParameters( formParameters );
        md2Lov.bindControl( md2NameField, m->m.getTEMPNAME() );

        JInvEntityLov<PMd1,Long> md1Lov = (JInvEntityLov)md1IdField.getLOV();
        md1Lov.bindControl( md1NameField, m->m.getIMD1NAME() );

        md2Lov.entityValueProperty().addListener(new ChangeListener<PMd2>() {
            @Override
            public void changed(ObservableValue observable, PMd2 oldValue, PMd2 newValue) {

                if( newValue == null )
                    return;

                String aCase = newValue.getCASE();
                pflHBox.setDisable( aCase != null );
                if( aCase != null )
                    edNumPfl.setText(aCase);

                String cur = newValue.getCMDACURISO();

                curField.setDisable( cur != null);
                if( cur != null )
                    curField.setCurValue( cur );

                Long imdapurpose = newValue.getIMDAPURPOSE();

                if( imdapurpose != null )
                {
                    goalIdField.setValue ( imdapurpose );
                    goalNameField.setText( newValue.getPURPOSE() );

                    goalIdField.setDisable(true);
                }
                else
                    goalIdField.setDisable(false);

                if( md1IdField.getValue() == null )
                    md1IdField.setValue( newValue.getIMD2NUMSYS() );
            }
        });


        PCusLOV cusLov = new PCusLOV();
        cusLov.setTaskContext(getTaskContext());
        cusIdField.setLOV (cusLov, true);
        cusLov.bindControl(cusNameField, cus -> cus.getCCUSNAME() );

        JInvEntityLov<PCau,Long> goalLov = (JInvEntityLov)goalIdField.getLOV();
        goalLov.bindControl( goalNameField, g ->g.getCCAUNAME()  );

    }

    /** */
    private void getData()
    {
        final IndexedCheckModel<String> checkModel = finResultCheckList.getCheckModel();
        final StringBuilder sb = new StringBuilder(g_finResList.length);
        for( int i = 0; i < g_finResList.length; i++ )
            sb.append( checkModel.isChecked(i) ? '1' : '0' );

        getDataObject().setFinResult(sb.toString());

    }

    @Override
    protected boolean onOK() {
        getData();
        return super.onOK();
    }
}

