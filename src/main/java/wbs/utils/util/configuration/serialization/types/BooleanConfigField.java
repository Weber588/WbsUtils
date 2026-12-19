package wbs.utils.util.configuration.serialization.types;

import wbs.utils.util.configuration.serialization.ConfigDialogField;
import wbs.utils.util.configuration.serialization.types.BooleanFieldConfigAdapter.ConfigBoolean;
import wbs.utils.util.plugin.WbsAbstractSettings;

import java.lang.reflect.Field;

public class BooleanConfigField extends ConfigDialogField<Boolean, ConfigBoolean> implements BooleanFieldConfigAdapter {
    public BooleanConfigField(Field field, WbsAbstractSettings settings) {
        super(field, settings);
    }

    @Override
    protected Class<ConfigBoolean> getAnnotationType() {
        return ConfigBoolean.class;
    }

    @Override
    public Boolean getDefault(Object forObject) {
        return annotation.defaultValue();
    }

}
