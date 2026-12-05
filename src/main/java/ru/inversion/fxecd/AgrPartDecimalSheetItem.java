package ru.inversion.fxecd;


import javafx.beans.property.Property;

import java.math.BigDecimal;

/** */
public class AgrPartDecimalSheetItem extends AgrPartSheetItem<BigDecimal> {

    final String  category, name;
    final Property<BigDecimal> property;

    /** */
    public AgrPartDecimalSheetItem( String category, String name, AgrPart agrPart, Property<BigDecimal> property)
    {
        super(agrPart);
        this.category = category;
        this.property = property;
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
    protected Property<BigDecimal> propertyValue() {
        return property;
    }
}
