package ru.inversion.fxecd;

import java.io.Serializable;
import javax.persistence.*;

import ru.inversion.db.entity.DBReturningValue;

/**
@author  ssu
@since   2018/06/01 16:24:31
*/
@Entity(name="ru.inversion.ecd.PI2I")
@Table (name="ECD_I2I")
@NamedNativeQueries(
    value = {
        @NamedNativeQuery( name  ="IDENT_DOC",
                           query = "SELECT ECD_I2I.ROWID, ECD_I2I.CI_ID, pud.cpuddoc cName, ECD_I2I.CE_ID, ECD_I2I.ENT_ID FROM pud, ECD_I2I " +
                                   "WHERE pud.IPUDID = ECD_I2I.CI_ID AND ECD_I2I.ENT_ID = 1 AND ECD_I2I.CPROV_ID = :CPROV_ID")
        ,
        @NamedNativeQuery( name  ="TYPE_CREDIT_OPERATION",
                           query = "SELECT ECD_I2I.ROWID, ECD_I2I.CI_ID, abb.cabbcom cName, ECD_I2I.CE_ID, ECD_I2I.ENT_ID FROM abb, ECD_I2I WHERE abb.cAbbAbb = ECD_I2I.CI_ID\n"
                                 + "   AND ECD_I2I.ENT_ID   = 2\n"
                                 + "   AND ECD_I2I.CPROV_ID = :CPROV_ID\n"
                                 + "   AND abb.cabbcol = 'icdetype'")
        ,
        @NamedNativeQuery( name  ="GUARANTEE_SUBTYPE",
                           query = "SELECT ECD_I2I.ROWID, ECD_I2I.CI_ID, czw.cczwname cName, ECD_I2I.CE_ID, ECD_I2I.ENT_ID FROM czw, ECD_I2I\n"
                                 + " WHERE czw.iczw         = ECD_I2I.CI_ID\n"
                                 + "   AND ECD_I2I.ENT_ID = 3\n"
                                 + "   AND ECD_I2I.CPROV_ID = :CPROV_ID")
        ,
        @NamedNativeQuery( name  ="MAK",
                           query = "select ECD_I2I.ROWID, ecd_i2i.ci_id cI_ID, cd_md2.cmd2name cName, ecd_i2i.ce_id, ECD_I2I.ENT_ID from cd_md2, ecd_i2i\n"
                                 + " WHERE cd_md2.imd2num = ecd_i2i.ci_id\n"
                                 + "      AND ecd_i2i.ent_id = 4\n"
                                 + "   AND ecd_i2i.cprov_id = :CPROV_ID"),
        @NamedNativeQuery( name  ="GUARENTEE_ATTRUBUTE",
                           query = "select ECD_I2I.ROWID, ECD_i2i.Ci_Id, NAME CNAME, ECD_i2i.Ce_Id, ECD_I2I.ENT_ID from ATTRIBUTE_LIST, ECD_i2i\n"
                                 + " WHERE ATTRIBUTE_LIST.ID  = ECD_i2i.Ci_Id\n"
                                 + "   AND ECD_i2i.Ent_Id     = 5\n"
                                 + "   AND ECD_i2i.cProv_Id   = :CPROV_ID"),
        @NamedNativeQuery( name  ="PURPOSE",
                           query = "SELECT ECD_I2I.ROWID, ECD_I2I.CI_ID, CAU.CCAUNAME CNAME, ECD_I2I.CE_ID FROM CAU, ECD_I2I where ECD_i2i.Ent_Id = 6 and cau.ICAUID = ECD_I2I.CI_ID AND ecd_i2i.cprov_id = :CPROV_ID"),
        @NamedNativeQuery( name  ="INSURER",
                           query = "SELECT ECD_I2I.ROWID, ECD_I2I.CI_ID, a.ccusname cname, ecd_i2i.ce_id FROM vxcus a, ECD_I2I WHERE a.iCusNum \n"
                                 + "IN( SELECT iGcsCus FROM gcs WHERE IGCSCAT = 6 AND IGCSNUM = 13) AND ECD_i2i.Ci_Id = a.iCusNum AND ECD_i2i.Ent_Id = 7 AND ECD_i2i.cProv_Id = :CPROV_ID"),
        @NamedNativeQuery( name  ="INSURE_TYPE",
                           query = "SELECT ECD_I2I.ROWID, ECD_I2I.CI_ID, a.creferencename cname, ECD_I2I.CE_ID FROM dg_ref a, ECD_I2I WHERE ECD_i2i.Ent_Id = 8 and a.ireferencenum = ECD_I2I.CI_ID and a.creferencetype = 'CD_INSUR_TYPE' AND ecd_i2i.cprov_id = :CPROV_ID"),
        @NamedNativeQuery( name  ="GUARENTEE_ATTRUBUTE",
                           query = "select ECD_I2I.ROWID, ECD_I2I.CI_ID, a.NAME CNAME, ECD_I2I.CE_ID from ATTRIBUTE_LIST a, ECD_I2I WHERE ECD_i2i.Ent_Id = 9 and a.id = ECD_I2I.CI_ID AND ecd_i2i.cprov_id = :CPROV_ID" ),
        @NamedNativeQuery( name  ="CZO_OBJECT_ATTRUBUTE",
                           query = "select ECD_I2I.ROWID, ECD_I2I.CI_ID, a.NAME CNAME, ECD_I2I.CE_ID from ATTRIBUTE_LIST a, ECD_I2I WHERE ECD_i2i.Ent_Id = 9 and a.id = ECD_I2I.CI_ID AND ecd_i2i.cprov_id = :CPROV_ID" ),
        @NamedNativeQuery( name  ="MSFO_STGLST",
                           query = "select ECD_I2I.ROWID, ECD_I2I.CI_ID, a.CSTGLSTNAME CNAME, ECD_I2I.CE_ID from CDIFRS_STGLST a, ECD_I2I WHERE ECD_i2i.Ent_Id = 10 and a.ISTGLSTID = ECD_I2I.CI_ID AND ecd_i2i.cprov_id = :CPROV_ID"),
        @NamedNativeQuery( name  ="MSFO_SEG",
                           query = "select ECD_I2I.ROWID, ECD_I2I.CI_ID, a.CIFRSSGNAME CNAME, ECD_I2I.CE_ID from CDIFRS_SG a, ECD_I2I WHERE ECD_i2i.Ent_Id = 11 and a.IIFRSSGID = ECD_I2I.CI_ID AND ecd_i2i.cprov_id = :CPROV_ID")
//        @NamedNativeQuery( name  ="NULL",
//                           query = "SELECT null, null, null, null FROM dual where 1 = 2")
    }
)
@NamedStoredProcedureQueries(
    value = {
            @NamedStoredProcedureQuery(
                    name = "insert",
                    procedureName = "$PL/SQL$"
            )
    }
)
public class PI2I implements Serializable
{
    private static final long serialVersionUID = 1_06_2018_16_24_31l;

    private String  ROWID;
    private String  CI_ID;
    private String  CNAME;
    private String  CE_ID;
    private Integer ENT_ID;

    public PI2I(){}

    @Id 
    @Column(name="ROWID",nullable = false,insertable = false, updatable = false)
    @DBReturningValue
    public String getROWID() {
        return ROWID;
    }
    public void setROWID(String val) {
        ROWID = val; 
    }

    @Column(name="CI_ID",nullable = false,length = 20)
    public String getCI_ID() {
        return CI_ID;
    }
    public void setCI_ID(String val) {
        CI_ID = val; 
    }

    @Column(name="CNAME",length = 200,insertable = false, updatable = false, table = "&")
    public String getCNAME() {
        return CNAME;
    }
    public void setCNAME(String val) {
        CNAME = val; 
    }

    @Column(name="CE_ID",nullable = false,length = 50)
    public String getCE_ID() {
        return CE_ID;
    }
    public void setCE_ID(String val) {
        CE_ID = val; 
    }

    @Column(name="ENT_ID",nullable = false, updatable = false)
    public Integer getENT_ID() {
        return ENT_ID;
    }
    public void setENT_ID(Integer val) {
        ENT_ID = val;
    }

    @Transient
    public EcdCtlgEnum getCltlgId() {
        return EcdCtlgEnum.of( getENT_ID() );
    }
    public void setCltlgId( EcdCtlgEnum e ) {
        setENT_ID(e.toInt() );
    }
}