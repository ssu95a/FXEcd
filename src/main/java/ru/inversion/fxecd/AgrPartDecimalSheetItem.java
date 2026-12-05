package ru.inversion.fxecd;



import java.math.BigDecimal;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** */
public class AgrPartDecimalSheetItem extends AgrPartSheetItem<BigDecimal> {

    final String  category, name;
    final Supplier<BigDecimal> getter;
    final Consumer<BigDecimal> setter;

    /** */
    public AgrPartDecimalSheetItem( String category, String name, AgrPart agrPart,
                                   Supplier<BigDecimal> getter, Consumer<BigDecimal> setter )
    {
        super(agrPart);
        this.category = category;
        this.getter   = getter;
        this.setter   = setter;
        this.name     = name;
    }

    @Override
    public Class<BigDecimal> getType() {
        return BigDecimal.class;
    }

    @Override
    public String getCategory() {
        return category;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription( ) {
        return super.getDescription();
    }

    @Override
    protected BigDecimal readValue() {
        return getter.get();
    }

    @Override
    protected void writeValue( BigDecimal value ) {
        setter.accept( value );
    }
}
