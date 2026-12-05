package ru.inversion.fxecd;


import javafx.beans.property.*;
import ru.inversion.utils.S;
import ru.inversion.utils.U;
import ru.inversion.utils.dco.IDco;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;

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


    /* Номер, договора */
    private SimpleObjectProperty<BigDecimal> agrIdProperty = new SimpleObjectProperty<>(this,"agrId" );

    private SimpleObjectProperty<BigDecimal> initialIdProperty = new SimpleObjectProperty<>(this,"initialId" );

    /* Номер, макета */
    private LongProperty mdaIdProperty = new SimpleLongProperty(this,"mdaId",  0L );

    /* Валюта */
    private StringProperty currencyProperty = new SimpleStringProperty(this,"currency"  );

    /* Режим создания */
    private ObjectProperty<CreateMode> createModeProperty = new SimpleObjectProperty<>(this,"createMode", CreateMode.NEW  );

    /* Тип приобретения */
    private ObjectProperty<PurchaseTypeEnum> purchaseTypeProperty = new SimpleObjectProperty<>(this,"PurchaseType" );

    /* Номер, клиента */
    private LongProperty cusIdProperty = new SimpleLongProperty(this,"cusId",  0L );

    /* Юр номер договора */
    private StringProperty jurNumProperty = new SimpleStringProperty(this,"jurNum"  );

    /* uuid договора */
    private StringProperty uuidProperty = new SimpleStringProperty(this,"uuid"  );

    /* примечание к договору */
    private StringProperty noteProperty = new SimpleStringProperty(this,"note"  );

    /* Номер, портфеля */
    private LongProperty saleIdProperty = new SimpleLongProperty(this,"saleId",  0L );

    /* Цель, кредитования */
    private LongProperty goalIdProperty = new SimpleLongProperty(this,"goalId",  0L );
    public long getGoalId() {
        return goalIdProperty.get();
    }
    public void setGoalId(long goalIdProperty) {
        this.goalIdProperty.set(goalIdProperty);
    }

    /* Срок */
    /* Лет */
    private IntegerProperty periodYProperty = new SimpleIntegerProperty(this,"periodY");
    /* Месяц */
    private IntegerProperty periodMProperty = new SimpleIntegerProperty(this,"periodM");
    /* Дней */
    private IntegerProperty periodDProperty = new SimpleIntegerProperty(this,"periodD");

    /* Оплата ОД в первый рабочий день */
    private BooleanProperty owdProperty = new SimpleBooleanProperty(this,"owd", false);

    /* Относить на финансовый результат */
    private String finResult = null;

    private ObjectProperty<BigDecimal> discountProperty = new SimpleObjectProperty<>(this,"discount");


    final private Map<DateTypeEnum,SimpleObjectProperty<LocalDate>> dateMap = new EnumMap<>(DateTypeEnum.class);
    final private Map<SumTypeEnum,SimpleObjectProperty<BigDecimal>> sumMap = new EnumMap<>(SumTypeEnum.class);
    final private Map<CoefficientTypeEnum,SimpleObjectProperty<BigDecimal>> coefficientMap = new EnumMap<>(CoefficientTypeEnum.class);


    /* Дата по типу */
    public SimpleObjectProperty<LocalDate> date(DateTypeEnum type)
    {
        return dateMap.computeIfAbsent(type, t->new SimpleObjectProperty<>(this, type.name() ) );
    }

    /* Сумма по типу */
    public SimpleObjectProperty<BigDecimal> sum(SumTypeEnum type)
    {
        return sumMap.computeIfAbsent(type, t->new SimpleObjectProperty<>(this, type.name() ) );
    }

    public SimpleObjectProperty<BigDecimal> coefficient(CoefficientTypeEnum type)
    {
        return coefficientMap.computeIfAbsent(type, t->new SimpleObjectProperty<>(this, type.name() ) );
    }



    /** */
    public LongProperty goalIdProperty() {
        return goalIdProperty;
    }

    /** */
    public BigDecimal getDiscountProperty() {
        return discountProperty.get();
    }
    public void setDiscountProperty(BigDecimal discountProperty) { this.discountProperty.set(discountProperty); }
    public ObjectProperty<BigDecimal> discountProperty() { return discountProperty; }


    public BigDecimal getAgrId() {
        return agrIdProperty.get();
    }

    public SimpleObjectProperty<BigDecimal>  agrIdProperty() {
        return agrIdProperty;
    }

    public void setAgrId(BigDecimal agrIdProperty) {
        this.agrIdProperty.set(agrIdProperty);
    }

    public long getMdaId() {
        return mdaIdProperty.get();
    }
    public LongProperty mdaIdProperty() {
        return mdaIdProperty;
    }
    public void setMdaId(long mdaIdProperty) {
        this.mdaIdProperty.set(mdaIdProperty);
    }

    public String getCurrency() {
        return currencyProperty.get();
    }

    public StringProperty currencyProperty() {
        return currencyProperty;
    }

    public void setCurrency(String currency) {
        this.currencyProperty.set(currency);
    }

    public CreateMode getCreateMode() {
        return createModeProperty.get();
    }

    public ObjectProperty<CreateMode> createModeProperty() {
        return createModeProperty;
    }

    public void setCreateMode(CreateMode createModeProperty) {
        this.createModeProperty.set(createModeProperty);
    }

    public PurchaseTypeEnum getPurchaseType() {
        return purchaseTypeProperty.get();
    }
    public ObjectProperty<PurchaseTypeEnum> purchaseTypeProperty() {
        return purchaseTypeProperty;
    }
    public void setPurchaseType(PurchaseTypeEnum type) {
        this.purchaseTypeProperty.set(type);
    }

    public LongProperty cusIdProperty() {
        return cusIdProperty;
    }
    public long getCusId() {
        return cusIdProperty.get();
    }
    public void setCusId(long cusId) {
        this.cusIdProperty.set(cusId);
    }

    public String getJurNum() {
        return jurNumProperty.get();
    }

    public StringProperty jurNumProperty() {
        return jurNumProperty;
    }

    public void setJurNum(String jurNumProperty) {
        this.jurNumProperty.set(jurNumProperty);
    }

    public StringProperty uuidProperty() {
        return uuidProperty;
    }
    public String getUuid() {
        return uuidProperty.get();
    }
    public void setUuid(String uuid) {
        this.uuidProperty.set(uuid);
    }

    public StringProperty noteProperty() {
        return noteProperty;
    }
    public String getNote() {
        return noteProperty.get();
    }
    public void setNote(String note) {
        this.noteProperty.set(note);
    }


    public LongProperty saleIdProperty() {
        return saleIdProperty;
    }
    public long getSaleId() { return saleIdProperty.get(); }
    public void setSaleId(long saleId) {
        this.saleIdProperty.set(saleId);
    }

    public IntegerProperty periodYProperty() {
        return periodYProperty;
    }
    public int getPeriodY() {
        return periodYProperty.get();
    }
    public void setPeriodY(int periodY) {
        this.periodYProperty.set(periodY);
    }

    public IntegerProperty periodMProperty() {
        return periodMProperty;
    }
    public int getPeriodM() {
        return periodMProperty().get();
    }
    public void setPeriodM(int periodM) {
        this.periodMProperty().set(periodM);
    }

    public IntegerProperty periodDProperty() {
        return periodDProperty;
    }
    public int getPeriodD() {
        return periodDProperty.get();
    }
    public void setPeriodD(int periodD) {
        this.periodDProperty.set(periodD);
    }

    public BooleanProperty owdProperty() {
        return owdProperty;
    }
    public boolean isOwd() {
        return owdProperty.get();
    }
    public void setOwd(boolean owdProperty) {
        this.owdProperty.set(owdProperty);
    }


    public void setFinResult( String finResult )
    {
        this.finResult = finResult;
    }

    /** */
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

        if (initialIdProperty.getValue() != null)
            dc.e("initial_id").set(initialIdProperty.getValue());

        if (!S.isNullOrEmpty(getJurNum() ))
            dc.e("identifier").set(jurNumProperty().getValue());

        if( !S.isNullOrEmpty(getUuid() ))
            dc.e("uuid").set(getUuid());

        if( !S.isNullOrEmpty(getCurrency() ))
            dc.e("currency").set(getCurrency());

        dc.e("CDA_CUS").a("ICUSNUM").set( getCusId() );

        dc.e("CDA_MDA").a("IMD2NUM").set( getMdaId() );

        // Портфель, пока сохраняем только ID
        if (getSaleId() != 0)
            dc.e("CDA_PFL").a("ICDSALEID").set(getSaleId());

        // Цель кредитования
        if (getGoalId() != 0)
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

        if( !S.isNullOrEmpty(noteProperty().get())  )
            dc.e("cdaNote").cdata( noteProperty().get() );


        dc.e("owd").set( isOwd() );

        for (DateTypeEnum e : DateTypeEnum.values())
        {
            if( dateMap.containsKey(e) && dateMap.get(e).getValue() != null ) {
                IDco d = dc.e("CDA_DATE").append("item");
                d.a("id").set(e.name());
                d.set(dateMap.get(e).getValue());
            }
        }

        for( SumTypeEnum e : SumTypeEnum.values() ) {

            if( sumMap.containsKey(e) && sumMap.get(e).getValue() != null ) {
                IDco d = dc.e("CDA_SUM").append("item");
                d.a("id").set(e.name());
                d.set(sumMap.get(e).getValue());
            }
        }

        if( getPurchaseType() != null )
            dc.e("purchase_type").set(getPurchaseType().ordinal());

        for( CoefficientTypeEnum e : CoefficientTypeEnum.values() )
        {
            if( coefficientMap.containsKey(e) && coefficientMap.get(e).getValue() != null ) {
                IDco d = dc.e("CDA_COEFF").append("item");
                d.a("id").set(e.name());
                d.set(coefficientMap.get(e).getValue());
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
    public static void loadXml( IDco dc, AgrModel agr )
    {
        Objects.requireNonNull(dc, "dc" );
        dc = dc.single("//CDA").orElseThrow(()->new IllegalStateException("Отсутсвует узел 'CDA'"));

        // Разбираем все части до изменения текущей модели.
        final NavigableMap<Integer, AgrPart> loadedParts = new TreeMap<>();
        dc.select("CDA_PART/item").forEach( x -> {
            final AgrPart part = AgrPart.loadXml( x );
            if( loadedParts.putIfAbsent( part.partNum(), part ) != null )
                throw new IllegalStateException( "Повторный номер части: " + part.partNum() );
        });

        if( dc.hasAttribute("NCDAAGRID") )
            agr.setAgrId( dc.a("NCDAAGRID").value(BigDecimal.class) );

        agr.initialIdProperty.set( dc.getIfPresent("initial_id", BigDecimal.class ) );
        agr.jurNumProperty.set   ( (String) dc.getIfPresent("identifier" ) );
        agr.setUuid              ( (String) dc.getIfPresent("uuid" ) );
        agr.setCurrency          ( (String) dc.getIfPresent("currency" ) );
        agr.setPurchaseType      ( AgrModel.PurchaseTypeEnum.fromInt( dc.getIfPresent("purchase_type",  Integer.class ) ) );

        dc.single("CDA_CUS/@ICUSNUM").map(new Function<IDco, Object>() {
            @Override
            public Object apply(IDco x) {
                agr.setCusId(x.value(Long.class));
                return 0L;
            }
        });
        dc.single("CDA_MDA/@IMD2NUM").map(new Function<IDco, Object>() {
            @Override
            public Object apply(IDco x) {
                agr.setMdaId(x.value(Long.class));
                return 0L;
            }
        });
        dc.single("CDA_PFL/@ICDSALEID").map(new Function<IDco, Object>() {
            @Override
            public Object apply(IDco x) {
                agr.setSaleId(x.value(Long.class));
                return 0L;
            }
        });
        dc.single("CDA_PFL/@ICDSALEID").map((Function<IDco, Object>) x -> {
            agr.setSaleId(x.value(Long.class));
            return 0L;
        });

        dc.single("CDA_PURPOSE/@ICDAPURPOSE").map((Function<IDco, Object>) x -> {
            agr.setGoalId(x.value(Long.class));
            return 0L;
        });

        dc.select("//CDA_PERIOD/*", new Function<IDco, Object>() {
            @Override
            public Object apply(IDco x) {
                switch ( x.getName() ) {
                    case "years" : agr.setPeriodY(x.value(Integer.class)); break;
                    case "months": agr.setPeriodM(x.value(Integer.class)); break;
                    case "days"  : agr.setPeriodD(x.value(Integer.class)); break;
                }
                return null;
            }
        });
        agr.setNote( (String) dc.getIfPresent("cdaNote" ) );
        agr.setOwd ( U.nvl( dc.getIfPresent( "owd", Boolean.class ), Boolean.FALSE ) );

        dc.select("CDA_DATE/item").forEach( x ->
            {
                if( x.hasAttribute("id") )
                {
                    String id = x.a("id").get().toString();
                    agr.date( AgrModel.DateTypeEnum.valueOf(id)).set( x.value(LocalDate.class) );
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
                    agr.sum( AgrModel.SumTypeEnum.valueOf(id)).set( x.value(BigDecimal.class) );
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
                        agr.coefficient( AgrModel.CoefficientTypeEnum.valueOf(id)).set( x.value(BigDecimal.class) );
                    }
                    else
                        System.out.println("Отсутствует атрибут 'id' в элементе CDA_COEFF/item");
                }
        );

        agr.parts.clear();
        agr.parts.putAll( loadedParts );
    }

}
