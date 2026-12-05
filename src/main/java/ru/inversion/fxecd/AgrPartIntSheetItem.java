package ru.inversion.fxecd;


import javafx.beans.property.Property;

import javax.persistence.criteria.CriteriaBuilder;
import java.time.LocalDate;

/** */
public class AgrPartIntSheetItem extends AgrPartSheetItem<Integer> {

    final AgrModel.OverdueTypeEnum overdueType;

    public AgrPartIntSheetItem(AgrModel.OverdueTypeEnum overdueType, AgrPart agrPart) {
        super(agrPart);
        this.overdueType = overdueType;
    }

    @Override
    public Class<Integer> getType() {
        return Integer.class;
    }

    @Override
    public String getCategory() {
        return "4. Просрочка";
    }

    @Override
    public String getName() {
        return overdueType.toString();
    }

    @Override
    public String getDescription( ) {
        return super.getDescription();
    }

    @Override
    protected Property<Integer> propertyValue() {
        return agrPart.overdue(overdueType).asObject();
    }
}
