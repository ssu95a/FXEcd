package ru.inversion.fxecd;

import java.math.BigDecimal;
import java.sql.*;
import java.time.*;
import java.io.Serializable;
import javax.persistence.*;
import ru.inversion.dataset.mark.*;
import ru.inversion.db.entity.ProxyFor;

/**
@author  lora
@since   2026/11/13 01:33:06
*/
@Entity (name="ru.inversion.fxecd.PMd2")
@NamedNativeQuery (name="ru.inversion.fxecd.PMd2",
      query=  "SELECT md2.imd2num    AS imdanum,\n" +
              "       md2.cmd2name   AS tempname,\n" +
              "       md2.IMD2NUMSYS,\n" +
              "       mda.cmdacuriso,\n" +
              "       mda.pmdaintrate,\n" +
              "       mda.pmdaloan_f,\n" +
              "       mda.imdapurpose,\n" +
              "       mda.imdaprtf,\n" +
              "       dpt.ccdptname AS \"CASE\",\n" +
              "       au.ccauname   AS purpose\n" +
              "       FROM cd_md2 md2\n" +
              "       LEFT JOIN cd_mda mda\n" +
              "            ON mda.imdanum = md2.imd2num\n" +
              "       LEFT JOIN cdpt dpt\n" +
              "            ON dpt.icdptid = mda.imdaprtf\n" +
              "       LEFT JOIN cau au\n" +
              "            ON au.icauid = mda.imdapurpose\n" +
              "       WHERE ( to_number(:IMD1NUM) is null OR md2.imd2numsys = to_number(:IMD1NUM))\n" +
              "            AND md2.imd2num IN (SELECT m.igrpmak FROM cd_grm m JOIN v_cd_usr u ON u.igrpnum = m.igrpnum WHERE u.cusrlogname = CURRENT_USER)")
public class PMd2 implements Serializable
{
    private static final long serialVersionUID = 13_11_2026_01_33_19l;

    private Long IMDANUM, IMD2NUMSYS;
    private String TEMPNAME;
    private String CMDACURISO;
    private BigDecimal PMDAINTRATE;
    private BigDecimal PMDALOAN_F;
    private Long IMDAPURPOSE;
    private Long IMDAPRTF;
    private String CASE;
    private String PURPOSE;

    public PMd2(){}

    @Id 
    @Column(name="IMDANUM",nullable = false,length = 10)
    public Long getIMDANUM() {
        return IMDANUM;
    }
    public void setIMDANUM(Long val) {
        IMDANUM = val; 
    }

    @Column(name="IMD2NUMSYS")
    public Long getIMD2NUMSYS() { return IMD2NUMSYS; }
    public void setIMD2NUMSYS(Long val) { IMD2NUMSYS = val; }

    @Column(name="TEMPNAME",nullable = false,length = 60)
    public String getTEMPNAME() {
        return TEMPNAME;
    }
    public void setTEMPNAME(String val) {
        TEMPNAME = val; 
    }
    @Column(name="CMDACURISO",length = 3)
    public String getCMDACURISO() {
        return CMDACURISO;
    }
    public void setCMDACURISO(String val) {
        CMDACURISO = val; 
    }
    @Column(name="PMDAINTRATE",length = 10)
    public BigDecimal getPMDAINTRATE() {
        return PMDAINTRATE;
    }
    public void setPMDAINTRATE(BigDecimal val) {
        PMDAINTRATE = val; 
    }
    @Column(name="PMDALOAN_F",length = 18)
    public BigDecimal getPMDALOAN_F() {
        return PMDALOAN_F;
    }
    public void setPMDALOAN_F(BigDecimal val) {
        PMDALOAN_F = val; 
    }
    @Column(name="IMDAPURPOSE",length = 12)
    public Long getIMDAPURPOSE() {
        return IMDAPURPOSE;
    }
    public void setIMDAPURPOSE(Long val) {
        IMDAPURPOSE = val; 
    }
    @Column(name="IMDAPRTF",length = 12)
    public Long getIMDAPRTF() {
        return IMDAPRTF;
    }
    public void setIMDAPRTF(Long val) {
        IMDAPRTF = val; 
    }
    @Column(name="CASE",length = 200)
    public String getCASE() {
        return CASE;
    }
    public void setCASE(String val) {
        CASE = val; 
    }
    @Column(name="PURPOSE",length = 500)
    public String getPURPOSE() {
        return PURPOSE;
    }
    public void setPURPOSE(String val) {
        PURPOSE = val; 
    }
}