package wbs.utils.util.configuration.serialization;

import org.jetbrains.annotations.Nullable;
import wbs.utils.util.configuration.serialization.types.*;
import wbs.utils.util.math.WbsPrimitives;
import wbs.utils.util.plugin.WbsAbstractSettings;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;

public final class SerializationTypeManager {
    private static final Map<Class<?>, TypeSerializer> REGISTERED = new LinkedHashMap<>();
    private static final Map<Class<?>, FieldSerializer> REGISTERED_FIELDS = new LinkedHashMap<>();
    private static final Map<Class<?>, Class<? extends Annotation>> CONFIG_TYPES = new LinkedHashMap<>();

    static {
        register(Map.class, MapFieldConfigAdapter::anon, MapConfigField::new, MapFieldConfigAdapter.ConfigMap.class);
        register(Number.class, NumberFieldConfigAdapter::anon, NumberConfigField::new, NumberFieldConfigAdapter.ConfigNumber.class);
        register(Enum.class, EnumFieldConfigAdapter::anon, EnumConfigField::new, EnumFieldConfigAdapter.ConfigEnum.class);
        register(Boolean.class, BooleanFieldConfigAdapter::anon, BooleanConfigField::new, BooleanFieldConfigAdapter.ConfigBoolean.class);
    }

    private static void register(Class<?> clazz, TypeSerializer serializer, FieldSerializer fieldSerializer, Class<? extends Annotation> configAnnotation) {
        if (!configAnnotation.isAnnotationPresent(ConfigDefinition.class)) {
            throw new IllegalArgumentException("Annotation passed as config type was not annotated as %s".formatted(ConfigDefinition.class));
        }

        CONFIG_TYPES.put(clazz, configAnnotation);

        REGISTERED.put(clazz, serializer);
        REGISTERED_FIELDS.put(clazz, fieldSerializer);
    }

    @Nullable
    public static Class<? extends Annotation> getConfigType(Class<?> clazz) {
        return getIncludingSubtypes(clazz, CONFIG_TYPES);
    }

    @Nullable
    public static ConfigField<?, ?> getConfigField(Field field, WbsAbstractSettings settings) {
        Class<?> typeClass = WbsPrimitives.box(field.getType());
        FieldSerializer fieldSerializer = getIncludingSubtypes(typeClass, REGISTERED_FIELDS);

        if (fieldSerializer != null) {
            return fieldSerializer.buildField(field, settings);
        }

        return null;
    }

    @Nullable
    public static FieldConfigAdapter<?, ?> getAdapter(Field field, WbsAbstractSettings settings) {
        return getAdapter(field, settings, field.getType());
    }

    @Nullable
    public static FieldConfigAdapter<?, ?> getAdapter(Field field, WbsAbstractSettings settings, Class<?> typeClass) {
        typeClass = WbsPrimitives.box(typeClass);
        TypeSerializer typeSerializer = getIncludingSubtypes(typeClass, REGISTERED);

        if (typeSerializer != null) {
            return typeSerializer.buildSerializer(field, settings, typeClass);
        }

        return null;
    }

    @Nullable
    private static <T> T getIncludingSubtypes(Class<?> type, Map<Class<?>, T> map) {
        Class<?> typeClass = WbsPrimitives.box(type);

        T t = map.get(typeClass);

        if (t != null) {
            return t;
        }

        for (Map.Entry<Class<?>, T> entry : map.entrySet()) {
            Class<?> clazz = entry.getKey();
            if (clazz.isAssignableFrom(typeClass)) {
                return entry.getValue();
            }
        }

        return null;
    }

    @FunctionalInterface
    public interface TypeSerializer {
        FieldConfigAdapter<?, ?> buildSerializer(Field field, WbsAbstractSettings settings, Class<?> serializerClass);
    }

    @FunctionalInterface
    public interface FieldSerializer {
        ConfigField<?, ?> buildField(Field field, WbsAbstractSettings settings);
    }
}
