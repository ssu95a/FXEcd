package ru.inversion.fxecd;


import javafx.beans.property.Property;

import java.math.BigDecimal;
import java.time.LocalDate;

/** */
public class AgrPartDateSheetItem extends AgrPartSheetItem<LocalDate> {

    final AgrModel.DateTypeEnum dateType;

    public AgrPartDateSheetItem(AgrModel.DateTypeEnum dateType, AgrPart agrPart) {
        super(agrPart);
        this.dateType = dateType;
    }

    @Override
    public Class<LocalDate> getType() {
        return LocalDate.class;
    }

    @Override
    public String getCategory() {
        return "5. Даты";
    }

    @Override
    public String getName() {
        return dateType.toString();
    }

    @Override
    public String getDescription( ) {
        return super.getDescription();
    }

    @Override
    protected Property<LocalDate> propertyValue() {
        return agrPart.date(dateType);
    }
}
