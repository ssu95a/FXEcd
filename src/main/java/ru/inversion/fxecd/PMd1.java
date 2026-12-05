package ru.inversion.fxecd;

import java.io.Serializable;
import javax.persistence.*;

/**
@author  lora
@since   2026/11/13 01:37:58
*/
@Entity( name="ru.inversion.fxecd.PMd1" )
@Table ( name="CD_MD1" )
public class PMd1 implements Serializable
{
    private static final long serialVersionUID = 13_11_2026_01_37_58l;

    private Long IMD1NUM;
    private String IMD1NAME;
    public PMd1(){}

    @Id 
    @Column(name="IMD1NUM",nullable = false,length = 10)
    public Long getIMD1NUM() {
        return IMD1NUM;
    }
    public void setIMD1NUM(Long val) {
        IMD1NUM = val; 
    }
    @Column(name="IMD1NAME",nullable = false,length = 60)
    public String getIMD1NAME() {
        return IMD1NAME;
    }
    public void setIMD1NAME(String val) {
        IMD1NAME = val; 
    }
}