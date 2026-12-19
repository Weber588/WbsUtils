package wbs.utils.util.configuration.serialization.types;

import wbs.utils.util.configuration.serialization.ConfigDialogField;
import wbs.utils.util.plugin.WbsAbstractSettings;

import java.lang.reflect.Field;

public class EnumConfigField<T extends Enum<T>> extends ConfigDialogField<T, EnumFieldConfigAdapter.ConfigEnum> implements EnumFieldConfigAdapter<T> {
    public EnumConfigField(Field field, WbsAbstractSettings settings) {
        super(field, settings);
    }

    @Override
    public T getDefault(Object forObject) {
        return Enum.valueOf(clazz, annotation.defaultValue());
    }

    @Override
    protected Class<EnumFieldConfigAdapter.ConfigEnum> getAnnotationType() {
        return EnumFieldConfigAdapter.ConfigEnum.class;
    }
}
