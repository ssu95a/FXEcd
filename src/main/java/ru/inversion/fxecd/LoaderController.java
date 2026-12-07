package ru.inversion.fxecd;

import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.Pane;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;
import org.controlsfx.control.CheckListView;
import org.controlsfx.control.IndexedCheckModel;
import ru.inversion.bicomp.util.RootWindowUtil;
import ru.inversion.fxcdsale.CDSaleApp;
import ru.inversion.fxcdsale.PCDSale;
import ru.inversion.fxcdsale.SaleTypeEnum;
import ru.inversion.fxecd.load.LoadContext;
import ru.inversion.fxecd.load.LoadHandler;
import ru.inversion.fxecd.load.LoadParameters;
import ru.inversion.fxecd.load.LoadResult;
import ru.inversion.fxecd.provider.EcdProviderFactory;
import ru.inversion.fxecd.provider.IEcdProvider;
import ru.inversion.fxecd.provider.IParametersPane;
import ru.inversion.tc.TaskContext;
import ru.inversion.fx.form.*;
import ru.inversion.fx.form.action.JInvParallelAction;
import ru.inversion.fx.form.controls.*;
import ru.inversion.fx.form.lov.JInvDirectoryChooserLov;
import ru.inversion.fx.form.lov.JInvFileChooserLov;


import ru.inversion.utils.S;
import ru.inversion.utils.dco.Dco;
import ru.inversion.utils.dco.IDco;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;


/**
 * @author  Lora
 */
public class LoaderController extends JInvFXFormController<LoadParameters>
{

    @FXML
    JInvTextField edAgrFile;

    @FXML
    JInvTextField edLogFile;

    @FXML
    JInvTextField edErrDir;

    @FXML
    JInvComboBox< IEcdProvider,IEcdProvider > cbFormat;

    @FXML
    Pane prvdSettingsPane;

    private IParametersPane providerSettings;
    private IEcdProvider settingsProvider;

    @FXML
    JInvButton btCreatePfl;
    @FXML
    JInvButton btChoosePfl;
    @FXML
    JInvButton btClearPfl;

    @FXML
    JInvButton btStart;

    @FXML
    JInvTextField edNumPfl;

    @FXML
    JInvCalendar dateBuy;

    @FXML
    JInvCheckBox chMakeWork;

    @FXML
    JInvCheckBox chIgnoreCheckJur;

    @FXML
    CheckListView<String> lcFinRes;

    @FXML
    JInvTextField edCurrentAgrNum;

    @FXML
    ProgressBar progressBar;

    final public static String[] g_finResList = {
        "LABEL_SUM_DEBT","LABEL_SUM_CURRENT_PERCENTS","LABEL_OVERDUE_BACKLOG",
        "LABEL_SUM_OVERDUE_PROCENTS","LABEL_PERCENTS_ON_OVERDUE","LABEL_OVERDUE_ON_OVERDUE_PERCENTS",
        "LABEL_SUM_DOOMAGE","LABEL_DOOMAGE_ON_PROCENT","LABEL_SUM_COMMISSION"
    };

    @Override
    protected LoadParameters configureDataObject( ) {
        final LoadParameters lp = new LoadParameters();
        lp.setDateBuy( LocalDate.now() );
        return lp;
    }

    @Override
    protected void init () throws Exception 
    {
        RootWindowUtil.setTitle( this, getBundleString("FRAME_TITLE") );

        final List<String> fl = new ArrayList<>( g_finResList.length );
        for( String s : g_finResList )
             fl.add( ECDBundles.ecdBundle().getString(s) );

        lcFinRes.getItems( ).addAll( fl );

        final StringConverter<String> sc = new StringConverter< String >() {
            @Override
            public String toString( String s ) {
                if(S.isNullOrEmpty(s))
                    return S.EMPTY_STRING;
                final int index = s.lastIndexOf('.');
                if(index == -1)
                    return s + ".log";
                String name = s.substring(0, index);
                return name + ".log";
            }
            @Override
            public String fromString( String s ) {
                return s;
            }
        };

        final JInvFileChooserLov
              xmlChooserLov = new JInvFileChooserLov ( );
              xmlChooserLov.setProperty("chooser_identifier","ecd.xml");
              xmlChooserLov.showSaveProperty().set(false);
              xmlChooserLov.getExtensionFilters().add( new FileChooser.ExtensionFilter("XML файл с договором в инво-формате","*.xml") );

        edAgrFile.setLOV( xmlChooserLov, false );
        edAgrFile.textProperty().addListener(new ChangeListener< String >() {
            @Override
            public void changed( ObservableValue< ? extends String > observable, String unused, String text ) {
                edLogFile.setText( sc.toString( text ) );
            }
        });

        final JInvFileChooserLov
              logChooserLov = new JInvFileChooserLov ( );
              logChooserLov.showSaveProperty().set(true);
              logChooserLov.getExtensionFilters().add( new FileChooser.ExtensionFilter("Log загрузки договором в инво-формате","*.log") );

        edLogFile.setLOV( logChooserLov, false );

        final JInvDirectoryChooserLov errChooserLov = new JInvDirectoryChooserLov();
        xmlChooserLov.valueProperty().addListener(new ChangeListener<File>() {
            @Override
            public void changed(ObservableValue<? extends File> observable, File oldValue, File newValue) {
                if (newValue == null)
                    return;
                File parentFile = newValue.getParentFile();
                if( parentFile == null )
                    parentFile = newValue;
                edErrDir.setText( parentFile.toPath().resolve("err").toString() );
            }
        });

        edErrDir.setLOV( errChooserLov, false );

        cbFormat.setConverter(new StringConverter< IEcdProvider >() {
            @Override
            public String toString( IEcdProvider p ) { return p == null ? "" : p.getName();}
            @Override
            public IEcdProvider fromString( String s ) { return null;}
        });
        cbFormat.getItems().addAll( EcdProviderFactory.getProviderList() );
        cbFormat.getSelectionModel().selectedItemProperty().addListener(new ChangeListener< IEcdProvider >() {
            @Override
            public void changed( ObservableValue< ? extends IEcdProvider > observable, IEcdProvider oldValue, IEcdProvider newValue ) {
                prvdSettingsPane.getChildren().clear();
                providerSettings = null;
                settingsProvider = null;
                if (newValue != null) {
                    providerSettings = newValue.getParametersPane(null);
                    if (providerSettings != null) {
                        Pane pane = providerSettings.toPane();
                        if (pane != null)
                            prvdSettingsPane.getChildren().add(pane);
                    }
                    settingsProvider = newValue;
                }
            }
        });

        Platform.runLater(() -> {
            if (cbFormat.getValue() == null && !cbFormat.getItems().isEmpty())
                cbFormat.setSelectedValue(cbFormat.getItems().get(0));
        });

        initToolBar();

        LoadParameters lp = getDataObject();

        dateBuy.valueProperty().bindBidirectional( lp.dateBuyProperty() );
        chMakeWork.selectedProperty().bindBidirectional( lp.makeWorkProperty() );
        chIgnoreCheckJur.selectedProperty().bindBidirectional( lp.ignoreJurDublProperty() );
        Bindings.bindBidirectional(lp.providerIdProperty(), cbFormat.valueProperty(), new StringConverter< IEcdProvider >() {
            @Override
            public String toString( IEcdProvider prvd ) {
                return prvd == null ? null : prvd.getIdentifier();
            }
            @Override
            public IEcdProvider fromString( String providerId ) {
                return EcdProviderFactory.getProvider(providerId);
            }
        });

        edCurrentAgrNum.setReadOnly( true );

    }

    /** */
    private void initToolBar()
    {
        edNumPfl.setReadOnly(true);
        ActionFactory.initButton( btCreatePfl, btCreatePfl.getType(), this::onCreatePfl );
        ActionFactory.initButton( btChoosePfl, btChoosePfl.getType(), this::onChoosePfl );
        ActionFactory.initButton( btClearPfl , btClearPfl. getType(), this::onClearPfl  );
    }

    @Override
    protected Integer getSSCODE() {
        return 138;
    }

    /** */
    private void onCreatePfl( ActionEvent unused ) {
        try {

            CDSaleApp.showCreateCDSale(getViewContext(), getTaskContext(), SaleTypeEnum.Buy, new Consumer<PCDSale>() {
                @Override
                public void accept( PCDSale cdSale ) {
                    LoadParameters lp = getDataObject();
                    edNumPfl.setText ( cdSale.getCCDSALENUM());
                    lp.setPflId      ( cdSale.getICDSALEID() );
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
                    LoadParameters lp = getDataObject();
                    edNumPfl.setText ( cdSale.getCCDSALENUM());
                    lp.setPflId      ( cdSale.getICDSALEID() );
                }
            });
        }
        catch( Throwable th ) {
            handleException(th);
        }
    }

    /** */
    private void onClearPfl( ActionEvent event ) {
        LoadParameters lp = getDataObject();
        edNumPfl.setText ( S.EMPTY_STRING);
        lp.setPflId      ( null );
    }

    /** */
    private void getParameters( LoadParameters lp )
    {
        Path path = Paths.get( edAgrFile.getText() );
        if( Files.isRegularFile(path) )
            lp.setAgrFile( path );
        else
            throw new IllegalStateException("Выбранный файл для загрузки не подходит, т.к. не существует или не является файлов (мб директория выбрана)");

        path = Paths.get( edLogFile.getText() );
        lp.setLogFile( path );

        path = Paths.get( edErrDir.getText() );
        lp.setBadXmlDirectory(path);

        final IndexedCheckModel<String> checkModel = lcFinRes.getCheckModel();
        final StringBuilder sb = new StringBuilder(g_finResList.length);
        for( int i = 0; i < g_finResList.length; i++ )
            sb.append( checkModel.isChecked(i) ? '1' : '0' );

        lp.setFinResultParameters( sb.toString() );

//        if( getDataObject().getPflId() != null )
//            lp. .e("sale_id").set( getDataObject().getPflId() );

    }

    /** */
    private void onStart(TaskContext tc, LoadParameters parameters, IEcdProvider provider, IDco dco) {
        final AtomicReference<String> current = new AtomicReference<>();
        final AtomicBoolean updateQueued = new AtomicBoolean();
        try (LoadContext lc = new LoadContext(tc, parameters, provider)) {
            final LoadResult result = LoadHandler.loadResult(lc, dco, dco.e("XXI_DATAPACK"), s -> {
                current.set(s);
                if (updateQueued.compareAndSet(false, true))
                    Platform.runLater(() -> {
                        updateQueued.set(false);
                        edCurrentAgrNum.setText(current.get());
                    });
            });

            if (result.getStatus() == LoadResult.Status.UNKNOWN)
                loadOutcomeUnknown = true;

            final String summarizeInfo = lc.makeSummarizeInfo() + result.describe();
            Platform.runLater(() -> Alerts.info(
                    getViewContext(),
                    ECDBundles.ecdBundle().getString("ECM_IMPORT_PANE_TITLE"),
                    "Результаты загрузки",
                    summarizeInfo));

        } catch (Throwable th) {
            Platform.runLater(() -> handleException(th));
        } finally {
            Platform.runLater(() -> {
                progressBar.setProgress(0.0);
                loading = false;
            });
        }
    }

    private volatile boolean loadOutcomeUnknown;
    private boolean loading;

    @Override
    protected boolean onOK() {
        if (loading)
            return false;
        if (loadOutcomeUnknown) {
            Alerts.info(getViewContext(), "Загрузка договоров", "Результат неизвестен", "Не повторяйте загрузку до проверки БД.");
            return false;
        }

        // All controls and provider settings are read on the FX thread.
        getParameters(getDataObject());
        final LoadParameters parameters = getDataObject().snapshot();
        final IEcdProvider provider = cbFormat.getValue();
        if (provider == null || provider != settingsProvider)
            throw new IllegalStateException("Не выбран поставщик данных");
        final IDco dco = new Dco("X");
        parameters.initValues(dco);
        if (providerSettings != null)
            providerSettings.getParameters(dco);
        // Ensure the server subtree exists before handing the document to the worker.
        dco.e("XXI_DATAPACK");
        final TaskContext tc = getTaskContext();

        loading = true;
        progressBar.setProgress(-1);
        try {
            final JInvParallelAction action = new JInvParallelAction(
                    e -> onStart(tc, parameters, provider, dco), this);
            action.handle();
        } catch (RuntimeException | Error ex) {
            loading = false;
            progressBar.setProgress(0.0);
            throw ex;
        }
        return false;
    }

    /** */
    private boolean loadOutcomeUnknown;

    @Override
    protected boolean onOK() {
        if (loadOutcomeUnknown) {
            Alerts.info(getViewContext(), "Загрузка договоров", "Результат неизвестен", "Не повторяйте загрузку до проверки БД.");
            return false;
        }

        getParameters( getDataObject() );

        progressBar.setProgress(-1);

        final JInvParallelAction a = new JInvParallelAction( this::onStart, this );
        a.handle();

        return false;
    }

    /*
    public void getFinResParameters( IDco dco ) {

        final StringBuilder sb = new StringBuilder(10);

        sb.append( FINRES_DEBT ? '1' : '0' );
        sb.append( FINRES_OVERDUE ? '1' : '0' );
        sb.append( FINRES_CURRENT_PERCENTS ? '1' : '0' );
        sb.append( FINRES_OVERDUE_PERCENTS ? '1' : '0' );
        sb.append( FINRES_CURRENT_PERCENTS_ON_OVERDUE ? '1' : '0' );
        sb.append( FINRES_OVERDUE_PERCENTS_ON_OVERDUE ? '1' : '0' );
        sb.append( FINRES_PENNY_MAIN ? '1' : '0' );
        sb.append( FINRES_PENNY_PROCENT ? '1' : '0' );
        sb.append( FINRES_COMISSION ? '1' : '0' );

        IDco dc1  = dco.e("XXI_DATAPACK").e("CDA_PARAMETERS");
        IDco item = dc1.append("parameter");
        item.a("name").set("fin_res_sum");
        item.set( sb.toString() );
    }
    */
}