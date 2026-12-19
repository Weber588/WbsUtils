package wbs.utils.util.configuration.serialization.types;

import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;
import wbs.utils.exceptions.InvalidConfigurationException;
import wbs.utils.util.configuration.WbsValueReader;
import wbs.utils.util.configuration.serialization.ConfigDefinition;
import wbs.utils.util.configuration.serialization.FieldConfigAdapter;
import wbs.utils.util.plugin.WbsAbstractSettings;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;

public interface BukkitSerializableFieldConfigAdapter<T extends ConfigurationSerializable> extends FieldConfigAdapter<T, BukkitSerializableFieldConfigAdapter.ConfigBukkitSerializable> {
    static <T extends ConfigurationSerializable> BukkitSerializableFieldConfigAdapter<T> anon(Field field, WbsAbstractSettings settings, final Class<?> type) {
        return new BukkitSerializableFieldConfigAdapter<>() {
            @Override
            public void logError(String message, @Nullable String directory) {
                settings.logError(message, directory);
            }

            @Override
            public Class<T> getTClass() {
                //noinspection unchecked
                return (Class<T>) type;
            }

            @Override
            public ConfigBukkitSerializable getConfig() {
                return field.getAnnotation(ConfigBukkitSerializable.class);
            }
        };
    }

    @UnknownNullability
    @Override
    default T readFromConfig(WbsValueReader reader, @Nullable T defaultValue) {
        try {
            //noinspection unchecked
            return reader.readSerializable((Class<T>) getConfig().typeClass(), defaultValue);
        } catch (InvalidConfigurationException e) {
            logError(e.getMessage(), e.getDirectory());
            return defaultValue;
        }
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @ConfigDefinition
    @interface ConfigBukkitSerializable {
        Class<? extends ConfigurationSerializable> typeClass();
    }
}
