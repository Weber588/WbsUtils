package wbs.utils.util.configuration.serialization.types;

import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;
import wbs.utils.WbsUtils;
import wbs.utils.exceptions.InvalidConfigurationException;
import wbs.utils.util.configuration.WbsValueReader;
import wbs.utils.util.configuration.serialization.ConfigDefinition;
import wbs.utils.util.configuration.serialization.ConfigField;
import wbs.utils.util.configuration.serialization.DialogAdapter;
import wbs.utils.util.configuration.serialization.FieldConfigAdapter;
import wbs.utils.util.plugin.WbsAbstractSettings;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;

public interface BooleanFieldConfigAdapter extends FieldConfigAdapter<Boolean, BooleanFieldConfigAdapter.ConfigBoolean>, DialogAdapter<Boolean> {
    static BooleanFieldConfigAdapter anon(Field field, WbsAbstractSettings settings, Class<?> clazz) {
        return new BooleanFieldConfigAdapter() {
            @Override
            public void logError(String message, String directory) {
                settings.logError(message, directory);
            }

            @Override
            public ConfigBoolean getConfig() {
                return field.getAnnotation(ConfigBoolean.class);
            }
        };
    }

    @Contract("_, !null -> !null")
    @UnknownNullability
    @Override
    default Boolean readFromConfig(WbsValueReader reader, @Nullable Boolean defaultValue) {
        Boolean value;
        try {
            value = reader.readBoolean(defaultValue);

            WbsUtils.getInstance().debug(ConfigField.DEBUG_CHANNEL, "read: " + this + " as " + value);
        } catch (InvalidConfigurationException e) {
            logError(e.getMessage(), e.getDirectory());
            return defaultValue;
        }

        return value;
    }

    @Override
    default DialogInput buildDialogInput(String dialogKey, Component inputDisplay, Boolean initial) {
        return DialogInput.bool(dialogKey, inputDisplay)
                .initial(initial)
                .build();
    }

    @Nullable
    @Override
    default Boolean readFromDialog(DialogResponseView view, String dialogKey) {
        return view.getBoolean(dialogKey);
    }

    @Override
    default Class<Boolean> getTClass() {
        return Boolean.class;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @ConfigDefinition
    @interface ConfigBoolean {
        boolean defaultValue();
    }
}
