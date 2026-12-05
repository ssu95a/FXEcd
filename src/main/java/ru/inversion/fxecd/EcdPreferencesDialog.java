package ru.inversion.fxecd;

import javafx.beans.value.ObservableValue;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import org.controlsfx.control.PropertySheet;
import ru.inversion.bicomp.pref.Preference;
import ru.inversion.bicomp.pref.PreferencesWorker;
import ru.inversion.db.expr.SQLExpressionException;
import ru.inversion.fx.app.BaseApp;
import ru.inversion.fx.app.es.JInvErrorService;
import ru.inversion.fx.form.controls.sheet.JInvPropertySheet;
import ru.inversion.meta.EntityMetadataFactory;
import ru.inversion.meta.IEntityProperty;
import ru.inversion.utils.S;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

/**
 *
 * @author  ssu
 * @since   Fri Jun 01 16:27:42 MSK 2018
 */
public class EcdPreferencesDialog extends Dialog<Boolean> {

    final private static ResourceBundle bundle = ECDBundles.ecdBundle();

    private final JInvPropertySheet sheet;
    private final EcdPreferences preferences;

    public EcdPreferencesDialog( )  {


        this.setResizable(true);
        this.setTitle( bundle.getString("LABEL_PARAMETERS") );

        final DialogPane dialogPane = getDialogPane();

        GridPane grid = new GridPane();
        grid.setHgap     ( 10 );
        grid.setVgap     ( 10 );
        grid.setMaxWidth ( Double.MAX_VALUE );
        grid.setAlignment( Pos.CENTER_LEFT );


//        dialogPane.setHeaderText ( bundle.getString("PREF_HEADER") );
        dialogPane.getButtonTypes( ).addAll( ButtonType.OK, ButtonType.CANCEL );

//        Label l = IconFactory.getLabel( FontAwesome.fa_train, IconSize.LARGE, Color.LIGHTBLUE );
//        l.setStyle( l.getStyle() + ";-fx-font-size:2em;");
//        dialogPane.graphicProperty().setValue( l );

        preferences = new EcdPreferences();
        try {
            PreferencesWorker.load ( BaseApp.APP().getCommonTaskContext(), preferences);
        } catch(SQLExpressionException e) {
            throw new RuntimeException( "ECD. Error on init 'DialogPrefs'", e );
        }

        sheet = new JInvPropertySheet( );
        sheet.setMode( PropertySheet.Mode.CATEGORY );
        sheet.setMaxHeight( 700 );
        sheet.setSearchBoxVisible( false );

        Map< String, IEntityProperty< EcdPreferences,? > > propertiesMap = EntityMetadataFactory.getEntityMetaData(EcdPreferences.class).getPropertiesMap();

        propertiesMap
                .values( )
                .stream( )
                .filter( ep ->!ep.isTransient() )
                //.sorted( )
                .map( ep -> new EcdPreferencesDialog.SI(preferences, ep ) )
                .collect (
                        Collectors.toCollection( sheet::getItems )
                );

        grid.add( sheet, 0, 0 );
        GridPane.setConstraints( sheet, 0, 0, 1, 1, HPos.LEFT, VPos.CENTER, Priority.ALWAYS, Priority.ALWAYS );
//        JInvButton btnPrvd = new JInvButton("Провайдера ...");
//        grid.add( btnPrvd, 0, 1 );

        dialogPane.setContent( grid );

        setResultConverter( dialogButton -> {
            ButtonBar.ButtonData data = dialogButton == null ? null : dialogButton.getButtonData();
            return data == ButtonBar.ButtonData.OK_DONE ? saveSettingsValues( ) : Boolean.FALSE;
        });
    }

    /** */
    private boolean saveSettingsValues() {

        try {
            PreferencesWorker.save( BaseApp.APP().getCommonTaskContext(), preferences );
            return true;
        }
        catch( Throwable th ) {
            JInvErrorService.handleException( getDialogPane().getScene().getWindow(), th );
        }

        return false;
    }

    /** */
    private static class SI implements PropertySheet.Item {

        final private IEntityProperty entityProperty;
        final private EcdPreferences  pref;
        final private String          category;

        public SI( EcdPreferences pref, IEntityProperty entityProperty ) {

            this.entityProperty = Objects.requireNonNull( entityProperty, "'entityProperty' is null" );
            this.pref           = Objects.requireNonNull( pref, "'pref' is null" );

            Preference a = (Preference)this.entityProperty.<Preference>getAnnotation(Preference.class);

            category =  bundle.getString( a == null ? "none" : a.groupName() );
        }
        @Override
        public Class< ? > getType() {
            return entityProperty.getType();
        }
        @Override
        public String getCategory() {
            return category;
        }
        @Override
        public String getName() {
            return bundle.getString( entityProperty.getName() );
        }
        @Override
        public String getDescription() {
            return S.EMPTY_STRING;
        }
        @Override
        public Object getValue() {
            return entityProperty.invokeGetter( pref );
        }
        @Override
        public void setValue( Object value ) {
            entityProperty.invokeSetter( pref, value );
        }
        @Override
        public Optional< ObservableValue< ? extends Object > > getObservableValue() {
            return Optional.empty();
        }
        @Override
        public boolean isEditable() {
            return !entityProperty.isReadOnly();
        }
    }

}

