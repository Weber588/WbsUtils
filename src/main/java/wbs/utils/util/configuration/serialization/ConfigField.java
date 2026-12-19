package wbs.utils.util.configuration.serialization;

import org.bukkit.configuration.ConfigurationSection;
import org.jspecify.annotations.Nullable;
import wbs.utils.util.configuration.WbsValueReader;
import wbs.utils.util.plugin.WbsAbstractSettings;
import wbs.utils.util.string.WbsStrings;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.LinkedList;
import java.util.List;

public abstract class ConfigField<T, A extends Annotation> implements FieldConfigAdapter<T, A> {
    public static final String DEBUG_CHANNEL = "config_serializable";

    protected final Class<T> clazz;
    protected final Field field;
    private final ConfigSerialize config;
    protected final A annotation;
    protected final WbsAbstractSettings settings;

    public ConfigField(Field field, WbsAbstractSettings settings) {
        //noinspection unchecked
        this.clazz = (Class<T>) field.getType();
        this.field = field;
        this.settings = settings;

        this.config = field.getAnnotation(ConfigSerialize.class);
        if (config == null) {
            throw new IllegalArgumentException("Missing %s annotation.".formatted(
                    ConfigSerialize.class.getSimpleName()
            ));
        }

        Class<A> annotationType = getAnnotationType();
        this.annotation = field.getAnnotation(annotationType);
        if (annotation == null) {
            throw new IllegalArgumentException("Missing %s annotation.".formatted(
                    annotationType.getSimpleName()
            ));
        }
    }

    protected abstract Class<A> getAnnotationType();

    public Field field() {
        return field;
    }

    public ConfigSerialize config() {
        return config;
    }

    public WbsAbstractSettings settings() {
        return settings;
    }

    public String getKey() {
        String configKey = config.key();

        if (configKey.isBlank()) {
            configKey = field.getName()
                    .replaceAll("([a-z])([A-Z])", "$1-$2")
                    .toLowerCase();
        }

        return configKey;
    }

    public boolean isRequired() {
        return field.getType().isPrimitive() || config.isRequired();
    }

    public boolean fromFieldToConfig(Object readFrom, ConfigurationSection writeTo) {
        T value = readFromField(readFrom, field);

        boolean wroteField = writeToConfig(writeTo, getKey(), value);
        boolean wroteComments = writeComments(writeTo);

        return wroteField || wroteComments;
    }

    public boolean fromConfigToField(ConfigurationSection readFrom, Object writeTo, @Nullable String directory) {
        WbsValueReader reader = new WbsValueReader(readFrom, getKey(), directory);
        T value = readFromConfig(reader, getDefault(writeTo));

        return writeToField(writeTo, field, value);
    }

    public abstract T getDefault(Object forObject);

    @Nullable
    public List<String> getDescription() {
        String[] description = config().description();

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


    public boolean writeComments(ConfigurationSection section) {
        String configKey = getKey();

        List<String> description = getDescription();
        if (section.getComments(configKey).isEmpty() && description != null && section.get(configKey, null) != null) {
            section.setComments(configKey, description);
            return true;
        }

        return false;
    }

    @Override
    public Class<T> getTClass() {
        return clazz;
    }

    @Override
    public void logError(String message, String directory) {
        settings.logError(message, directory);
    }

    @Override
    public A getConfig() {
        return annotation;
    }

    public boolean writeToField(Object writeTo, @Nullable T value) {
        return FieldConfigAdapter.super.writeToField(writeTo, field, value);
    }

    public T readFromField(Object readFrom) {
        return FieldConfigAdapter.super.readFromField(readFrom, field);
    }

    @Override
    public String toString() {
        return getKey();
    }
}
