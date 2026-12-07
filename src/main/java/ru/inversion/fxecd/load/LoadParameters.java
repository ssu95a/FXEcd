package ru.inversion.fxecd.load;

import javafx.beans.property.*;
import ru.inversion.fx.form.property.JInvLongProperty;
import ru.inversion.fxecd.AgrModel;
import ru.inversion.utils.converter.TypeConverter;
import ru.inversion.utils.dco.Dco;
import ru.inversion.utils.dco.IDco;

import javax.persistence.Entity;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;


@Entity
public class LoadParameters {

    // AgrModel mode
    private AgrModel agr;

    /** */
    final private ObjectProperty< Path > agrFileProperty = new SimpleObjectProperty<>( this, "agrFile" );

    /** */
    final private ObjectProperty< Path > logFileProperty  = new SimpleObjectProperty<>( this, "logFile" );

    /** Папка для вывода файлов с ошибочными договорами*/
    final private ObjectProperty< Path > badXmlDirectoryProperty  = new SimpleObjectProperty<>( this, "badXmlDirectory" );

    /** */
    final private StringProperty providerIdProperty = new SimpleStringProperty( this, "providerId" );

    /** */
    final private BooleanProperty makeWorkProperty = new SimpleBooleanProperty( this, "makeWork" );

    /** */
    final private BooleanProperty ignoreJurDublProperty = new SimpleBooleanProperty( this, "ignoreJurDubl" );

    /** */
    final private ObjectProperty<LocalDate> dateBuyProperty = new SimpleObjectProperty<>( this, "dateBuy" );

    /** */
    private Property<?>[] asArray()
    {
        return new Property[] {
            agrFileProperty,logFileProperty,badXmlDirectoryProperty,providerIdProperty,makeWorkProperty,ignoreJurDublProperty,dateBuyProperty
        };
    }

    private String finResultParameters;
    public String getFinResultParameters() {
        return finResultParameters;
    }
    public void setFinResultParameters(String finResultParameters) {
        this.finResultParameters = finResultParameters;
    }

    /** */
    public AgrModel getAgr() {
        return agr;
    }
    public void setAgr(AgrModel agr) {
        this.agr = agr;
    }

    /** */
    public Path getAgrFile() {
        return agrFileProperty.get();
    }
    public void setAgrFile(Path file) {
        agrFileProperty.set(file);
    }
    public ObjectProperty<Path> agrFileProperty() {
        return agrFileProperty;
    }

    public Path getLogFile() {
        return logFileProperty.get();
    }
    public void setLogFile(Path file) {
        logFileProperty.set(file);
    }
    public ObjectProperty< Path > logFileProperty() {
        return logFileProperty;
    }

    public Path getBadXmlDirectory() {
        return badXmlDirectoryProperty.get();
    }
    public void setBadXmlDirectory(Path dir) {
        badXmlDirectoryProperty.set(dir);
    }
    public ObjectProperty< Path > badXmlDirectoryProperty() {
        return badXmlDirectoryProperty;
    }

    public String getProviderId() {
        return providerIdProperty.get();
    }
    public StringProperty providerIdProperty() {
        return providerIdProperty;
    }

    public boolean isMakeWork() {
        return makeWorkProperty.get();
    }
    public BooleanProperty makeWorkProperty() {
        return makeWorkProperty;
    }

    public boolean isIgnoreJurDubl() {
        return ignoreJurDublProperty.get();
    }
    public BooleanProperty ignoreJurDublProperty() {
        return ignoreJurDublProperty;
    }

    public LocalDate getDateBuy() {
        return dateBuyProperty.get();
    }
    public void setDateBuy(LocalDate v) {
        dateBuyProperty.set(v);
    }
    public ObjectProperty< LocalDate > dateBuyProperty() {
        return dateBuyProperty;
    }

    private JInvLongProperty pflIdProperty;

    public Long getPflId() {
        return pflIdProperty == null ? null : pflIdProperty.getValue();
    }
    public void setPflId( Long v ) {
        // A null value must not detach a previously bound property.
        if (v != null || pflIdProperty != null)
            pflIdProperty().set(v);
    }
    public JInvLongProperty pflIdProperty() {
        if( pflIdProperty == null )
            pflIdProperty = new JInvLongProperty( this, "pflId" );
        return pflIdProperty;
    }

    /** Detached parameters for a single execution; no GUI bindings are shared. */
    public LoadParameters snapshot() {
        LoadParameters copy = new LoadParameters();
        copy.setAgr(getAgr());
        copy.setAgrFile(getAgrFile());
        copy.setLogFile(getLogFile());
        copy.setBadXmlDirectory(getBadXmlDirectory());
        copy.providerIdProperty().set(getProviderId());
        copy.makeWorkProperty().set(isMakeWork());
        copy.ignoreJurDublProperty().set(isIgnoreJurDubl());
        copy.setDateBuy(getDateBuy());
        copy.setPflId(getPflId());
        copy.setFinResultParameters(getFinResultParameters());
        return copy;
    }

    /** */
    public void initValues(IDco parameters )
    {
        final LocalDate dateBuy = getDateBuy();
        if( dateBuy !=null )
            parameters.e("cession_buy").set(TypeConverter.convert( dateBuy, java.sql.Date.class ) );

        //parameters.e("make_working").set( chWork.isSelected() ? 1 : 0 );

        IDco dc1  = parameters.e("XXI_DATAPACK").e("CDA_PARAMETERS");
        IDco item = dc1.append("parameter");
        item.a("name").set("make_working");
        item.set( isMakeWork() ? 1 : 0 );
        item = dc1.append("parameter");
        item.a("name").set("ignore_check_jur_n");
        item.set( isIgnoreJurDubl() ? 1 : 0 );

        // Признак - подставлять карточный счет
        // parameters.e("replace_account").set( chReplaceAcc.isSelected() ? "1" : "0" );

        item = dc1.append("parameter");
        item.a("name").set("fin_res_sum");
        item.set( getFinResultParameters() );

//        if( paneActionParams != null) {
//            ((ActionParametersPane) paneActionParams).getParameters( parameters );
//        }

        if( getPflId() != null )
            parameters.e("sale_id").set( getPflId() );
    }

    /** */
    public void save()
    {
        final IDco dco = new Dco("LoadParameters");
        Arrays.stream( asArray() ).filter( p->p.getValue() != null ).forEach( p->dco.e(p.getName() ).set( p.getValue() ));

    }

    public void load()
    {}
}
