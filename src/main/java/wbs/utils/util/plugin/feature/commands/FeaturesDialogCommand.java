package wbs.utils.util.plugin.feature.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.action.DialogActionCallback;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.event.ClickCallback;
import org.jspecify.annotations.Nullable;
import wbs.utils.util.commands.brigadier.WbsSubcommand;
import wbs.utils.util.plugin.WbsAbstractSettings;
import wbs.utils.util.plugin.WbsPlugin;
import wbs.utils.util.plugin.feature.ConfigField;
import wbs.utils.util.plugin.feature.FeatureSettings;

import java.math.BigInteger;
import java.util.*;
import java.util.function.Function;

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
            String description = feature.description();

            Component tooltip = null;
            if (description != null) {
                tooltip = Component.text(description);
            }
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
        Map<ConfigField, Function<DialogResponseView, Object>> viewFields = new HashMap<>();

        for (ConfigField field : feature.getConfigFields(settings)) {
            Object fieldValue;
            try {
                fieldValue = field.readFrom(feature);
            } catch (IllegalAccessException e) {
                fieldValue = "<IO Error>";
            }

            final String inputKey = field.getKey().replace("-", "_");

            Component inputDisplay = Component.text(field.getKey());

            List<String> description = field.getDescription();
            if (description != null && !description.isEmpty()) {
                inputDisplay = inputDisplay.hoverEvent(Component.join(JoinConfiguration.newlines(), description.stream().map(Component::text).toList()));
            }

            viewFields.put(field, view -> Objects.requireNonNull(view.getText(inputKey)));

            DialogInput input = switch (fieldValue) {
                case Boolean bool -> {
                    viewFields.put(field, view -> Objects.requireNonNull(view.getBoolean(inputKey)));

                    yield DialogInput.bool(inputKey, inputDisplay)
                            .initial(bool)
                            .build();
                }
                case String string -> DialogInput.text(inputKey, inputDisplay)
                        .initial(string)
                        .build();
                case Number num -> {
                    float step = field.annotation().step();

                    if ((num instanceof Integer || num instanceof Long || num instanceof BigInteger) && step < 0) {
                        step = 1;
                    }

                    viewFields.put(field, view -> Objects.requireNonNull(view.getFloat(inputKey)));
                    yield DialogInput.numberRange(inputKey, inputDisplay, field.annotation().min(), field.annotation().max())
                            .step(step < 0 ? null : step)
                            .initial(num.floatValue())
                            .build();
                }
                case Enum<?> val -> {
                    String[] allowedValues = field.annotation().allowedValues();
                    if (allowedValues.length == 0) {
                        allowedValues = Arrays.stream(val.getClass().getEnumConstants())
                                .map(Enum::name)
                                .toArray(String[]::new);
                    }

                    List<SingleOptionDialogInput.OptionEntry> entries = Arrays.stream(allowedValues)
                            .map(value -> SingleOptionDialogInput.OptionEntry.create(value, null, value.equals(val.name())))
                            .toList();

                    //noinspection unchecked
                    viewFields.put(field, view -> Enum.valueOf(val.getClass(), Objects.requireNonNull(view.getText(inputKey))));
                    yield DialogInput.singleOption(inputKey, inputDisplay, entries)
                            .build();
                }
                default -> DialogInput.text(inputKey, inputDisplay).build();
            };

            inputs.add(input);
        }

        List<DialogBody> displays = new LinkedList<>();

        String description = feature.description();
        if (description != null) {
            displays.add(DialogBody.plainMessage(Component.text(description)));
        }

        List<ActionButton> actionButtons = List.of(
                getActionButton(Component.text("Save"), null, (view, audience) -> {
                    boolean isEnabled = feature.isEnabled();
                    for (ConfigField field : feature.getConfigFields(settings)) {
                        Object value = viewFields.get(field).apply(view);
                        field.updateField(feature, value, "Command");
                        audience.sendMessage(Component.text("Set " + field.field().getName() + " to " + value));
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
