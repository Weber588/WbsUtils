package wbs.utils.util.configuration.serialization;

import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

public interface DialogAdapter<T>  {
    DialogInput buildDialogInput(String dialogKey, Component inputDisplay, T initial);
    default DialogInput buildDialogInputGeneric(String dialogKey, Component inputDisplay, Object initial) {
        //noinspection unchecked
        return buildDialogInput(dialogKey, inputDisplay, (T) initial);
    }

    @Nullable
    T readFromDialog(DialogResponseView view, String dialogKey);
}
