package ru.inversion.fxecd;

import javafx.application.Platform;
import javafx.beans.property.Property;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Tab;
import javafx.scene.layout.HBox;
import javafx.stage.Window;
import javafx.stage.WindowEvent;
import org.controlsfx.control.CheckListView;
import org.controlsfx.control.IndexedCheckModel;
import org.controlsfx.control.PropertySheet;
import ru.inversion.bicomp.util.RootWindowUtil;
import ru.inversion.dataset.ParametersByName;
import ru.inversion.fx.form.*;
import ru.inversion.fx.form.action.JInvParallelAction;
import ru.inversion.fx.form.controls.*;
import ru.inversion.fx.form.controls.sheet.JInvPropertySheet;
import ru.inversion.fx.form.lov.AbstractLovBase;
import ru.inversion.fx.form.lov.ILov;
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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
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
    JInvLongField pflIdField;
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
    JInvTabPane partsTabPane;

    @FXML
    JInvButton addPartButton;

    @FXML
    JInvButton delPartButton;

    private boolean restoringModel;
    private PortfolioLov portfolioLov;
    private String portfolioCase;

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

        initPartsPane();

    }

    // Same view and sale type as ChooseCDSaleController.
    // The form owns its TaskContext; this method owns only JDBC query resources.
    private String lookupPortfolioName(Long id) {
        try (PreparedStatement ps = getTaskContext().getConnection().prepareStatement(
                "SELECT CCDSALENUM FROM V_CDSALE WHERE ICDSALEID = ? AND ICDSALETYPE = ?")) {
            ps.setLong(1, id);
            ps.setInt(2, SaleTypeEnum.Buy.toInt());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    return null;
                String name = rs.getString(1);
                if (rs.next())
                    throw new IllegalStateException("Неоднозначный ID портфеля: " + id);
                return name == null ? S.EMPTY_STRING : name;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Ошибка проверки портфеля " + id, ex);
        }
    }

    private void showPortfolioName(Long id, String name) {
        edNumPfl.setText((id == null || id == 0L) && portfolioCase != null
                ? portfolioCase : name);
    }

    private boolean acceptPortfolio(AgrModel target, PCDSale sale) {
        if (sale == null || target != getDataObject() || pflHBox.isDisabled()
                || loading || loadCommitted)
            return false;
        Long id = sale.getICDSALEID();
        String name = id == null || id <= 0L ? null : lookupPortfolioName(id);
        if (name == null) {
            Alerts.info(getViewContext(), "Портфель", "Недопустимый портфель",
                    "Портфель покупки не найден: " + id);
            return false;
        }

        // Update the field even when the LOV already holds the chosen ID.
        portfolioLov.setValue(id);
        pflIdField.setValue(id);
        showPortfolioName(id, name);
        return true;
    }

    private final class PortfolioLov extends AbstractLovBase<Long> {
        PortfolioLov() {
            setTitle("Выбор портфеля");
            setCheck(this::checkPortfolio);
        }

        @Override
        public void showChoiceList(ViewContext vc, String filterString,
                                   BiConsumer<Boolean, ILov<Long>> callback) {
            final AgrModel target = getDataObject();
            // The corporate API reports successful choices only, not cancellation.
            CDSaleApp.showChooseCDSale(vc, CreateAgrController.this.getTaskContext(),
                    SaleTypeEnum.Buy, (Consumer<PCDSale>) sale -> {
                        boolean accepted = false;
                        try {
                            accepted = acceptPortfolio(target, sale);
                        } catch (Throwable ex) {
                            handleException(ex);
                        }
                        if (callback != null)
                            callback.accept(accepted, this);
                    });
        }

        @Override
        public boolean checkValue(Long id) {
            return checkPortfolio(id, true);
        }

        @Override
        public boolean checkValue(Long id, boolean doSetValue) {
            // Validate imported and edited values even if the LOV has a cached ID.
            return checkPortfolio(id, doSetValue);
        }

        private boolean checkPortfolio(Long id, Boolean doSetValue) {
            boolean empty = id == null || id == 0L;
            String name = empty ? S.EMPTY_STRING : id < 0L ? null : lookupPortfolioName(id);
            if (name == null) {
                if (Boolean.TRUE.equals(doSetValue))
                    edNumPfl.setText(S.EMPTY_STRING);
                // Keep the invalid imported/typed ID visible for correction.
                return false;
            }
            if (Boolean.TRUE.equals(doSetValue)) {
                setValue(id);
                showPortfolioName(id, name);
            }
            return true;
        }
    }

    private boolean verifyPortfolio(Long id) {
        try {
            if (portfolioLov.checkValue(id, true))
                return true;
        } catch (RuntimeException ex) {
            edNumPfl.setText(S.EMPTY_STRING);
            handleException(ex);
            return false;
        }
        Alerts.info(getViewContext(), "Портфель", "Недопустимый портфель",
                "Портфель покупки с ID " + id + " не найден. Исправьте ID или очистите поле."
                + (pflHBox.isDisabled() ? " Выбор ограничен макетом." : ""));
        if (!pflHBox.isDisabled())
            pflIdField.requestFocus();
        return false;
    }

    private void refreshPortfolioName() {
        edNumPfl.setText(S.EMPTY_STRING);
        try {
            portfolioLov.checkValue(pflIdField.getValue(), true);
        } catch (RuntimeException ex) {
            handleException(ex);
        }
    }

    /** */
    private void onCreatePfl(ActionEvent unused) {
        try {
            final AgrModel target = getDataObject();
            CDSaleApp.showCreateCDSale(getViewContext(), getTaskContext(), SaleTypeEnum.Buy,
                    (Consumer<PCDSale>) sale -> {
                        try {
                            acceptPortfolio(target, sale);
                        } catch (Throwable ex) {
                            handleException(ex);
                        }
                    });
        } catch (Throwable th) {
            handleException(th);
        }
    }

    /** */
    private void saveXml(ActionEvent e) {

        FileChooserDialog fcd = new FileChooserDialog("agrmodel.xml");
        File f = fcd.addFilter("XML файлы", "*.xml").title("Выбор файла для сохранения данных").showSaveDialog(getViewContext().getWindow());
        if( f != null )
        {
            getFXEntity().commit();
            if (!verifyPortfolio(getDataObject().getSaleId()))
                return;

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

            portfolioCase = null;
            edNumPfl.setText(S.EMPTY_STRING);
            pflHBox.setDisable(false);
            curField.setDisable(false);
            goalIdField.setDisable(false);

            setDataObject(loaded);
            getFXEntity().resetBaseEntity(loaded);
            // Reuse resolved product metadata without overwriting imported fields.
            if (md2IdField.getLOV() instanceof JInvEntityLov) {
                JInvEntityLov<PMd2, Long> lov = (JInvEntityLov) md2IdField.getLOV();
                PMd2 product = lov.entityValueProperty().getValue();
                if (product != null && Objects.equals(product.getIMDANUM(), loaded.getMdaId())) {
                    portfolioCase = product.getCASE();
                    pflHBox.setDisable(portfolioCase != null);
                    curField.setDisable(product.getCMDACURISO() != null);
                    goalIdField.setDisable(product.getIMDAPURPOSE() != null);
                }
            }
            refreshPartsPane();
        } finally {
            restoringModel = false;
        }

        // Programmatic FXEntity replacement does not guarantee LOV validation.
        verifyPortfolio(loaded.getSaleId());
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
        portfolioLov = new PortfolioLov();
        pflIdField.setLOV(portfolioLov, true);
        pflIdField.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (!Objects.equals(newValue, portfolioLov.getValue()))
                edNumPfl.setText(S.EMPTY_STRING);
        });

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
                    portfolioCase = null;
                    pflHBox.setDisable(false);
                    curField.setDisable(false);
                    goalIdField.setDisable(false);
                    refreshPortfolioName();
                    return;
                }

                portfolioCase = newValue.getCASE();
                pflHBox.setDisable(portfolioCase != null);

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

                refreshPortfolioName();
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
    private boolean loading;
    private boolean loadCommitted;

    // Do not let the framework close or kill the form session while the separate
    // loading session is executing a database operation.
    private final EventHandler<WindowEvent> savingCloseGuard = event -> {
        if (loading)
            event.consume();
    };

    @Override
    protected boolean onOK() {
        // Programmatic RET_OK closes through the framework and may reenter onOK.
        if (loadCommitted)
            return true;
        if (loading)
            return false;
        if (loadOutcomeUnknown) {
            Alerts.info(getViewContext(), "Загрузка договора", "Результат неизвестен",
                    "Не повторяйте загрузку до проверки БД.");
            return false;
        }

        // Capture the form state on the FX thread. The worker must not read
        // controls, FXEntity or the mutable agreement model.
        getFXEntity().commit();
        final AgrModel model = getDataObject();
        if (!verifyPortfolio(model.getSaleId()))
            return false;
        final AgrProvider provider = new AgrProvider(model);
        final LoadParameters parameters = new LoadParameters();
        parameters.setFinResultParameters(getFinResult());
        parameters.setDateBuy(acceptDateCalendar.getValue());
        parameters.setPflId(model.getSaleId());

        final IDco options = new Dco("X");
        parameters.initValues(options);
        final IDco payload = options.e("XXI_DATAPACK");
        final Window window = Objects.requireNonNull(getViewContext().getWindow(), "form window");

        final AtomicBoolean entered = new AtomicBoolean();
        final JInvParallelAction action = new JInvParallelAction(event -> {
            entered.set(true);
            load(parameters, provider, options, payload, window);
        }, this);

        // JInvAction may report dispatch errors through its exception handler
        // instead of throwing them from handle().
        action.setExceptionHandler(error -> Platform.runLater(() -> {
            if (!entered.get() && loading) {
                try {
                    removeWaitAction(action);
                } finally {
                    completeLoad(window, null, null, error);
                }
            } else {
                handleException(error);
            }
        }));

        loading = true;
        window.addEventFilter(WindowEvent.WINDOW_CLOSE_REQUEST, savingCloseGuard);
        try {
            action.handle();
        } catch (RuntimeException | Error ex) {
            if (!entered.get()) {
                try {
                    removeWaitAction(action);
                } finally {
                    completeLoad(window, null, null, ex);
                }
            } else {
                handleException(ex);
            }
        }
        // Keep the form open until the transaction outcome is known.
        return false;
    }

    private void load(LoadParameters parameters, AgrProvider provider,
                      IDco options, IDco payload, Window window) {
        LoadResult result = null;
        String summary = null;
        Throwable failure = null;

        try {
            if (Platform.isFxApplicationThread())
                throw new IllegalStateException("Загрузка договора должна выполняться вне FX Application Thread");
            try (TaskContext tc = new TaskContext();
                 LoadContext lc = new LoadContext(tc, parameters, provider)) {
                result = LoadHandler.loadResult(lc, options, payload, s -> {});
                summary = lc.makeSummarizeInfo() + result.describe();
            }
        } catch (Throwable ex) {
            failure = ex;
        }

        // Resources are closed before delivering the result to the UI.
        final LoadResult completed = result;
        final String message = summary;
        final Throwable error = failure;
        Platform.runLater(() -> completeAfterWait(window, completed, message, error));
    }

    private void completeAfterWait(Window window, LoadResult result, String summary, Throwable failure) {
        if (getState() != StateEnum.WAIT) {
            completeLoad(window, result, summary, failure);
            return;
        }

        // The worker can enqueue its result before JInvAction removes WAIT.
        // Wait for that transition instead of closing a still-busy controller.
        stateProperty().addListener(new ChangeListener<StateEnum>() {
            @Override
            public void changed(ObservableValue<? extends StateEnum> observable,
                                StateEnum oldState, StateEnum newState) {
                if (newState != StateEnum.WAIT) {
                    stateProperty().removeListener(this);
                    Platform.runLater(() -> completeLoad(window, result, summary, failure));
                }
            }
        });
    }

    private void completeLoad(Window window, LoadResult result, String summary, Throwable failure) {
        if (!loading)
            return;

        // Record the confirmed result before reporting errors or closing.
        loadCommitted = result != null && result.isSingleCommitted();
        loadOutcomeUnknown = (result != null &&
                (result.getStatus() == LoadResult.Status.UNKNOWN ||
                 (!loadCommitted && result.getCommitted() > 0)))
                || (result == null && failure instanceof Error);

        try {
            if (window.isShowing()) {
                if (result != null) {
                    String message = summary == null ? result.describe() : summary;
                    if (failure != null)
                        message += "\nОшибка завершения операции: " + failure;
                    Alerts.info(getViewContext(),
                            ECDBundles.ecdBundle().getString("ECM_IMPORT_PANE_TITLE"),
                            "Результаты загрузки", message);
                } else if (failure != null) {
                    handleException(failure);
                }
            }
        } finally {
            loading = false;
            window.removeEventFilter(WindowEvent.WINDOW_CLOSE_REQUEST, savingCloseGuard);
        }

        if (loadCommitted && window.isShowing())
            close(FormReturnEnum.RET_OK);
    }
}
