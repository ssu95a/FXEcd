package ru.inversion.fxecd;

import ru.inversion.utils.dco.IDco;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Set;
import java.util.Map;

import static ru.inversion.fxecd.AgrModel.RateTypeEnum.interest_rate;

/** */
public class AgrPart {

    private final int partNum;
    private final Map<AgrModel.DateTypeEnum, LocalDate> dateMap = new EnumMap<>( AgrModel.DateTypeEnum.class );
    private final Map<AgrModel.SumTypeEnum, BigDecimal> sumMap = new EnumMap<>( AgrModel.SumTypeEnum.class );
    private final Map<AgrModel.CoefficientTypeEnum, BigDecimal> coefficientMap = new EnumMap<>( AgrModel.CoefficientTypeEnum.class );
    private final Map<AgrModel.PenaltyTypeEnum, BigDecimal> penaltyMap = new EnumMap<>( AgrModel.PenaltyTypeEnum.class );
    private final Map<AgrModel.OverdueTypeEnum, Integer> overdueMap = new EnumMap<>( AgrModel.OverdueTypeEnum.class );
    private final Map<AgrModel.RateTypeEnum, BigDecimal> ratesMap = new EnumMap<>( AgrModel.RateTypeEnum.class );

    public AgrPart( int partNum ) {
        if( partNum <= 0 )
            throw new IllegalArgumentException( "Номер части должен быть положительным: " + partNum );
        this.partNum = partNum;
    }

    public LocalDate getDate( AgrModel.DateTypeEnum type ) {
        return dateMap.get( type );
    }

    public void setDate( AgrModel.DateTypeEnum type, LocalDate value ) {
        AgrModel.putValue( dateMap, type, value );
    }

    public BigDecimal getSum( AgrModel.SumTypeEnum type ) {
        return sumMap.get( type );
    }

    public void setSum( AgrModel.SumTypeEnum type, BigDecimal value ) {
        AgrModel.putValue( sumMap, type, value );
    }

    public BigDecimal getCoefficient( AgrModel.CoefficientTypeEnum type ) {
        return coefficientMap.get( type );
    }

    public void setCoefficient( AgrModel.CoefficientTypeEnum type, BigDecimal value ) {
        AgrModel.putValue( coefficientMap, type, value );
    }

    public BigDecimal getPenalty( AgrModel.PenaltyTypeEnum type ) {
        return penaltyMap.get( type );
    }

    public void setPenalty( AgrModel.PenaltyTypeEnum type, BigDecimal value ) {
        AgrModel.putValue( penaltyMap, type, value );
    }

    public BigDecimal getRate( AgrModel.RateTypeEnum type ) {
        return ratesMap.get( type );
    }

    public void setRate( AgrModel.RateTypeEnum type, BigDecimal value ) {
        AgrModel.putValue( ratesMap, type, value );
    }

    public Integer getOverdue( AgrModel.OverdueTypeEnum type ) {
        return overdueMap.getOrDefault( type, 0 );
    }

    public void setOverdue( AgrModel.OverdueTypeEnum type, Integer value ) {
        AgrModel.putValue( overdueMap, type, value );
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
            if( dateMap.containsKey(e) && dateMap.get(e) != null ) {
                IDco d = dc.e("CDA_DATE").append("item");
                d.a("id").set(e.name());
                d.set(dateMap.get(e));
            }
        }

        for( AgrModel.SumTypeEnum e : AgrModel.SumTypeEnum.values() ) {

            if( sumMap.containsKey(e) && sumMap.get(e) != null ) {
                IDco d = dc.e("CDA_SUM").append("item");
                d.a("id").set(e.name());
                d.set(sumMap.get(e));
            }
        }

        for( AgrModel.PenaltyTypeEnum e : AgrModel.PenaltyTypeEnum.values() ) {

            if( penaltyMap.containsKey(e) && penaltyMap.get(e) != null ) {
                IDco d = dc.e("CDA_PENALTY").append("item");
                d.a("id").set(e.name());
                d.set(penaltyMap.get(e));
            }
        }

        for( AgrModel.RateTypeEnum e : Collections.singleton(AgrModel.RateTypeEnum.interest_rate_on_overdue_debt) ) {

            if( ratesMap.containsKey(e) && ratesMap.get(e) != null ) {
                IDco d = dc.e("CDA_RATE").append("item");
                d.a("id").set(e.name());
                d.set(ratesMap.get(e));
            }
        }

        if( ratesMap.containsKey(interest_rate) && ratesMap.get(interest_rate) != null )
            dc.e("interest_rate").set( ratesMap.get(interest_rate) );

        for( AgrModel.OverdueTypeEnum e : AgrModel.OverdueTypeEnum.values() ) {

            if( overdueMap.containsKey(e) && overdueMap.get(e) != null && overdueMap.get(e) > 0 ) {
                dc.e(e.name()).set(overdueMap.get(e));
            }
        }
    }

    /** */
    private static void getOverdue( IDco dc, AgrModel.OverdueTypeEnum type, AgrPart part )
    {
        final Integer overdue = dc.getIfPresent(type.name(),Integer.class);
        if( overdue != null )
            part.setOverdue( type, overdue );
    }

    /** */
    static AgrPart loadXml( IDco dc ) {

        if( !dc.hasAttribute("part") )
            throw new IllegalStateException("Отсутствует атрибут 'part' в элементе CDA_PART/item");

        final int partNum = dc.a("part").getOrDefault(Integer.class, -1);
        if( partNum <= 0 )
            throw new IllegalStateException("Некорректный номер части: " + partNum);

        final AgrPart part = new AgrPart( partNum );

        final Set<AgrModel.DateTypeEnum> seenDate = EnumSet.noneOf(AgrModel.DateTypeEnum.class);
        dc.select("CDA_DATE/item").forEach( x ->
            {
                if( x.hasAttribute("id") )
                {
                    String id = x.a("id").get().toString();
                    part.setDate( AgrModel.uniqueXmlId(AgrModel.DateTypeEnum.class, id, seenDate), x.value(LocalDate.class) );
                }
                else
                    System.out.println("Отсутсвует атрибут 'id' в элементе CDA_DATE/item");
            }
        );

        final Set<AgrModel.SumTypeEnum> seenSum = EnumSet.noneOf(AgrModel.SumTypeEnum.class);
        dc.select("CDA_SUM/item").forEach( x ->
            {
                if( x.hasAttribute("id") )
                {
                    String id = x.a("id").get().toString();
                    part.setSum( AgrModel.uniqueXmlId(AgrModel.SumTypeEnum.class, id, seenSum), x.value(BigDecimal.class) );
                }
                else
                    System.out.println("Отсутсвует атрибут 'id' в элементе CDA_SUM/item");
            }
        );

        for( AgrModel.OverdueTypeEnum e : AgrModel.OverdueTypeEnum.values() ) {
             getOverdue( dc, e, part );
        }

        final Set<AgrModel.RateTypeEnum> seenRate = EnumSet.noneOf(AgrModel.RateTypeEnum.class);
        dc.select("CDA_RATE/item").forEach( x ->
            {
                if( x.hasAttribute("id") )
                {
                    String id = x.a("id").get().toString();
                    part.setRate( AgrModel.uniqueXmlId(AgrModel.RateTypeEnum.class, id, seenRate), x.value(BigDecimal.class) );
                }
                else
                    System.out.println("Отсутсвует атрибут 'id' в элементе CDA_RATE/item");
            }
        );

        BigDecimal r = dc.getIfPresent( "interest_rate", BigDecimal.class );
        if( r != null )
            part.setRate( interest_rate, r );

        final Set<AgrModel.PenaltyTypeEnum> seenPenalty = EnumSet.noneOf(AgrModel.PenaltyTypeEnum.class);
        dc.select("CDA_PENALTY/item").forEach( x ->
            {
                if( x.hasAttribute("id") )
                {
                    String id = x.a("id").get().toString();
                    part.setPenalty( AgrModel.uniqueXmlId(AgrModel.PenaltyTypeEnum.class, id, seenPenalty), x.value(BigDecimal.class) );
                }
                else
                    System.out.println("Отсутсвует атрибут 'id' в элементе CDA_PENALTY/item");
            }
        );

        return part;
    }
}