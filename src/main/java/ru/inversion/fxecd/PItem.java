package ru.inversion.fxecd;

import javax.persistence.*;
import java.io.Serializable;

/**
@author  ssu
@since   2018/06/01 16:24:31
*/
@Entity(name="PItem")
@NamedNativeQueries(
    value = {
        // lov zone
        @NamedNativeQuery( name ="IDENT_DOC",
                           query = "SELECT a.ipudid ID, a.cpuddoc NAME FROM pud a ORDER BY a.cpuddoc"),
        @NamedNativeQuery( name ="TYPE_CREDIT_OPERATION",
                           query = "select abb.cabbabb ID, abb.cabbcom NAME from abb where cabbcol = 'icdetype' ORDER  BY abb.cabbabb"),
        @NamedNativeQuery( name ="GUARANTEE_SUBTYPE",
                           query = "select czw.iczw id, czw.cczwname name from czw ORDER BY czw.iczw"),
        @NamedNativeQuery( name ="MAK",
                           query = "select cd_md2.imd2num id, ( cd_md1.IMD1NAME || ' / ' || cd_md2.cmd2name ) NAME from cd_md2, cd_md1 WHERE cd_md2.imd2numsys = cd_md1.IMD1NUM  ORDER BY cd_md2.imd2num"),
        @NamedNativeQuery( name ="PURPOSE",
                           query = "select cau.icauid id, CCAUNAME name from CAU ORDER  BY CCAUNAME"),
        @NamedNativeQuery( name ="INSURER",
                           query = "SELECT a.iCusNum id, a.ccusname name FROM vxcus a WHERE a.iCusNum IN( SELECT iGcsCus FROM gcs WHERE IGCSCAT = 6 AND IGCSNUM = 13)"),
        @NamedNativeQuery( name ="INSURE_TYPE",
                           query = "SELECT a.ireferencenum id, a.creferencename name FROM dg_ref a WHERE a.creferencetype = 'CD_INSUR_TYPE'"),
        @NamedNativeQuery( name ="GUARENTEE_ATTRUBUTE",
                           query = "select ID, NAME, NAME CNAME from ATTRIBUTE_LIST"),
        @NamedNativeQuery( name ="CZO_OBJECT_ATTRUBUTE",
                           query = "select ID, NAME, NAME CNAME from ATTRIBUTE_LIST"),
        @NamedNativeQuery( name ="MSFO_STGLST",
                           query = "select ISTGLSTID ID, CSTGLSTNAME NAME, CSTGLSTNAME CNAME from CDIFRS_STGLST"),
        @NamedNativeQuery( name ="MSFO_SEG",
                           query = "select IIFRSSGID ID, CIFRSSGNAME NAME, CIFRSSGNAME CNAME from CDIFRS_SG")
    }
)
public class PItem implements Serializable
{
    private static final long serialVersionUID = 1_06_2025_16_24_31l;

    private Long    ID;
    private String  NAME;

    public PItem(){}

    @Id 
    @Column(name="ID",nullable = false,insertable = false, updatable = false)
    public Long getID() {
        return ID;
    }
    public void setID(Long val) {
        ID = val;
    }

    @Column(name="NAME",length = 200,insertable = false, updatable = false)
    public String getNAME() {
        return NAME;
    }
    public void setNAME(String val) {
        NAME = val;
    }
}