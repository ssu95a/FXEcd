package ru.inversion.fxecd;

import javafx.beans.property.Property;
import javafx.beans.value.ObservableValue;
import org.controlsfx.control.PropertySheet;
import ru.inversion.utils.converter.TypeConverter;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class AgrPartSheetItem<T> implements PropertySheet.Item{

    final AgrPart agrPart;

    public AgrPartSheetItem(AgrPart agrPart) {
        this.agrPart  = agrPart;
    }

    @Override
    public Class<T> getType() {
        return null;
    }

    @Override
    public String getDescription() {
        return null;
    }

    @Override
    public Object getValue() {
        return propertyValue().getValue();
    }

    @Override
    public void setValue(Object o) {
        propertyValue().setValue(TypeConverter.convert(o, getType()));
    }

    @Override
    public boolean isEditable() {
        return true;
    }

    public Optional<ObservableValue<? extends Object>> getObservableValue() {
        return Optional.of(propertyValue());
    }

    abstract protected Property<T> propertyValue();


    /** */
    static public List<AgrPartSheetItem<?>> makeList( AgrModel model, int n )
    {
        return makeList( model.part(n) );
    }

    static public List<AgrPartSheetItem<?>> makeList( AgrPart part )
    {
        final List<AgrPartSheetItem<?>> items = new ArrayList<>();
        //
        AgrModel.SumTypeEnum[] sums = AgrModel.SumTypeEnum.values();
        //
        for( AgrModel.SumTypeEnum e : sums )
        {
            if( e == AgrModel.SumTypeEnum.calc_procent )
                continue;

            if (e.isPartLevel())
                items.add(new AgrPartMoneySheetItem(e, part));
        }

        AgrModel.RateTypeEnum[] rates = AgrModel.RateTypeEnum.values();
        //
        for( AgrModel.RateTypeEnum e : rates )
            items.add( new AgrPartDecimalSheetItem("2. Ставки", e.name(), part, part.rate(e)) );

        AgrModel.PenaltyTypeEnum[] penalties = {AgrModel.PenaltyTypeEnum.DEBT, AgrModel.PenaltyTypeEnum.PERCENT};
        //
        for( AgrModel.PenaltyTypeEnum e : penalties )
            items.add( new AgrPartDecimalSheetItem("3. Пени", e.name(), part, part.penalty(e)) );

        AgrModel.OverdueTypeEnum[] overdues = AgrModel.OverdueTypeEnum.values();
        //
        for( AgrModel.OverdueTypeEnum e : overdues )
            items.add( new AgrPartIntSheetItem( e, part) );

        AgrModel.DateTypeEnum[] dates = {AgrModel.DateTypeEnum.end}; //AgrModel.DateTypeEnum.values();
        //
        for( AgrModel.DateTypeEnum e : dates )
             items.add( new AgrPartDateSheetItem( e, part) );


        return items;
    }

}
