package ru.inversion.fxecd;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import ru.inversion.utils.dco.IDco;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

import static ru.inversion.fxecd.AgrModel.RateTypeEnum.interest_rate;

/** */
public class AgrPart {

    final private int partNum;

    final private Map<AgrModel.DateTypeEnum, SimpleObjectProperty<LocalDate>> dateMap = new EnumMap<>(AgrModel.DateTypeEnum.class);
    final private Map<AgrModel.SumTypeEnum, SimpleObjectProperty<BigDecimal>> sumMap = new EnumMap<>(AgrModel.SumTypeEnum.class);
    final private Map<AgrModel.CoefficientTypeEnum, SimpleObjectProperty<BigDecimal>> coefficientMap = new EnumMap<>(AgrModel.CoefficientTypeEnum.class);
    final private Map<AgrModel.PenaltyTypeEnum, SimpleObjectProperty<BigDecimal>> penaltyMap = new EnumMap<>(AgrModel.PenaltyTypeEnum.class);
    final private Map<AgrModel.OverdueTypeEnum, IntegerProperty> overdueMap = new EnumMap<>(AgrModel.OverdueTypeEnum.class);
    final private Map<AgrModel.RateTypeEnum, SimpleObjectProperty<BigDecimal>> ratesMap = new EnumMap<>(AgrModel.RateTypeEnum.class);

    /** */
    public AgrPart(int partNum) {
        this.partNum = partNum;
    }

    public SimpleObjectProperty<LocalDate> date(AgrModel.DateTypeEnum type) {
        return dateMap.computeIfAbsent(type, t -> new SimpleObjectProperty<>(this, type.name()));
    }


    /* Сумма по типу */
    public SimpleObjectProperty<BigDecimal> sum(AgrModel.SumTypeEnum type) {
        return sumMap.computeIfAbsent(type, t -> new SimpleObjectProperty<>(this, type.name()));
    }

    public SimpleObjectProperty<BigDecimal> coefficient(AgrModel.CoefficientTypeEnum type) {
        return coefficientMap.computeIfAbsent(type, t -> new SimpleObjectProperty<>(this, type.name()));
    }

    public SimpleObjectProperty<BigDecimal> penalty(AgrModel.PenaltyTypeEnum type) {
        return penaltyMap.computeIfAbsent(type, t -> new SimpleObjectProperty<>(this, type.name()));
    }

    public SimpleObjectProperty<BigDecimal> rate(AgrModel.RateTypeEnum type) {
        return ratesMap.computeIfAbsent(type, t -> new SimpleObjectProperty<>(this, type.name()));
    }

    public IntegerProperty overdue(AgrModel.OverdueTypeEnum type) {
        return overdueMap.computeIfAbsent(type, t -> new SimpleIntegerProperty(this, type.name()));
    }

    /** */
    public int partNum() {
        return partNum;
    }

    /** */
    public void saveXml(IDco dc) {

        dc = dc.append("item");

        dc.a("part").set(partNum);

        for (AgrModel.DateTypeEnum e : AgrModel.DateTypeEnum.values())
        {
            if( dateMap.containsKey(e) && dateMap.get(e).getValue() != null ) {
                IDco d = dc.e("CDA_DATE").append("item");
                d.a("id").set(e.name());
                d.set(dateMap.get(e).getValue());
            }
        }

        for( AgrModel.SumTypeEnum e : AgrModel.SumTypeEnum.values() ) {

            if( sumMap.containsKey(e) && sumMap.get(e).getValue() != null ) {
                IDco d = dc.e("CDA_SUM").append("item");
                d.a("id").set(e.name());
                d.set(sumMap.get(e).getValue());
            }
        }

        for( AgrModel.PenaltyTypeEnum e : AgrModel.PenaltyTypeEnum.values() ) {

            if( penaltyMap.containsKey(e) && penaltyMap.get(e).getValue() != null ) {
                IDco d = dc.e("CDA_PENALTY").append("item");
                d.a("id").set(e.name());
                d.set(penaltyMap.get(e).getValue());
            }
        }

        for( AgrModel.RateTypeEnum e : Collections.singleton(AgrModel.RateTypeEnum.interest_rate_on_overdue_debt) ) {

            if( ratesMap.containsKey(e) && ratesMap.get(e).getValue() != null ) {
                IDco d = dc.e("CDA_RATE").append("item");
                d.a("id").set(e.name());
                d.set(ratesMap.get(e).getValue());
            }
        }

        if( ratesMap.containsKey(interest_rate) && ratesMap.get(interest_rate).getValue() != null )
            dc.e("interest_rate").set( ratesMap.get(interest_rate).getValue() );

        for( AgrModel.OverdueTypeEnum e : AgrModel.OverdueTypeEnum.values() ) {

            if( overdueMap.containsKey(e) && overdueMap.get(e).getValue() != null && overdueMap.get(e).get() > 0 ) {
                dc.e(e.name()).set(overdueMap.get(e).getValue());
            }
        }
    }

    /** */
    private static void getOverdue( IDco dc, AgrModel.OverdueTypeEnum type, AgrPart part )
    {
        final Integer overdue = dc.getIfPresent(type.name(),Integer.class);
        if( overdue != null )
            part.overdue( type ).setValue(overdue);
    }

    /** */
    static AgrPart loadXml( IDco dc ) {

        if( !dc.hasAttribute("part") )
            throw new IllegalStateException("Отсутствует атрибут 'part' в элементе CDA_PART/item");

        final int partNum = dc.a("part").getOrDefault(Integer.class, -1);
        if( partNum <= 0 )
            throw new IllegalStateException("Некорректный номер части: " + partNum);

        final AgrPart part = new AgrPart( partNum );

        dc.select("CDA_DATE/item").forEach( x ->
            {
                if( x.hasAttribute("id") )
                {
                    String id = x.a("id").get().toString();
                    part.date( AgrModel.DateTypeEnum.valueOf(id)).set( x.value(LocalDate.class) );
                }
                else
                    System.out.println("Отсутсвует атрибут 'id' в элементе CDA_DATE/item");
            }
        );

        dc.select("CDA_SUM/item").forEach( x ->
            {
                if( x.hasAttribute("id") )
                {
                    String id = x.a("id").get().toString();
                    part.sum( AgrModel.SumTypeEnum.valueOf(id)).set( x.value(BigDecimal.class) );
                }
                else
                    System.out.println("Отсутсвует атрибут 'id' в элементе CDA_SUM/item");
            }
        );

        for( AgrModel.OverdueTypeEnum e : AgrModel.OverdueTypeEnum.values() ) {
             getOverdue( dc, e, part );
        }

        dc.select("CDA_RATE/item").forEach( x ->
            {
                if( x.hasAttribute("id") )
                {
                    String id = x.a("id").get().toString();
                    part.rate( AgrModel.RateTypeEnum.valueOf(id)).set( x.value(BigDecimal.class) );
                }
                else
                    System.out.println("Отсутсвует атрибут 'id' в элементе CDA_RATE/item");
            }
        );

        BigDecimal r = dc.getIfPresent( "interest_rate", BigDecimal.class );
        if( r != null )
            part.rate(interest_rate).set(r);

        dc.select("CDA_PENALTY/item").forEach( x ->
            {
                if( x.hasAttribute("id") )
                {
                    String id = x.a("id").get().toString();
                    part.penalty( AgrModel.PenaltyTypeEnum.valueOf(id)).set( x.value(BigDecimal.class) );
                }
                else
                    System.out.println("Отсутсвует атрибут 'id' в элементе CDA_PENALTY/item");
            }
        );

        return part;
    }
}