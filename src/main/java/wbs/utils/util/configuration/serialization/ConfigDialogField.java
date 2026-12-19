package wbs.utils.util.configuration.serialization;

import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import org.jspecify.annotations.Nullable;
import wbs.utils.exceptions.InvalidConfigurationException;
import wbs.utils.util.plugin.WbsAbstractSettings;
import wbs.utils.util.plugin.feature.FeatureSettings;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.List;

public abstract class ConfigDialogField<T, A extends Annotation> extends ConfigField<T, A> implements DialogAdapter<T> {
    public ConfigDialogField(Field field, WbsAbstractSettings settings) {
        super(field, settings);
    }

    public boolean fromDialogToField(DialogResponseView view, Object writeTo, @Nullable String directory) {
        T value = readFromDialog(view, getDialogKey());
        return writeToField(writeTo, value);
    }

    @Nullable
    public DialogInput fromFieldToDialog(FeatureSettings feature) {
        T fieldValue;
        try {
            fieldValue = readFromField(feature);
        } catch (InvalidConfigurationException e) {
            settings.logError(e);
            return null;
        }

        final String dialogKey = getDialogKey();
        Component inputDisplay = Component.text(getKey());

        List<String> description = getDescription();
        if (description != null && !description.isEmpty()) {
            inputDisplay = inputDisplay.hoverEvent(Component.join(JoinConfiguration.newlines(), description.stream().map(Component::text).toList()));
        }

        return buildDialogInput(dialogKey, inputDisplay, fieldValue);
    }

    private String getDialogKey() {
        return getKey().replace("-", "_");
    }
}
