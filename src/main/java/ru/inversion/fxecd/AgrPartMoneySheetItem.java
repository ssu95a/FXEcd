package ru.inversion.fxecd;


import javafx.beans.value.ObservableValue;
import org.controlsfx.control.PropertySheet;
import org.controlsfx.property.editor.AbstractPropertyEditor;
import org.controlsfx.property.editor.PropertyEditor;
import ru.inversion.fx.form.controls.JInvMoneyField;

import java.math.BigDecimal;
import java.util.Optional;

/** */
public class AgrPartMoneySheetItem extends AgrPartSheetItem<BigDecimal> {

    final AgrModel.SumTypeEnum sumType;

    public AgrPartMoneySheetItem(AgrModel.SumTypeEnum sumType, AgrPart agrPart) {
        super(agrPart);
        this.sumType = sumType;
    }

    @Override
    public Class<BigDecimal> getType() {
        return BigDecimal.class;
    }

    @Override
    public String getCategory() {
        return "1. Суммы";
    }

    @Override
    public String getName() {
        return sumType.toString();
    }

    @Override
    public String getDescription() {
        return super.getDescription();
    }

    @Override
    protected BigDecimal readValue() {
        return agrPart.getSum( sumType );
    }

    @Override
    protected void writeValue( BigDecimal value ) {
        agrPart.setSum( sumType, value );
    }

    @Override
    public Optional<Class<? extends PropertyEditor<?>>> getPropertyEditorClass() {
        return Optional.of( MoneyEditor.class );
    }

    public static class MoneyEditor extends AbstractPropertyEditor<BigDecimal,JInvMoneyField> {

        public MoneyEditor( PropertySheet.Item property ) {
            super( property, new JInvMoneyField() );
        }

        @Override
        protected ObservableValue<BigDecimal> getObservableValue() {
            return this.getEditor().valueProperty();
        }

        @Override
        public BigDecimal getValue() {
            return this.getEditor().getValue();
        }

        @Override
        public void setValue(BigDecimal v) {
            this.getEditor().setValue(v);
        }
    }
}