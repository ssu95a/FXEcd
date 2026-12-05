package ru.inversion.fxecd;


import ru.inversion.utils.S;
import ru.inversion.utils.U;
import ru.inversion.utils.dco.IDco;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/** */
public class AgrModel {

/*


    private static String[] titles = null;

    public int toInt() {
        return this.type;
    }

    public long toLong() {
        return (long)toInt();
    }

    public static BnkTypeEnum of( Long l ) {
        if( l == null )
            return null;
        return of( l.intValue() );
    }
    public static BnkTypeEnum of( Integer l ) {

        if( l == null || l == 0 )
            return null;

        switch(l) {
            case 417: return PC;
            case 418: return EXT_BANK;
            case 501: return BRANCH;
            case 502: return DEPT;
            case 556: return EXT_PC;
            case 558: return EXT_SWIFT_BANK;
        }

        throw new NoSuchElementException( "Bad int value " + l + " for " + BnkTypeEnum.class.getName() );
    }

 Override
public String toString() {

    if( titles == null ) {

        final ResourceBundle bundle = GOBundles.getBundle("go_cat");
        final BnkTypeEnum[] enumConstants = BnkTypeEnum.class.getEnumConstants();

        titles = new String[enumConstants.length];
        for( int i = 0; i < enumConstants.length; i++ )
            titles[i] = bundle.getString( Integer.toString( enumConstants[i].type ) );

    }

    return titles[this.ordinal()];
}

*/

    /** */
    public enum CreateMode {
        /* Новый */
        NEW,
        /* Обратный выкуп */
        BUYBACK;

        private static String[] titles = null;

        static {

            ResourceBundle bundle = ECDBundles.ecdBundle();

            titles = new String[values().length];
            for ( CreateMode e : values()) {
                titles[e.ordinal()] = ECDBundles.ecdBundle().getString( e.name() );
            }
        }
        @Override
        public String toString() {
            return titles[ordinal()];
        }


        public int toInt() {
            return this.ordinal() + 1;
        }

        public long toLong() {
            return (long)toInt();
        }

    }

    /** Типы дат используемых при загрузке или завдения договора */
    public enum DateTypeEnum {
        accept,             // дата заключения договора
        cession_buy,        // дата покупки договора - цессии
        cession_nextPayment,// дата ближайшего после покупки платежа - цессии
        end,                // дата окончания кредитного договора
        last_discharge,     // дата последнего погашения
        original_date,      // первоначальная дата покупки(цессия)
        original_date_end,  // первоначальная дата окончания договора
        date_of_issue;       // дата выдачи кредита

        private static String[] titles = null;

        static {

            ResourceBundle bundle = ECDBundles.ecdBundle();

            titles = new String[values().length];
            for( DateTypeEnum e : values()) {
                titles[e.ordinal()] = ECDBundles.ecdBundle().getString( e.name() );
            }
        }
        public int toInt() { return this.ordinal() + 1; }
        public long toLong() { return (long)toInt(); }
        @Override
        public String toString() {
            return titles[ordinal()];
        }
    }

    /** Типы сумм используемых при загрузке признак * - сумма действует на весь договор, если нет то на часть */
    public enum SumTypeEnum {
        agr, // * Сумма договора
        monthly, // * Сумма ежемесячного платежа
        overdue, // Сумма просроченной задолженности
        current_procent, // Сумма текущих процентов
        overdue_procent, // Сумма просроченных процентов
        penny_main, // Штраф (осн. долг)
        penny_procent, // Штраф на проценты
        //        cession_buy,				// Сумма покупки осн долг - убрано из общих сумм договора, в сумму части debt
        current_procent_on_overdue, // Сумма текущих процентов на просроченную задолженность		( v 3.1.0, ssu )
        overdue_procent_on_overdue, // Сумма просроченных процентов на просроченную задолженность	( v 3.1.0, ssu )
        premium, // * Сумма премии	( v 3.2.0, ssu, #146035 )
        commission, // Сумма комиссий
        debt,        // Сумма покупки осн долг
        calc_procent;// расчитанный процент на интервале включающем дату покупки

        /**
         * Тип суммы действует на уровне части
         */
        public boolean isPartLevel() {
            switch (this) {
                case premium:
                case agr:
                case monthly:
                    return false;
            }
            return true;
        }

        private static String[] titles = null;

        static {

            ResourceBundle bundle = ECDBundles.ecdBundle();

            titles = new String[values().length];
            for( SumTypeEnum e : values()) {
                titles[e.ordinal()] = ECDBundles.ecdBundle().getString( e.name() );
            }
        }
        public int toInt() { return this.ordinal() + 1; }
        public long toLong() { return (long)toInt(); }
        @Override
        public String toString() {
            return titles[ordinal()];
        }

    }

    /** Тип приобретения */
    public enum PurchaseTypeEnum {

        NOMINAL, //номинал
        DISCOUNT, //дисконт
        PREMIUM, // премия
        NONE;

        @Override
        public String toString() {
            switch (this) {
                case NOMINAL:
                    return "номинал";
                case DISCOUNT:
                    return "дисконт";
                case PREMIUM:
                    return "премия";
                default:
                    return " ";
            }
        }

        public static PurchaseTypeEnum fromInt(int i) {
            switch (i) {
                case 0:
                    return NOMINAL;
                case 1:
                    return DISCOUNT;
                case 2:
                    return PREMIUM;
                case 3:
                    return NONE;
                default:
                    return null;
            }
        }
    }

    /** */
    public enum CoefficientTypeEnum {
        discount, // Дисконтирования
        psk;       // Полная стоимость кредита (ПСК)

        private static String[] titles = null;

        static {

            ResourceBundle bundle = ECDBundles.ecdBundle();

            titles = new String[values().length];
            for ( CoefficientTypeEnum e : values()) {
                titles[e.ordinal()] = ECDBundles.ecdBundle().getString( e.name() );
            }
        }
        @Override
        public String toString() {
            return titles[ordinal()];
        }

    }

    /** Виды просрочек */
    public enum OverdueTypeEnum {
        // количество дней просрочки в части по основному долгу
        days_of_delay,
        // количество дней просрочки в части по процентам
        days_of_delay_percent,
        // КОЛИЧЕСТВО ДНЕЙ ПРОСРОЧКИ % НА ПРОСРОЧЕННЫЕ СРЕДСТВА
        //days_of_delay_percent_on_ovd
        days_of_del_prcnt_onovd;

        private static String[] titles = null;

        static {

            ResourceBundle bundle = ECDBundles.ecdBundle();

            titles = new String[values().length];
            for ( OverdueTypeEnum e : values()) {
                titles[e.ordinal()] = ECDBundles.ecdBundle().getString( e.name() );
            }
        }
        @Override
        public String toString() {
            return titles[ordinal()];
        }

    }

    /**
     * типы пеней
     */
    public enum PenaltyTypeEnum {
        DEBT,    // Основной долг
        PERCENT, // Проценты
        OVERDUE;  // Просроченный долг

        private static String[] titles = null;

        static {

            ResourceBundle bundle = ECDBundles.ecdBundle();

            titles = new String[values().length];
            for ( PenaltyTypeEnum e : values()) {
                titles[e.ordinal()] = ECDBundles.ecdBundle().getString( e.name() );
            }
        }
        @Override
        public String toString() {
            return titles[ordinal()];
        }

    }

    /** Типы ставок */
    public enum RateTypeEnum {
        interest_rate,
        interest_rate_on_overdue_debt;		// процентная ставка на просроченные средства

        private static String[] titles = null;

        static {

            ResourceBundle bundle = ECDBundles.ecdBundle();

            titles = new String[values().length];
            for( RateTypeEnum e : values() ) {
                titles[e.ordinal()] = ECDBundles.ecdBundle().getString( e.name() );
            }
        }
        @Override
        public String toString() {
            return titles[ordinal()];
        }
    }


    private BigDecimal agrId;
    private BigDecimal initialId;
    private Long mdaId = 0L;
    private String currency;
    private CreateMode createMode = CreateMode.NEW;
    private PurchaseTypeEnum purchaseType;
    private Long cusId = 0L;
    private String jurNum;
    private String uuid;
    private String note;
    private Long saleId = 0L;
    private Long goalId = 0L;
    private int periodY;
    private int periodM;
    private int periodD;
    private boolean owd;
    private String finResult;

    private final Map<DateTypeEnum, LocalDate> dateMap = new EnumMap<>( DateTypeEnum.class );
    private final Map<SumTypeEnum, BigDecimal> sumMap = new EnumMap<>( SumTypeEnum.class );
    private final Map<CoefficientTypeEnum, BigDecimal> coefficientMap = new EnumMap<>( CoefficientTypeEnum.class );

    static <K, V> void putValue( Map<K, V> map, K key, V value ) {
        Objects.requireNonNull( key, "key" );
        if( value == null )
            map.remove( key );
        else
            map.put( key, value );
    }

    public LocalDate getDate( DateTypeEnum type ) {
        return dateMap.get( type );
    }

    public void setDate( DateTypeEnum type, LocalDate value ) {
        putValue( dateMap, type, value );
    }

    public BigDecimal getSum( SumTypeEnum type ) {
        return sumMap.get( type );
    }

    public void setSum( SumTypeEnum type, BigDecimal value ) {
        putValue( sumMap, type, value );
    }

    public BigDecimal getCoefficient( CoefficientTypeEnum type ) {
        return coefficientMap.get( type );
    }

    public void setCoefficient( CoefficientTypeEnum type, BigDecimal value ) {
        putValue( coefficientMap, type, value );
    }

    public BigDecimal getAgrId() {
        return agrId;
    }

    public void setAgrId( BigDecimal value ) {
        this.agrId = value;
    }

    public BigDecimal getInitialId() {
        return initialId;
    }

    public void setInitialId( BigDecimal value ) {
        this.initialId = value;
    }

    public Long getMdaId() {
        return mdaId;
    }

    public void setMdaId( Long value ) {
        this.mdaId = value;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency( String value ) {
        this.currency = value;
    }

    public CreateMode getCreateMode() {
        return createMode;
    }

    public void setCreateMode( CreateMode value ) {
        this.createMode = value;
    }

    public PurchaseTypeEnum getPurchaseType() {
        return purchaseType;
    }

    public void setPurchaseType( PurchaseTypeEnum value ) {
        this.purchaseType = value;
    }

    public Long getCusId() {
        return cusId;
    }

    public void setCusId( Long value ) {
        this.cusId = value;
    }

    public String getJurNum() {
        return jurNum;
    }

    public void setJurNum( String value ) {
        this.jurNum = value;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid( String value ) {
        this.uuid = value;
    }

    public String getNote() {
        return note;
    }

    public void setNote( String value ) {
        this.note = value;
    }

    public Long getSaleId() {
        return saleId;
    }

    public void setSaleId( Long value ) {
        this.saleId = value;
    }

    public Long getGoalId() {
        return goalId;
    }

    public void setGoalId( Long value ) {
        this.goalId = value;
    }

    public int getPeriodY() {
        return periodY;
    }

    public void setPeriodY( int value ) {
        this.periodY = value;
    }

    public int getPeriodM() {
        return periodM;
    }

    public void setPeriodM( int value ) {
        this.periodM = value;
    }

    public int getPeriodD() {
        return periodD;
    }

    public void setPeriodD( int value ) {
        this.periodD = value;
    }

    public boolean isOwd() {
        return owd;
    }

    public void setOwd( boolean value ) {
        this.owd = value;
    }

    public String getFinResult() {
        return finResult;
    }

    public void setFinResult( String value ) {
        this.finResult = value;
    }

    // JavaBean accessors for the form's FXEntity; each value has one source of truth.
    public LocalDate getAcceptDate() {
        return getDate( DateTypeEnum.accept );
    }

    public void setAcceptDate( LocalDate value ) {
        setDate( DateTypeEnum.accept, value );
    }

    public LocalDate getOriginalDate() {
        return getDate( DateTypeEnum.original_date );
    }

    public void setOriginalDate( LocalDate value ) {
        setDate( DateTypeEnum.original_date, value );
    }

    public LocalDate getOriginalDateEnd() {
        return getDate( DateTypeEnum.original_date_end );
    }

    public void setOriginalDateEnd( LocalDate value ) {
        setDate( DateTypeEnum.original_date_end, value );
    }

    public BigDecimal getPremium() {
        return getSum( SumTypeEnum.premium );
    }

    public void setPremium( BigDecimal value ) {
        setSum( SumTypeEnum.premium, value );
    }

    public BigDecimal getAgrSum() {
        return getSum( SumTypeEnum.agr );
    }

    public void setAgrSum( BigDecimal value ) {
        setSum( SumTypeEnum.agr, value );
    }

    public BigDecimal getMonthlySum() {
        return getSum( SumTypeEnum.monthly );
    }

    public void setMonthlySum( BigDecimal value ) {
        setSum( SumTypeEnum.monthly, value );
    }

    public BigDecimal getDiscount() {
        return getCoefficient( CoefficientTypeEnum.discount );
    }

    public void setDiscount( BigDecimal value ) {
        setCoefficient( CoefficientTypeEnum.discount, value );
    }

    public boolean isSetPeriod() {
        return getPeriodY() != 0 || getPeriodM() != 0 || getPeriodD() != 0;
    }

    private final NavigableMap<Integer, AgrPart> parts = new TreeMap<>();

    public Collection<AgrPart> getParts() {
        return Collections.unmodifiableCollection( parts.values() );
    }

    public AgrPart addPart() {
        return part( parts.isEmpty() ? 1 : Math.incrementExact( parts.lastKey() ) );
    }

    public boolean removePart( AgrPart part ) {
        return part != null && parts.size() > 1
                && parts.remove( part.partNum(), part );
    }

    /** */
    public AgrPart part( int n )
    {
        if( n <= 0 )
            throw new IllegalArgumentException( "Номер части должен быть положительным: " + n );

        return parts.computeIfAbsent( n, AgrPart::new );
    }

    /** */
    public void saveXml( IDco dc ) {

        dc = dc.e("CDA");

        if (getAgrId() != null)
            dc.a("NCDAAGRID").set(getAgrId());

        if (getInitialId() != null)
            dc.e("initial_id").set(getInitialId());

        if (!S.isNullOrEmpty(getJurNum() ))
            dc.e("identifier").set(getJurNum());

        if( !S.isNullOrEmpty(getUuid() ))
            dc.e("uuid").set(getUuid());

        if( !S.isNullOrEmpty(getCurrency() ))
            dc.e("currency").set(getCurrency());

        dc.e("CDA_CUS").a("ICUSNUM").set( getCusId() == null ? 0L : getCusId() );

        dc.e("CDA_MDA").a("IMD2NUM").set( getMdaId() == null ? 0L : getMdaId() );

        // Портфель, пока сохраняем только ID
        if (getSaleId() != null && getSaleId() != 0)
            dc.e("CDA_PFL").a("ICDSALEID").set(getSaleId());

        // Цель кредитования
        if (getGoalId() != null && getGoalId() != 0)
            dc.e("CDA_PURPOSE").a("ICDAPURPOSE").set(getGoalId());

        if (isSetPeriod()) 
        {
            IDco dc1 = dc.e("CDA_PERIOD");

            if (getPeriodY() != 0)
                dc1.e("years").set(getPeriodY());

            if (getPeriodM() != 0)
                dc1.e("months").set(getPeriodM());

            if (getPeriodD() != 0)
                dc1.e("days").set(getPeriodD());
        }

        if( !S.isNullOrEmpty(getNote()) )
            dc.e("cdaNote").cdata( getNote() );


        dc.e("owd").set( isOwd() );

        for (DateTypeEnum e : DateTypeEnum.values())
        {
            if( dateMap.containsKey(e) && dateMap.get(e) != null ) {
                IDco d = dc.e("CDA_DATE").append("item");
                d.a("id").set(e.name());
                d.set(dateMap.get(e));
            }
        }

        for( SumTypeEnum e : SumTypeEnum.values() ) {

            if( sumMap.containsKey(e) && sumMap.get(e) != null ) {
                IDco d = dc.e("CDA_SUM").append("item");
                d.a("id").set(e.name());
                d.set(sumMap.get(e));
            }
        }

        if( getPurchaseType() != null )
            dc.e("purchase_type").set(getPurchaseType().ordinal());

        for( CoefficientTypeEnum e : CoefficientTypeEnum.values() )
        {
            if( coefficientMap.containsKey(e) && coefficientMap.get(e) != null ) {
                IDco d = dc.e("CDA_COEFF").append("item");
                d.a("id").set(e.name());
                d.set(coefficientMap.get(e));
            }
        }

        // многочастевая обработка //
        IDco partDco = dc.e("CDA_PART");
        //
        for(AgrPart part : parts.values() ) {
            part.saveXml( partDco );
        }
    }

    /** */
    public static AgrModel loadXml( IDco dc )
    {
        Objects.requireNonNull(dc, "dc" );
        dc = dc.single("//CDA").orElseThrow(()->new IllegalStateException("Отсутсвует узел 'CDA'"));

        final AgrModel agr = new AgrModel();

        dc.select("CDA_PART/item").forEach( x -> {
            final AgrPart part = AgrPart.loadXml( x );
            if( agr.parts.putIfAbsent( part.partNum(), part ) != null )
                throw new IllegalStateException( "Повторный номер части: " + part.partNum() );
        });

        if( dc.hasAttribute("NCDAAGRID") )
            agr.setAgrId( dc.a("NCDAAGRID").value(BigDecimal.class) );

        agr.setInitialId( dc.getIfPresent("initial_id", BigDecimal.class ) );
        agr.setJurNum( (String) dc.getIfPresent("identifier") );
        agr.setUuid( (String) dc.getIfPresent("uuid") );
        agr.setCurrency( (String) dc.getIfPresent("currency") );

        final Integer purchaseType = dc.getIfPresent("purchase_type", Integer.class);
        agr.setPurchaseType( purchaseType == null ? null : PurchaseTypeEnum.fromInt( purchaseType ) );

        dc.single("CDA_CUS/@ICUSNUM").ifPresent( x -> agr.setCusId( x.value(Long.class) ) );
        dc.single("CDA_MDA/@IMD2NUM").ifPresent( x -> agr.setMdaId( x.value(Long.class) ) );
        dc.single("CDA_PFL/@ICDSALEID").ifPresent( x -> agr.setSaleId( x.value(Long.class) ) );
        dc.single("CDA_PURPOSE/@ICDAPURPOSE").ifPresent( x -> agr.setGoalId( x.value(Long.class) ) );

        dc.select("CDA_PERIOD/*").forEach( x -> {
            switch( x.getName() ) {
                case "years":  agr.setPeriodY( x.value(Integer.class) ); break;
                case "months": agr.setPeriodM( x.value(Integer.class) ); break;
                case "days":   agr.setPeriodD( x.value(Integer.class) ); break;
            }
        });
        agr.setNote( (String) dc.getIfPresent("cdaNote" ) );
        agr.setOwd ( U.nvl( dc.getIfPresent( "owd", Boolean.class ), Boolean.FALSE ) );

        dc.select("CDA_DATE/item").forEach( x ->
            {
                if( x.hasAttribute("id") )
                {
                    String id = x.a("id").get().toString();
                    agr.setDate( AgrModel.DateTypeEnum.valueOf(id), x.value(LocalDate.class) );
                }
                else
                    System.out.println("Отсутствует атрибут 'id' в элементе CDA_DATE/item");
            }
        );

        dc.select("CDA_SUM/item").forEach( x ->
            {
                if( x.hasAttribute("id") )
                {
                    String id = x.a("id").get().toString();
                    agr.setSum( AgrModel.SumTypeEnum.valueOf(id), x.value(BigDecimal.class) );
                }
                else
                    System.out.println("Отсутствует атрибут 'id' в элементе CDA_SUM/item");
            }
        );

        dc.select("CDA_COEFF/item").forEach( x ->
                {
                    if( x.hasAttribute("id") )
                    {
                        String id = x.a("id").get().toString();
                        agr.setCoefficient( AgrModel.CoefficientTypeEnum.valueOf(id), x.value(BigDecimal.class) );
                    }
                    else
                        System.out.println("Отсутствует атрибут 'id' в элементе CDA_COEFF/item");
                }
        );

        return agr;
    }

}
