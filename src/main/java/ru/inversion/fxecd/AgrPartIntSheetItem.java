package ru.inversion.fxecd;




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
        switch (overdueType) {
            case days_of_delay: return "Дни просрочки основного долга";
            case days_of_delay_percent: return "Дни просрочки процентов";
            case days_of_del_prcnt_onovd: return "Дни просрочки % на просрочку";
            default: return overdueType.toString();
        }
    }

    @Override
    public String getDescription( ) {
        return overdueType.toString();
    }

    @Override
    protected Integer readValue() {
        return agrPart.getOverdue( overdueType );
    }

    @Override
    protected void writeValue( Integer value ) {
        agrPart.setOverdue( overdueType, value );
    }
}
