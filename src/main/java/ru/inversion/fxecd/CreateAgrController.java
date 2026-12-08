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
import ru.inversion.fx.form.*;
import ru.inversion.fx.form.controls.*;
import ru.inversion.fx.form.controls.sheet.JInvPropertySheet;
import ru.inversion.fx.form.lov.JInvEntityLov;
import ru.inversion.fxcdsale.CDSaleApp;
import ru.inversion.fxcdsale.PCDSale;
import ru.inversion.fxcdsale.SaleTypeEnum;
import ru.inversion.fxcus.cuslov.PCusLOV;
import ru.inversion.fxecd.load.LoadContext;
import ru.inversion.fxecd.load.LoadHandler;
import ru.inversion.fxecd.load.LoadParameters;
import ru.inversion.fxecd.load.LoadResult;
import ru.inversion.fxecd.provider.agr.AgrProvider;
import ru.inversion.tc.TaskContext;
import ru.inversion.utils.S;
import ru.inversion.utils.dco.Dco;
import ru.inversion.utils.dco.IDco;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
    JInvTabPane partsTabPane;

    @FXML
    JInvButton addPartButton;

    @FXML
    JInvButton delPartButton;

    private boolean restoringModel;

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

    @Override
    protected IFXEntity createFXEntity() throws Exception {
        return new FXEntity<>( getDataObject() );
    }

    /** */
    private void initPartsPane()
    {
        ActionFactory.initButton( addPartButton, addPartButton.getType(), this::onAddPart );
        ActionFactory.initButton( delPartButton, delPartButton.getType(), this::onDelPart );
        refreshPartsPane();
    }

    private void refreshPartsPane()
    {
        final AgrModel model = getDataObject();
        if( model.getParts().isEmpty() )
            model.addPart();

        final List<Tab> tabs = new ArrayList<>();
        for( AgrPart part : model.getParts() )
            tabs.add( createPartTab( part ) );

        final List<Tab> oldTabs = new ArrayList<>( partsTabPane.getTabs() );
        partsTabPane.getTabs().setAll( tabs );
        oldTabs.forEach( this::releasePartTab );
        partsTabPane.getSelectionModel().selectFirst();
        updatePartActions();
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
        tab.setUserData( part );
        return tab;
    }

    private void onAddPart( ActionEvent unused )
    {
        final Tab tab = createPartTab( getDataObject().addPart() );
        partsTabPane.getTabs().add( tab );
        partsTabPane.getSelectionModel().select( tab );
        updatePartActions();
    }

    private void onDelPart( ActionEvent unused )
    {
        final AgrModel model = getDataObject();
        final Tab tab = partsTabPane.getSelectionModel().getSelectedItem();
        if( tab == null || !(tab.getUserData() instanceof AgrPart) || model.getParts().size() <= 1 )
            return;

        final AgrPart part = (AgrPart) tab.getUserData();
        if( !Alerts.yesNo( getViewContext(), "Удаление части", "Удалить часть № " + part.partNum() + "?" ) )
            return;

        // A confirmation dialog may run a nested FX event loop.
        if( model != getDataObject() || !partsTabPane.getTabs().contains( tab ) )
            return;

        if( model.removePart( part ) )
        {
            partsTabPane.getTabs().remove( tab );
            releasePartTab( tab );
            updatePartActions();
        }
    }

    private void releasePartTab( Tab tab )
    {
        if( tab.getContent() instanceof JInvPropertySheet )
            ((JInvPropertySheet) tab.getContent()).getItems().clear();

        tab.setContent( null );
        tab.setUserData( null );
    }

    private void updatePartActions()
    {
        delPartButton.setDisable( getDataObject().getParts().size() <= 1 );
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

    private void acceptPortfolio(AgrModel target, PCDSale sale) {
        if (sale == null || target != getDataObject() || pflHBox.isDisable())
            return;
        target.setSaleId(sale.getICDSALEID());
        edNumPfl.setText(sale.getCCDSALENUM());
    }

    private void showPortfolioId(AgrModel model) {
        Long id = model.getSaleId();
        edNumPfl.setText(id == null || id == 0L ? S.EMPTY_STRING : id.toString());
    }

    /** */
    private void onCreatePfl( ActionEvent unused ) {
        try {

            final AgrModel target = getDataObject();
            CDSaleApp.showCreateCDSale(getViewContext(), getTaskContext(), SaleTypeEnum.Buy,
                    (Consumer<PCDSale>) sale -> acceptPortfolio(target, sale));
        }
        catch( Throwable th ) {
            handleException(th);
        }
    }


    /** */
    private void onChoosePfl( ActionEvent event ) {

        try {

            final AgrModel target = getDataObject();
            CDSaleApp.showChooseCDSale(getViewContext(), getTaskContext(), SaleTypeEnum.Buy,
                    (Consumer<PCDSale>) sale -> acceptPortfolio(target, sale));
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
        if( f != null )
        {
            getFXEntity().commit();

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
                final AgrModel loaded = AgrModel.loadXml( dc );

                restoreModel(loaded);
            }
        }
        catch ( Throwable th ) {
            handleException(th);
        }
    }

    private void restoreModel(AgrModel loaded) {
        // IDs belong to the imported model; labels and the system filter are UI state.
        restoringModel = true;
        try {
            if (!Objects.equals(md2IdField.getValue(), loaded.getMdaId())) {
                md1IdField.setValue(null);
                md1NameField.setText(S.EMPTY_STRING);
                md2NameField.setText(S.EMPTY_STRING);
            }
            if (!Objects.equals(cusIdField.getValue(), loaded.getCusId()))
                cusNameField.setText(S.EMPTY_STRING);
            if (!Objects.equals(goalIdField.getValue(), loaded.getGoalId()))
                goalNameField.setText(S.EMPTY_STRING);

            pflHBox.setDisable(false);
            curField.setDisable(false);
            goalIdField.setDisable(false);

            setDataObject(loaded);
            getFXEntity().resetBaseEntity(loaded);
            showPortfolioId(loaded);
            // Reuse already resolved LOV metadata only; do not query or overwrite imported fields.
            if (md2IdField.getLOV() instanceof JInvEntityLov) {
                JInvEntityLov<PMd2, Long> lov = (JInvEntityLov) md2IdField.getLOV();
                PMd2 product = lov.entityValueProperty().getValue();
                if (product != null && Objects.equals(product.getIMDANUM(), loaded.getMdaId())) {
                    pflHBox.setDisable(product.getCASE() != null);
                    curField.setDisable(product.getCMDACURISO() != null);
                    goalIdField.setDisable(product.getIMDAPURPOSE() != null);
                    if (product.getCASE() != null && (loaded.getSaleId() == null || loaded.getSaleId() == 0L))
                        edNumPfl.setText(product.getCASE());
                }
            }
            refreshPartsPane();
        } finally {
            restoringModel = false;
        }
    }

    private <V> void bind( String name, Property<V> editorProperty ) {
        editorProperty.bindBidirectional( getFXEntity().<V>getProperty( name ) );
    }

    @Override
    protected void bindControls() throws Exception {

        super.bindControls();

        bind( "acceptDate", acceptDateCalendar.valueProperty() );
        bind( "originalDate", firstBgnCalendar.valueProperty() );
        bind( "originalDateEnd", firstEndCalendar.valueProperty() );

        bind( "premium", premiumField.valueProperty() );
        bind( "agrSum", agrSumField.valueProperty() );
        bind( "monthlySum", monthlySumField.valueProperty() );
        bind( "discount", discountField.valueProperty() );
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

                if (restoringModel)
                    return; // A programmatic model replacement must not apply product defaults.

                if (newValue == null) {
                    if (pflHBox.isDisable())
                        showPortfolioId(getDataObject());
                    pflHBox.setDisable(false);
                    curField.setDisable(false);
                    goalIdField.setDisable(false);
                    return;
                }

                String aCase = newValue.getCASE();
                if (aCase == null && pflHBox.isDisable())
                    showPortfolioId(getDataObject());
                pflHBox.setDisable(aCase != null);
                if (aCase != null)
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
    private String getFinResult( )
    {
        final IndexedCheckModel<String> checkModel = finResultCheckList.getCheckModel();
        final StringBuilder sb = new StringBuilder(g_finResList.length);
        for( int i = 0; i < g_finResList.length; i++ )
            sb.append( checkModel.isChecked(i) ? '1' : '0' );

        return sb.toString();
    }

    private boolean loadOutcomeUnknown;

    @Override
    protected boolean onOK() {
        if (loadOutcomeUnknown) {
            Alerts.info(getViewContext(), "Загрузка договора", "Результат неизвестен", "Не повторяйте загрузку до проверки БД.");
            return false;
        }
        getFXEntity().commit();
        return load();
    }


    /** */
    private boolean load( )
    {
        IDco dco = new Dco("X");

        LoadParameters lp = new LoadParameters();
        lp.setFinResultParameters( getFinResult() );
        lp.setAgr( getDataObject() );
        lp.setDateBuy( acceptDateCalendar.getValue() );
        lp.setPflId  ( dataObject.getSaleId() );
        lp.initValues(dco);

        LoadResult result = null;
        try (TaskContext tc = new TaskContext();
             LoadContext lc = new LoadContext(tc, lp, new AgrProvider()))
        {
            result = LoadHandler.loadResult(lc, dco, dco.e("XXI_DATAPACK"), s -> {});
            loadOutcomeUnknown = result.getStatus() == LoadResult.Status.UNKNOWN;
            final String summarizeInfo = lc.makeSummarizeInfo() + result.describe();

            Platform.runLater ( ()->
                    {
                        Alerts.info(
                                getViewContext(),
                                ECDBundles.ecdBundle().getString("ECM_IMPORT_PANE_TITLE"),
                                "Результаты загрузки",
                                summarizeInfo
                        );
                    }
            );

            return result.isSingleCommitted();

        } catch( Throwable th ) {
            handleException(th);
            // A cleanup/reporting failure cannot undo an already committed contract.
            return result != null && result.isSingleCommitted();
        }
    }


}

