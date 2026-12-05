package ru.inversion.fxecd;

import ru.inversion.bicomp.pref.Preference;
import ru.inversion.bicomp.pref.PreferenceType;

import javax.persistence.Column;
import java.io.Serializable;

/** */
public class EcdPreferences implements Serializable {

    private Boolean OWD_DEFAULT_VALUE = true;

    private Boolean RUN_FFV = false;

    private Boolean USE_CUS_AF = false;

    private Integer INSUR_COEF = 10;

    @Column(name="OWD_DEFAULT_VALUE")
    @Preference(dbName="OWD_DEFAULT_VALUE", groupName = "CREATE_AGR", type = PreferenceType.GLOBAL)
    public Boolean getOWD_DEFAULT_VALUE() {
        return OWD_DEFAULT_VALUE;
    }
    public void setOWD_DEFAULT_VALUE( Boolean OWD_DEFAULT_VALUE ) {
        this.OWD_DEFAULT_VALUE = OWD_DEFAULT_VALUE;
    }

    @Column(name="RUN_FFV")
    @Preference(dbName="RUN_FFV", groupName = "IMPORT_AGR", type = PreferenceType.GLOBAL)
    public Boolean getRUN_FFV() {
        return RUN_FFV;
    }
    public void setRUN_FFV( Boolean RUN_FFV ) {
        this.RUN_FFV = RUN_FFV;
    }

    @Column(name="USE_CUS_AF")
    @Preference(dbName="USE_CUS_AF", groupName = "CUS_HNDL", type = PreferenceType.GLOBAL)
    public Boolean getUSE_CUS_AF() {
        return USE_CUS_AF;
    }
    public void setUSE_CUS_AF( Boolean USE_CUS_AF ) {
        this.USE_CUS_AF = USE_CUS_AF;
    }

    @Column(name="INSUR_COEF")
    @Preference(dbName="INSUR_COEF", groupName = "IMPORT_AGR", type = PreferenceType.GLOBAL)
    public Integer getINSUR_COEF() {
        return INSUR_COEF;
    }
    public void setINSUR_COEF( Integer INSUR_COEF ) {
        this.INSUR_COEF = INSUR_COEF;
    }
}
