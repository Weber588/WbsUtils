package wbs.utils.util.configuration.serialization;

import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import wbs.utils.exceptions.InvalidConfigurationException;
import wbs.utils.util.configuration.WbsValueReader;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.Objects;

@NullMarked
public interface FieldConfigAdapter<T, A extends Annotation> {

    //region Config

    @UnknownNullability
    @Contract("_, !null -> !null")
    T readFromConfig(WbsValueReader reader, @Nullable T defaultValue);

    default boolean writeToConfig(ConfigurationSection section, String key, @Nullable T value) {
        return writeToConfig(section, key, value, true);
    }
    default boolean writeToConfig(ConfigurationSection section, String key, @Nullable T value, boolean override) {
        Object existingValue = section.get(key, null);
        if (existingValue != null && !override) {
            return false;
        }

        if (Objects.equals(value, existingValue)) {
            return false;
        }

        section.set(key, value);
        return true;
    }

    //endregion

    //region Field

    @UnknownNullability
    default T readFromField(Object readFrom, Field field) {
        try {
            field.trySetAccessible();

            //noinspection unchecked
            return (T) field.get(readFrom);
        } catch (IllegalAccessException e) {
            throw new InvalidConfigurationException(e.getMessage(), "Internal");
        }
    }
    default boolean writeToField(Object writeTo, Field field, @Nullable T value) {
        T current = readFromField(writeTo, field);

        if (Objects.equals(value, current)) {
            return false;
        }

        try {
            field.trySetAccessible();

            field.set(writeTo, value);

            return true;
        } catch (IllegalAccessException e) {
            throw new InvalidConfigurationException(e.getMessage(), "Internal");
        }
    }

    //endregion

    @Nullable
    @Contract("!null, !null, _, _ -> !null")
    default T validateValue(@Nullable T value, @Nullable T defaultValue, String key, String directory) {
        return value != null ? value : defaultValue;
    }

    void logError(String message, @Nullable String directory);
    Class<T> getTClass();
    A getConfig();
}
