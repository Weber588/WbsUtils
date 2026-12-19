package wbs.utils.util.plugin.feature.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.action.DialogActionCallback;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickCallback;
import org.jspecify.annotations.Nullable;
import wbs.utils.util.commands.brigadier.WbsSubcommand;
import wbs.utils.util.configuration.serialization.ConfigDialogField;
import wbs.utils.util.configuration.serialization.ConfigField;
import wbs.utils.util.plugin.WbsAbstractSettings;
import wbs.utils.util.plugin.WbsPlugin;
import wbs.utils.util.plugin.feature.FeatureSettings;

import java.util.LinkedList;
import java.util.List;

public class FeaturesDialogCommand extends WbsSubcommand {
    private final WbsAbstractSettings settings;

    public FeaturesDialogCommand(WbsPlugin plugin, String label, WbsAbstractSettings settings) {
        super(plugin, label);
        this.settings = settings;
    }

    public FeaturesDialogCommand(WbsPlugin plugin, String label) {
        this(plugin, label, plugin.getSettings());
    }

    @Override
    protected int executeNoArgs(CommandContext<CommandSourceStack> context) {
        Dialog dialog = getFeaturesDialog();

        context.getSource().getSender().showDialog(dialog);

        return Command.SINGLE_SUCCESS;
    }

    private Dialog getFeaturesDialog() {
        List<FeatureSettings> features = settings.getFeatures();

        List<ActionButton> buttons = new LinkedList<>();

        for (FeatureSettings feature : features) {
            TextComponent tooltip = feature.description();

            ActionButton actionButton = getActionButton(feature.display(), tooltip, (view, audience) -> {
                audience.showDialog(getDialog(feature));
            });

            buttons.add(actionButton);
        }

        return getDialog(
                plugin.buildMessage("Features").toComponent(),
                List.of(),
                buttons,
                List.of(), DialogBase.DialogAfterAction.WAIT_FOR_RESPONSE
        );
    }

    private ActionButton getActionButton(Component component, @Nullable Component tooltip, DialogActionCallback callback) {
        return getActionButton(component, tooltip, callback, 1);
    }
    private ActionButton getActionButton(Component component, @Nullable Component tooltip, DialogActionCallback callback, int maxUses) {
        DialogAction.CustomClickAction action = DialogAction.customClick(
                callback,
                ClickCallback.Options.builder()
                        .uses(maxUses)
                        .build()
        );

        return ActionButton.builder(component)
                .action(action)
                .tooltip(tooltip)
                .build();
    }

    private Dialog getDialog(FeatureSettings feature) {
        List<DialogInput> inputs = new LinkedList<>();

        for (ConfigField<?, ?> field : feature.getConfigFields(settings)) {
            if (field instanceof ConfigDialogField<?, ?> dialogAdapter) {
                DialogInput input = dialogAdapter.fromFieldToDialog(feature);

                if (input != null) {
                    inputs.add(input);
                }
            }
        }

        List<DialogBody> displays = new LinkedList<>();

        TextComponent description = feature.description();
        if (description != null) {
            displays.add(DialogBody.plainMessage(description, 512));
        }

        List<ActionButton> actionButtons = List.of(
                getActionButton(Component.text("Save"), null, (view, audience) -> {
                    boolean isEnabled = feature.isEnabled();
                    for (ConfigField<?, ?> field : feature.getConfigFields(settings)) {
                        if (field instanceof ConfigDialogField<?, ?> dialogConfigurable) {
                            dialogConfigurable.fromDialogToField(view, feature, "Command");
                        }
                    }

                    if (isEnabled && !feature.isEnabled()) {
                        feature.disable();
                    } else if (!isEnabled && feature.isEnabled()) {
                        feature.enable();
                    }

                    audience.sendMessage(Component.text("Updated (but didn't save)"));

                    Dialog dialog = getFeaturesDialog();
                    audience.showDialog(dialog);
                }),
                getActionButton(Component.text("Cancel"), null, (view, audience) -> {
                    // audience.sendMessage(Component.text("TODO: Make this give a confirmation message?"));

                    Dialog dialog = getFeaturesDialog();
                    audience.showDialog(dialog);
                })
        );

        return getDialog(feature.display(), displays, actionButtons, inputs, DialogBase.DialogAfterAction.NONE);
    }

    private Dialog getDialog(Component title, List<DialogBody> displays, List<ActionButton> buttons, List<DialogInput> inputs, DialogBase.DialogAfterAction afterAction) {
        return Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(title)
                        .body(displays)
                        .inputs(inputs)
                        .afterAction(afterAction)
                        .pause(afterAction != DialogBase.DialogAfterAction.NONE)
                        .build()
                )
                .type(DialogType.multiAction(buttons)
                        .columns(2) // TODO: Determine this based on how many features/buttons?
                        .build()
                )
        );
    }
}
