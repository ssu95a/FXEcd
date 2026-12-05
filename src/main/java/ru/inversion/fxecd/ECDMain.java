package ru.inversion.fxecd;

import javafx.scene.Scene;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.control.cell.TextFieldTreeCell;
import javafx.stage.Stage;
import javafx.util.Pair;
import ru.inversion.annotation.StartClass;
import ru.inversion.annotation.StartMethod;
import ru.inversion.bicomp.stringconverter.PairKeyStringConverter;
import ru.inversion.bicomp.util.BaseAppUtil;
import ru.inversion.fx.app.BaseApp;
import ru.inversion.fx.app.es.JInvErrorService;
import ru.inversion.fx.app.property.PropertiesTypeEnum;
import ru.inversion.fx.form.FXFormLauncher;
import ru.inversion.fx.form.ViewContext;
import ru.inversion.tc.TaskContext;
import ru.inversion.utils.U;

import java.lang.reflect.Method;
import java.net.URL;
import java.util.*;

import static ru.inversion.fx.app.property.PropertiesTypeEnum.PRP;
import static ru.inversion.fx.form.AbstractBaseController.FormModeEnum.VM_INS;
import static ru.inversion.fx.form.AbstractBaseController.FormModeEnum.VM_SHOW;

/**
 * Пусковой класс модуля
 *
 * "Загрузчик цессий"
 *
 * @author Sulimoff on 01.06.2018.
 */
@StartClass(description = "Модуль загрузчик договоров цессий")
public class ECDMain extends BaseApp {

    final public static URL defXml = ECDMain.class.getResource("plsql/def.xml");

    private static void test ( ViewContext vc, TaskContext tc, Map<String, Object> param )
    {
        System.out.println(String.format("\u001B[31mCUR=%s", BaseApp.APP().getProperties(PRP).getStringProperty("ru.inversion.app.csmrcur")));

        Set< TreeItem< Pair<String, Method > > > level1 = BaseAppUtil.createSortedSet();
        level1.add( BaseAppUtil.createTreeItemSettingsPane( ) );

        U.forEach (
                cl -> level1.add (BaseAppUtil.createTreeItem (cl)),
                ECDMain.class
        );

        TreeItem<Pair<String, Method>> root = new TreeItem<>(new Pair<> ("Модуль загрузчик договоров цессий", null));
        root.setExpanded (true);
        root.getChildren ().addAll (level1);

        TreeView<Pair<String, Method>> tv = new TreeView<>(root);
        tv.setShowRoot      ( false );
        tv.setStyle         ( "-fx-font-size: 14;" );
        tv.setCellFactory   ( TextFieldTreeCell.forTreeView (new PairKeyStringConverter<> ()) );
        tv.setOnMouseClicked( BaseAppUtil.createDoubleClickHandler (p -> {
            if (p.getValue () != null)
                try {
                    p.getValue ().invoke (null, vc, null, param);
                } catch (Exception ex ) {
                    JInvErrorService.handleException (vc, ex);
                }
        }));

        Stage stage = new Stage ();
        stage.setTitle (root.getValue ().getKey ());
        Scene scene = new Scene (tv, 400, 800);
        stage.setScene (scene);
        stage.show ();
    }

    /** */
    @StartMethod(description = "Настройка поставщика данных")
    public static void showPrvdList( ViewContext vc, TaskContext tc, Map<String, Object> parameters ) {
            new FXFormLauncher<>( null, vc, ViewPrvdListController.class, ECDBundles.ecdBundle() )
                .dialogMode(VM_SHOW)
                    .show ();

    }
    @StartMethod(description = "Импорт кредитных договоров")
    public static void showLoader( ViewContext vc, TaskContext tc, Map<String, Object> parameters ) {
        new FXFormLauncher<>( null, vc, LoaderController.class, ECDBundles.ecdBundle() )
                .dialogMode(VM_INS)
                .modal(true)
                .show ();

    }

    @StartMethod(description = "Импорт кредитных договоров")
    public static void showCreateAgr( ViewContext vc, TaskContext tc, Map<String, Object> parameters ) {
        new FXFormLauncher<>( null, vc, CreateAgrController.class, ECDBundles.ecdBundle() )
                .dialogMode(VM_INS).modal(true).show ();

    }

    @StartMethod(description = "Параметры загрузчика")
    public static void showPreferences( ViewContext vc, TaskContext tc, Map<String, Object> parameters ) {
        try {
            new EcdPreferencesDialog().showAndWait();
        }
        catch( Throwable th ) {
            JInvErrorService.handleException( vc, th );
        }
    }

    @FunctionalInterface
    interface IEntryPoint {
        void call( ViewContext vc, TaskContext tc, Map<String, Object> param );
    }
    public static void main( String args[] ) {
        launch( args );
    }

    @Override
    public <P> P overridePropertyValue( final PropertiesTypeEnum propertiesType, final String property ) {
        if( Objects.equals( property, "MENU_ID" ) ){
            return (P)"MENU_JECD";
        }
        return super.overridePropertyValue( propertiesType, property );
    }

    @Override
    protected void showMainWindow() {
        showCreateAgr( getPrimaryViewContext(), getCommonTaskContext(), new HashMap<>() );
        //showPrvdList( getPrimaryViewContext(), getCommonTaskContext(), new HashMap<>() );
        //test(getPrimaryViewContext(), getCommonTaskContext(), new HashMap<>());
    }

}
