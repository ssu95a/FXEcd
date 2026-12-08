package ru.inversion.fxecd;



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
        return dateType == AgrModel.DateTypeEnum.end ? "Дата окончания договора" : dateType.toString();
    }

    @Override
    public String getDescription( ) {
        return dateType.toString();
    }

    @Override
    protected LocalDate readValue() {
        return agrPart.getDate( dateType );
    }

    @Override
    protected void writeValue( LocalDate value ) {
        agrPart.setDate( dateType, value );
    }
}
