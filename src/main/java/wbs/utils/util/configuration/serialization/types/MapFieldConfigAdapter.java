package wbs.utils.util.configuration.serialization.types;

import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;
import wbs.utils.WbsUtils;
import wbs.utils.exceptions.InvalidConfigurationException;
import wbs.utils.util.WbsEnums;
import wbs.utils.util.WbsKeyed;
import wbs.utils.util.configuration.WbsValueReader;
import wbs.utils.util.configuration.serialization.ConfigDefinition;
import wbs.utils.util.configuration.serialization.ConfigSerialize;
import wbs.utils.util.configuration.serialization.FieldConfigAdapter;
import wbs.utils.util.configuration.serialization.SerializationTypeManager;
import wbs.utils.util.plugin.WbsAbstractSettings;

import java.lang.annotation.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static wbs.utils.util.configuration.WbsValueReader.MSG_ERROR_ENUM_INVALID;
import static wbs.utils.util.configuration.WbsValueReader.MSG_ERROR_NAMESPACED_KEY_INVALID;

/// //////////////////////////////

public interface MapFieldConfigAdapter<K, V, A extends Annotation> extends FieldConfigAdapter<Map<K, V>, A> {
    static <K, T, A extends Annotation> MapFieldConfigAdapter<?, ?, ?> anon(Field field, WbsAbstractSettings settings, Class<?> clazz) {

        WbsUtils.getInstance().debug("map_config_serialization", "Creating map with clazz: %s".formatted(
                clazz
        ));

        return new MapFieldConfigAdapter<K, T, A>() {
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
            public void logError(String message, @Nullable String directory) {
                settings.logError(message, directory);
            }

            @Override
            public Class<Map<K, T>> getTClass() {
                //noinspection unchecked
                return (Class<Map<K, T>>) (Class<?>) Map.class;
            }

            @Override
            public A getConfig() {
                Class<? extends Annotation> aClass = getConfigClass();

                //noinspection unchecked
                return (A) field.getAnnotation(aClass);
            }

            @Override
            public ConfigMap getConfigMap() {
                return field.getAnnotation(ConfigMap.class);
            }
        };
    }

    @UnknownNullability
    @Override
    default Map<K, V> readFromConfig(WbsValueReader reader, @Nullable Map<K, V> defaultValue) {
        FieldConfigAdapter<V, A> instanceReader = getInstanceAdapter();

        if (!reader.isSection()) {
            return defaultValue;
        }
        Map<K, V> map = new HashMap<>();

        if (reader.readSection().getKeys(false).isEmpty()) {
            return map;
        }

        WbsValueReader childReader = reader.getChildReader();

        for (String key : childReader.section().getKeys(false)) {
            //noinspection unchecked
            K castKey = (K) getFromString(key);

            V instance = instanceReader.readFromConfig(childReader, defaultValue != null ? defaultValue.get(castKey) : null);

            map.put(castKey, instance);
        }

        return map;
    }

    @Override
    @Nullable
    default Map<K, V> validateValue(@Nullable Map<K, V> value, @Nullable Map<K, V> defaultValue, String key, String directory) {
        if (value == null) {
            return defaultValue;
        }

        FieldConfigAdapter<V, A> adapter = getInstanceAdapter();

        Map<K, V> validatedMap = new HashMap<>();
        for (Map.Entry<K, V> entry : value.entrySet()) {
            K subKey = entry.getKey();
            V subValue = entry.getValue();

            V subDefault = null;
            if (defaultValue != null) {
                subDefault = defaultValue.get(subKey);
            }

            String subKeyString = toString(subKey);
            V validatedSubvalue = adapter.validateValue(
                    subValue,
                    subDefault,
                    key + "." + subKeyString,
                    directory + "/" + subKeyString
            );
            if (validatedSubvalue != null) {
                validatedMap.put(subKey, validatedSubvalue);
            }
        }

        return validatedMap;
    }

    @Override
    default boolean writeToConfig(ConfigurationSection section, String key, @Nullable Map<K, V> value, boolean override) {
        if (value == null) {
            section.set(key, null);
            return true;
        }

        ConfigurationSection childSection = section.getConfigurationSection(key);
        if (childSection == null) {
            childSection = section.createSection(key);
        }

        FieldConfigAdapter<V, A> adapter = getInstanceAdapter();

        boolean isUpdated = false;
        for (Map.Entry<K, V> entry : value.entrySet()) {
            WbsUtils.getInstance().debug("map_config_serialization", "entry: %s".formatted(
                    entry
            ));
            K subKey = entry.getKey();
            V subValue = entry.getValue();
            isUpdated |= adapter.writeToConfig(childSection, toString(subKey), subValue);
        }

        return isUpdated;
    }

    FieldConfigAdapter<V, A> getInstanceAdapter();
    ConfigMap getConfigMap();

    default Class<? extends Annotation> getConfigClass() {
        Class<?> valueClass = getConfigMap().valueClass();

        return Objects.requireNonNull(
                SerializationTypeManager.getConfigType(valueClass),
                "SerializationTypeManager has no mapping for Map field with %s value class."
                        .formatted(valueClass.getSimpleName())
        );
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @ConfigDefinition
    @interface ConfigMap {
        @SuppressWarnings("rawtypes")
        Class<? extends KeySerializer> keySerializer();
        Class<?> keyClass();
        Class<?> valueClass();
        String defaultNamespace() default NamespacedKey.MINECRAFT_NAMESPACE;
    }

    private Object getFromString(String key) {
        ConfigMap configMap = getConfigMap();

        return getKeySerializer(configMap).fromString(key);
    }

    private String toString(Object object) {
        ConfigMap configMap = getConfigMap();

        return getKeySerializer(configMap).genericToString(object);
    }

    private static KeySerializer<?> getKeySerializer(ConfigMap configMap) {
        KeySerializer<?> keySerializer;
        try {
            //noinspection rawtypes
            Constructor<? extends KeySerializer> constructor = configMap.keySerializer().getDeclaredConstructor(ConfigMap.class);
            constructor.trySetAccessible();
            keySerializer = constructor.newInstance(configMap);
        } catch (InstantiationException | InvocationTargetException | NoSuchMethodException |
                 IllegalAccessException e) {
            throw new InvalidConfigurationException(
                    "Failed to find ConfigMap constructor for class %s"
                            .formatted(configMap.keySerializer().getCanonicalName()),
                    "Internal"
            );
        }
        return keySerializer;
    }

    abstract class KeySerializer<T> {
        protected Class<T> clazz;

        public KeySerializer(ConfigMap config) {
            Type[] bounds = this.getClass().getTypeParameters()[0].getBounds();
            Class<?> keyClass = config.keyClass();
            for (Type bound : bounds) {
                if (bound instanceof Class<?> typeBound) {
                    if (!typeBound.isAssignableFrom(keyClass)) {
                        throw new InvalidConfigurationException(
                                "Key class %s is not within type bounds of provided KeySerializer<%s> (%s)"
                                        .formatted(keyClass.getCanonicalName(), typeBound.getCanonicalName(), getClass().getCanonicalName())
                                , "Internal"
                        );
                    }
                }
            }

            //noinspection unchecked
            this.clazz = (Class<T>) keyClass;
        }

        public abstract T fromString(String key);

        public String genericToString(Object o) {
            if (!clazz.isAssignableFrom(o.getClass())) {
                throw new InvalidConfigurationException(
                        "Object %s of type %s is not assignable to %s"
                                .formatted(o, o.getClass().getCanonicalName(), clazz.getCanonicalName()),
                        "Internal"
                );
            }

            //noinspection unchecked
            return toString((T) o);
        }

        public String toString(T t) {
            return Objects.toString(t);
        }
    }

    class EnumSerializer<T extends Enum<T>> extends KeySerializer<T> {
        public EnumSerializer(ConfigMap config) {
            super(config);
        }

        @Override
        public T fromString(String key) {
            T enumKey = WbsEnums.getEnumFromString(clazz, key);

            if (enumKey == null) {
                throw new InvalidConfigurationException(MSG_ERROR_ENUM_INVALID, null);
            }

            return enumKey;
        }

        public String toString(T t) {
            return t.name();
        }
    }

    abstract class KeyedSerializer<T extends Keyed> extends KeySerializer<T> {
        public KeyedSerializer(ConfigMap config) {
            super(config);
        }

        public String toString(T t) {
            return t.key().asString();
        }
    }

    class NamedspacedKeySerializer extends KeySerializer<NamespacedKey> {
        private final String defaultNamespace;

        public NamedspacedKeySerializer(ConfigMap config) {
            super(config);
            this.defaultNamespace = config.defaultNamespace();
        }

        @Override
        public NamespacedKey fromString(String key) {
            NamespacedKey namespacedKey = WbsKeyed.parseKey(key, defaultNamespace);

            if (namespacedKey == null) {
                throw new InvalidConfigurationException(MSG_ERROR_NAMESPACED_KEY_INVALID.formatted(key), null);
            }

            return namespacedKey;
        }
    }
}
