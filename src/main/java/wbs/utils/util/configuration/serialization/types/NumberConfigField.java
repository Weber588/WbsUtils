package wbs.utils.util.configuration.serialization.types;

import wbs.utils.util.configuration.serialization.ConfigDialogField;
import wbs.utils.util.math.WbsPrimitives;
import wbs.utils.util.plugin.WbsAbstractSettings;

import java.lang.reflect.Field;

public class NumberConfigField<T extends Number> extends ConfigDialogField<T, NumberConfigField.ConfigNumber> implements NumberFieldConfigAdapter<T> {
    public NumberConfigField(Field field, WbsAbstractSettings settings) {
        super(field, settings);
    }

    @Override
    protected Class<ConfigNumber> getAnnotationType() {
        return ConfigNumber.class;
    }

    @Override
    public T getDefault(Object forObject) {
        return WbsPrimitives.convertNumber(annotation.defaultValue(), clazz);
    }
}
