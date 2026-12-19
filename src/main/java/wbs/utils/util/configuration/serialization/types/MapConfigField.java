package wbs.utils.util.configuration.serialization.types;

import wbs.utils.util.configuration.serialization.ConfigField;
import wbs.utils.util.configuration.serialization.ConfigSerialize;
import wbs.utils.util.configuration.serialization.FieldConfigAdapter;
import wbs.utils.util.configuration.serialization.SerializationTypeManager;
import wbs.utils.util.plugin.WbsAbstractSettings;

import java.lang.annotation.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Objects;

public class MapConfigField<K, T, A extends Annotation> extends ConfigField<Map<K, T>, A> implements MapFieldConfigAdapter<K, T, A> {
    public MapConfigField(Field field, WbsAbstractSettings settings) {
        super(field, settings);
    }

    @Override
    protected Class<A> getAnnotationType() {
        Class<?> valueClass = field.getAnnotation(ConfigMap.class).valueClass();
        //noinspection unchecked
        Class<A> configType = (Class<A>) SerializationTypeManager.getConfigType(valueClass);

        if (configType == null) {
            throw new IllegalArgumentException("No config annotation for %s in %s".formatted(valueClass, SerializationTypeManager.class));
        }

        return configType;
    }

    @Override
    public Map<K, T> getDefault(Object forObject) {
        return readFromField(forObject);
    }

    @Override
    public FieldConfigAdapter<T, A> getInstanceAdapter() {
        Class<?> valueClass = getConfigMap().valueClass();

        //noinspection unchecked
        return (FieldConfigAdapter<T, A>) Objects.requireNonNull(
                SerializationTypeManager.getAdapter(field, settings, valueClass),
                "Map field marked as %s with value type %s did not have a registered SerializationType"
                        .formatted(ConfigSerialize.class.getSimpleName(), valueClass.getSimpleName())
        );
    }

    @Override
    public ConfigMap getConfigMap() {
        return field.getAnnotation(ConfigMap.class);
    }
}
