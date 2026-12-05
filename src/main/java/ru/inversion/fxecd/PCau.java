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
@since   2026/11/15 19:47:43
*/
@Entity(name="ru.inversion.fxecd.PCau")
@Table (name="CAU")
public class PCau implements Serializable
{
    private static final long serialVersionUID = 15_11_2026_19_47_43l;

/*
* Название
*/
    private String CCAUNAME;

/*
* Код
*/
    private Long ICAUID;

    public PCau(){}

    @Column(name="CCAUNAME",nullable = false,length = 500)
    public String getCCAUNAME() {
        return CCAUNAME;
    }
    public void setCCAUNAME(String val) {
        CCAUNAME = val; 
    }
    @Id 
    @Column(name="ICAUID",nullable = false,length = 12)
    public Long getICAUID() {
        return ICAUID;
    }
    public void setICAUID(Long val) {
        ICAUID = val; 
    }
}