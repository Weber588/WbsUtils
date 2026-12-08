package wbs.utils.util.plugin.feature;

import org.apache.commons.lang3.NotImplementedException;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.Nullable;
import wbs.utils.WbsUtils;
import wbs.utils.exceptions.InvalidConfigurationException;
import wbs.utils.util.configuration.WbsValueReader;
import wbs.utils.util.math.WbsPrimitives;
import wbs.utils.util.plugin.WbsAbstractSettings;
import wbs.utils.util.string.WbsStrings;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

public record ConfigField(Field field, ConfigSerialize annotation, WbsAbstractSettings settings) {
    public static final String DEBUG_CHANNEL = "config_serializable";
    @Nullable
    public static ConfigField from(Field field, WbsAbstractSettings settings) {
        ConfigSerialize configAnnotation = field.getAnnotation(ConfigSerialize.class);

        if (configAnnotation != null) {
            return new ConfigField(field, configAnnotation, settings);
        }

        return null;
    }

    public String getKey() {
        String configKey = annotation.key();

        if (configKey.isBlank()) {
            configKey = field.getName()
                    .replaceAll("([a-z])([A-Z])", "$1-$2")
                    .toLowerCase();
        }

        return configKey;
    }

    public boolean isRequired() {
        return field.getType().isPrimitive() || annotation.isRequired();
    }

    @Nullable
    public Object readFrom(WbsValueReader reader, Object defaultValue) {
        field.trySetAccessible();

        Object value;
        try {
            value = reader.updateKey(getKey())
                    .isRequired(isRequired())
                    .read(defaultValue);
            WbsUtils.getInstance().debug(DEBUG_CHANNEL, "read: " + this + " as " + value);
        } catch (InvalidConfigurationException e) {
            settings.logError(e.getMessage(), e.getDirectory());
            return null;
        }
        return value;
    }

    private @Nullable Object getWithDefault(WbsValueReader reader, Object defaultValue) throws IllegalAccessException {
        Object value = readFrom(reader, defaultValue);

        if (value != null) {
            String directory = reader.directory() + "/" + reader.key();

            validateValue(value, defaultValue, directory);
        }

        return value;
    }

    public void updateField(WbsValueReader reader, Object writeInto) {
        try {
            field.trySetAccessible();

            Object defaultValue = readFrom(writeInto);
            Object value = getWithDefault(reader, defaultValue);

            updateField(writeInto, value, defaultValue, reader.directory() + "/" + reader.key());
        } catch (IllegalAccessException e) {
            settings.logError(e.getMessage(), "Internal");
        }
    }

    public void updateField(Object writeInto, @Nullable Object value, String directory) {
        try {
            field.trySetAccessible();

            updateField(writeInto, value, readFrom(writeInto), directory);
            readFrom(writeInto);
        } catch (IllegalAccessException e) {
            settings.logError(e.getMessage(), directory);
        }
    }
    public void updateField(Object writeInto, @Nullable Object value, @Nullable Object defaultValue, String directory) {
        try {
            field.trySetAccessible();

            field.set(writeInto, validateValue(value, defaultValue, directory));
            WbsUtils.getInstance().debug(DEBUG_CHANNEL, "set: " + field + " to " + value);
        } catch (IllegalAccessException e) {
            settings.logError(e.getMessage(), directory);
        }
    }

    @Nullable
    @Contract("!null, !null, _ -> !null")
    private Object validateValue(@Nullable Object value, @Nullable Object defaultValue, String directory) {
        if (value instanceof List<?> list) {
            List<@Nullable Object> validatedList = new LinkedList<>();

            for (int i = 0; i < list.size(); i++) {
                Object entry = list.get(i);

                List<?> defaultList = (List<?>) defaultValue;
                Object defaultEntry = defaultList == null ? null : defaultList.get(i);

                validatedList.add(validateValue(entry, defaultEntry, directory));
            }

            return validatedList;
        }

        if (value == null) {
            return null;
        }

        switch (value) {
            case Number num -> {
                // TODO: Allow configuring behavior to choose what happens when failing
                //  clamp, use max, use default, or throw error
                value = Math.clamp(num.floatValue(), annotation().min(), annotation().max());
                if (Number.class.isAssignableFrom(WbsPrimitives.box(field.getType()))) {
                    //noinspection unchecked
                    value = WbsPrimitives.convertNumber((float) value, (Class<? extends Number>) field.getType());
                }
                if (!Objects.equals(value, num)) {
                    settings.logError(
                            // TODO: Improve error message when only one bound is set
                            "%s must be between %f and %f. Defaulting to %s.".formatted(getKey(), annotation().min(), annotation().max(), defaultValue),
                            directory
                    );
                }
            }
            case Enum<?> _, String _ -> {
                String toCompare = switch (value) {
                    case Enum<?> val -> val.name();
                    case String str -> str;
                    default -> throw new NotImplementedException();
                };

                // TODO: Allow configuring behavior to choose what happens when failing
                //  use default, or throw error
                String[] allowedValues = annotation().allowedValues();
                if (allowedValues.length > 0) {
                    if (Arrays.stream(allowedValues).noneMatch(toCompare::equalsIgnoreCase)) {
                        value = defaultValue;
                        settings.logError(
                                // TODO: Improve error message when only one bound is set
                                "%s must be one of the following: %s. Defaulting to %s".formatted(getKey(), String.join(", ", allowedValues), defaultValue),
                                directory
                        );
                    }
                }
            }
            default -> {}
        }

        return value;
    }

    public Object readFrom(Object writeInto) throws IllegalAccessException {
        field.trySetAccessible();
        return field.get(writeInto);
    }

    @Nullable
    public List<String> getDescription() {
        String[] description = annotation().description();

        if (description.length == 0) {
            return null;
        }

        final int WRAP_LENGTH = 100;

        List<String> split = new LinkedList<>();

        for (String line : description) {
            split.addAll(WbsStrings.wrapText(line, WRAP_LENGTH, String::length));
        }

        return split;
    }

    public boolean writeToConfig(ConfigurationSection section, Object writeInto) {
        boolean wroteField = writeFieldValue(section, writeInto);
        boolean wroteComments = writeComments(section);

        return wroteField || wroteComments;
    }

    public boolean writeFieldValue(ConfigurationSection section, Object writeInto) {
        String configKey = getKey();

        if (section.get(configKey, null) != null) {
            return false;
        }

        try {
            field.trySetAccessible();

            Object currentValue = readFrom(writeInto);
            section.set(configKey, currentValue);
            WbsUtils.getInstance().debug(DEBUG_CHANNEL, "wrote: " + this + " to " + currentValue);
        } catch (IllegalAccessException e) {
            settings.logError(e.getMessage(), "Internal");
            return false;
        }

        return true;
    }

    public boolean writeComments(ConfigurationSection section) {
        String configKey = getKey();

        List<String> description = getDescription();
        if (section.getComments(configKey).isEmpty() && description != null && section.get(configKey, null) != null) {
            section.setComments(configKey, description);
            return true;
        }

        return false;
    }
}
