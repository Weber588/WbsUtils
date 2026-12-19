package wbs.utils.util.plugin.feature.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.command.CommandSender;
import wbs.utils.exceptions.InvalidConfigurationException;
import wbs.utils.util.commands.brigadier.WbsCommand;
import wbs.utils.util.plugin.WbsAbstractSettings;
import wbs.utils.util.plugin.WbsMessageBuilder;
import wbs.utils.util.plugin.WbsPlugin;
import wbs.utils.util.configuration.serialization.ConfigField;
import wbs.utils.util.plugin.feature.FeatureSettings;

import java.lang.reflect.Field;
import java.util.List;

@SuppressWarnings({"unused"})
public abstract class WbsFeaturesCommand extends WbsCommand {

    public static final boolean COLLAPSE = false;
    private FeaturesDialogCommand dialogSubcommand;

    public static WbsFeaturesCommand getStatic(WbsPlugin plugin, WbsAbstractSettings settings) {
        return (WbsFeaturesCommand) new AnonymousFeaturesCommand(plugin, settings).inferPermission();
    }

    public WbsFeaturesCommand(WbsPlugin plugin) {
        super(plugin, "features", "Interact with configured features. [WIP]");

        dialogSubcommand = new FeaturesDialogCommand(plugin, "dialog");
        addSubcommands(dialogSubcommand);
        addSimpleSubcommand("chat", this::sendFeaturesMessage);
    }

    @Override
    protected void addThens(LiteralArgumentBuilder<CommandSourceStack> builder) {
        super.addThens(builder);

        builder.executes(dialogSubcommand::executeNoArgs);
    }

    protected void sendFeaturesMessage(CommandContext<CommandSourceStack> context) {
        CommandSender sender = context.getSource().getSender();

        WbsAbstractSettings settings = getSettings();
        List<FeatureSettings> features = settings.getFeatures();

        plugin.sendMessage("Features:", sender);

        for (FeatureSettings feature : features) {
            TextComponent featureName = Component.text(feature.key())
                    .color(feature.isEnabled() ? NamedTextColor.GREEN : NamedTextColor.RED);

            WbsMessageBuilder message = plugin.buildMessageNoPrefix(featureName);

            if (!feature.isEnabled()) {
                continue;
            }

            if (!COLLAPSE) {
                message.append(": ");
            }

            WbsMessageBuilder fieldsMessage = plugin.buildMessageNoPrefix("");
            List<ConfigField<?, ?>> fields = feature.getConfigFields(settings);
            for (ConfigField<?, ?> field : fields) {
                Field reflectField = field.field();
                if (reflectField.getName().equals("isEnabled") && reflectField.getDeclaringClass().equals(FeatureSettings.class)) {
                    continue;
                }

                Object fieldValue;

                try {
                    fieldValue = field.readFromField(feature);
                } catch (InvalidConfigurationException e) {
                    fieldValue = "<IO Error>";
                    settings.logError(e.getMessage(), e.getDirectory());
                }

                fieldsMessage.append("\n    " + field.getKey() + ": ");

                TextComponent display = switch (fieldValue) {
                    case Boolean bool ->
                        Component.text(bool)
                                .color(bool ? NamedTextColor.GREEN : NamedTextColor.RED);
                    case String string ->
                            Component.text(string)
                                    .color(TextColor.color(0x6AAB73));
                    case Number num ->
                        Component.text(String.valueOf(num))
                                .color(TextColor.color(0x2AACB8));
                    case Enum<?> val ->
                        Component.text(val.name())
                                .color(TextColor.color(0xC77DBB));
                    default -> Component.text(String.valueOf(fieldValue))
                            .style(plugin.getHighlightStyle());
                };

                fieldsMessage.append(display);
            }

            if (COLLAPSE) {
                message.append(fieldsMessage);
            } else {
                message.addHoverText(fieldsMessage.toComponent());
            }

            message.send(sender);
        }
    }

    protected abstract WbsAbstractSettings getSettings();

    private static class AnonymousFeaturesCommand extends WbsFeaturesCommand {
        private final WbsAbstractSettings settings;

        public AnonymousFeaturesCommand(WbsPlugin plugin, WbsAbstractSettings settings) {
            super(plugin);
            this.settings = settings;
        }

        @Override
        protected WbsAbstractSettings getSettings() {
            return settings;
        }
    }
}
