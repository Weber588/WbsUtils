package wbs.utils.util.configuration.serialization.types;

import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;
import wbs.utils.WbsUtils;
import wbs.utils.util.configuration.WbsValueReader;
import wbs.utils.util.configuration.serialization.ConfigDefinition;
import wbs.utils.util.configuration.serialization.ConfigField;
import wbs.utils.util.configuration.serialization.DialogAdapter;
import wbs.utils.util.configuration.serialization.FieldConfigAdapter;
import wbs.utils.util.math.WbsPrimitives;
import wbs.utils.util.plugin.WbsAbstractSettings;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.math.BigInteger;
import java.util.Objects;

public interface NumberFieldConfigAdapter<T extends Number> extends FieldConfigAdapter<T, NumberFieldConfigAdapter.ConfigNumber>, DialogAdapter<T> {
    static <N extends Number> NumberFieldConfigAdapter<N> anon(Field field, WbsAbstractSettings settings, Class<?> clazz) {
        return new NumberFieldConfigAdapter<>() {
            @Override
            public void logError(String message, String directory) {
                settings.logError(message, directory);
            }

            @Override
            public Class<N> getTClass() {
                //noinspection unchecked
                return (Class<N>) clazz;
            }

            @Override
            public ConfigNumber getConfig() {
                return field.getAnnotation(ConfigNumber.class);
            }
        };
    }

    @Contract("_, !null -> !null")
    @UnknownNullability
    @Override
    default T readFromConfig(WbsValueReader reader, @Nullable T defaultValue) {
        T value = WbsPrimitives.convertNumber(reader.readNumber(defaultValue), getTClass());

        WbsUtils.getInstance().debug(ConfigField.DEBUG_CHANNEL, "read: " + this + " as " + value);

        return value;
    }

    @Override
    default @Nullable T validateValue(@Nullable T value, @Nullable T defaultValue, String key, String directory) {
        if (value == null) {
            return defaultValue;
        }

        NumberConfigField.ConfigNumber annotation = getConfig();

        // TODO: Allow configuring behavior to choose what happens when failing
        //  clamp, use max, use default, or throw error
        float min = annotation.min();
        float max = annotation.max();
        float clampedFloat = Math.clamp(value.floatValue(), min, max);

        Class<T> clazz = getTClass();

        T validatedValue = WbsPrimitives.convertNumber(clampedFloat, clazz);

        if (Number.class.isAssignableFrom(WbsPrimitives.box(clazz))) {
            value = WbsPrimitives.convertNumber(value, clazz);
        }

        if (!Objects.equals(value, validatedValue)) {
            logError(
                    // TODO: Improve error message when only one bound is set
                    "%s must be between %f and %f. Defaulting to %s.".formatted(key, min, max, defaultValue),
                    directory
            );
        }
        return null;
    }

    @Override
    default DialogInput buildDialogInput(String dialogKey, Component inputDisplay, T initial) {
        NumberConfigField.ConfigNumber annotation = getConfig();
        float step = annotation.step();

        if ((initial instanceof Integer || initial instanceof Long || initial instanceof BigInteger) && step < 0) {
            step = 1;
        }

        return DialogInput.numberRange(dialogKey, inputDisplay, annotation.min(), annotation.max())
                .step(step < 0 ? null : step)
                .initial(initial.floatValue())
                .build();
    }

    @Override
    @Nullable
    default T readFromDialog(DialogResponseView view, String dialogKey) {
        return WbsPrimitives.convertNumber(view.getFloat(dialogKey), getTClass());
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @ConfigDefinition
    @interface ConfigNumber {
        float defaultValue();
        /// For validation and number ranges
        float min() default Float.MIN_VALUE;
        /// For validation and number ranges
        float max() default Float.MAX_VALUE;
        /// For number ranges
        float step() default -1f;
    }
}
