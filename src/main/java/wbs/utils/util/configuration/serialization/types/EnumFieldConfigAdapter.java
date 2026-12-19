package wbs.utils.util.configuration.serialization.types;

import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;
import wbs.utils.exceptions.InvalidConfigurationException;
import wbs.utils.util.configuration.WbsValueReader;
import wbs.utils.util.configuration.serialization.ConfigDefinition;
import wbs.utils.util.configuration.serialization.DialogAdapter;
import wbs.utils.util.configuration.serialization.FieldConfigAdapter;
import wbs.utils.util.plugin.WbsAbstractSettings;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public interface EnumFieldConfigAdapter<T extends Enum<T>> extends FieldConfigAdapter<T, EnumFieldConfigAdapter.ConfigEnum>, DialogAdapter<T> {
    static <E extends Enum<E>> EnumFieldConfigAdapter<E> anon(Field field, WbsAbstractSettings settings, final Class<?> type) {
        return new EnumFieldConfigAdapter<>() {
            @Override
            public void logError(String message, @Nullable String directory) {
                settings.logError(message, directory);
            }

            @Override
            public Class<E> getTClass() {
                //noinspection unchecked
                return (Class<E>) type;
            }

            @Override
            public ConfigEnum getConfig() {
                return field.getAnnotation(ConfigEnum.class);
            }
        };
    }

    @UnknownNullability
    @Override
    default T readFromConfig(WbsValueReader reader, @Nullable T defaultValue) {
        try {
            return reader.readEnum(getTClass(), defaultValue);
        } catch (InvalidConfigurationException e) {
            logError(e.getMessage(), e.getDirectory());
            return defaultValue;
        }
    }

    @Override
    default @Nullable T validateValue(@Nullable T value, @Nullable T defaultValue, String key, String directory) {
        ConfigEnum annotation = getConfig();
        if (value == null) {
            return defaultValue;
        }

        // TODO: Allow configuring behavior to choose what happens when failing
        //  use default, or throw error
        String[] allowedValues = annotation.allowedValues();
        if (allowedValues.length > 0) {
            if (Arrays.stream(allowedValues).noneMatch(value.name()::equalsIgnoreCase)) {
                value = defaultValue;
                logError(
                        // TODO: Improve error message when only one bound is set
                        "%s must be one of the following: %s. Defaulting to %s".formatted(key, String.join(", ", allowedValues), defaultValue),
                        directory
                );
            }
        }

        return value;
    }

    @Override
    default DialogInput buildDialogInput(String dialogKey, Component inputDisplay, T initial) {
        ConfigEnum annotation = getConfig();

        String[] allowedValues = annotation.allowedValues();
        if (allowedValues.length == 0) {
            allowedValues = Arrays.stream(getTClass().getEnumConstants())
                    .map(Enum::name)
                    .toArray(String[]::new);
        }

        List<SingleOptionDialogInput.OptionEntry> entries = Arrays.stream(allowedValues)
                .map(value ->
                        SingleOptionDialogInput.OptionEntry.create(
                                value,
                                null,
                                value.equals(initial.name())
                        )
                )
                .toList();

        return DialogInput.singleOption(dialogKey, inputDisplay, entries)
                .build();
    }

    @Override
    default T readFromDialog(DialogResponseView view, String dialogKey) {
        return Enum.valueOf(getTClass(), Objects.requireNonNull(view.getText(dialogKey)));
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @ConfigDefinition
    @interface ConfigEnum {
        /// Restrict [Enum#name()] values to elements in this list
        String[] allowedValues() default {};
        String defaultValue();
    }
}
