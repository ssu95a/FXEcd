package ru.inversion.fxecd;

import java.io.Serializable;
import javax.persistence.*;

/**
@author  ssu
@since   2025/04/22 00:11:45
*/
@Entity(name="ru.inversion.ecd.PEcdRet")
@Table (name="ecd_ret")
public class PEcdRet implements Serializable
{
    private static final long serialVersionUID = 22_04_2025_00_11_45l;

/** Тип записи: 1 - возвращаемые данные, 2 - возвращаемая информация */
    private Integer ITR;

/** ID сущности */
    private String CENT;

/** Внутренний идентифифкатор */
    private String CI_ID;

/** Внешний идентификатор */
    private String CE_ID;

/** Текст сообщения */
    private String CTEXT;

    public PEcdRet(){}

    @Id 
    @Column(name="ITR",nullable = false)
    public Integer getITR() {
        return ITR;
    }
    public void setITR(Integer val) {
        ITR = val; 
    }
    @Column(name="CENT",length = 20)
    public String getCENT() {
        return CENT;
    }
    public void setCENT(String val) {
        CENT = val; 
    }
    @Column(name="CI_ID",length = 20)
    public String getCI_ID() {
        return CI_ID;
    }
    public void setCI_ID(String val) {
        CI_ID = val; 
    }
    @Column(name="CE_ID",length = 100)
    public String getCE_ID() {
        return CE_ID;
    }
    public void setCE_ID(String val) {
        CE_ID = val; 
    }
    @Column(name="CTEXT",length = 2000)
    public String getCTEXT() {
        return CTEXT;
    }
    public void setCTEXT(String val) {
        CTEXT = val; 
    }
}