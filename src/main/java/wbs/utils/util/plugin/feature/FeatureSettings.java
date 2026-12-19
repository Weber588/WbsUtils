package wbs.utils.util.plugin.feature;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.configuration.ConfigurationSection;
import org.jspecify.annotations.Nullable;
import wbs.utils.util.configuration.WbsValueReader;
import wbs.utils.util.configuration.serialization.ConfigSerialize;
import wbs.utils.util.configuration.serialization.ConfigTagged;
import wbs.utils.util.plugin.WbsAbstractSettings;

import java.util.List;

import static wbs.utils.util.configuration.serialization.types.BooleanFieldConfigAdapter.ConfigBoolean;

public abstract class FeatureSettings implements ConfigTagged {
    public static final boolean DEFAULT_ENABLED = false;

    protected final WbsAbstractSettings settings;
    private final String key;
    @ConfigSerialize(key = "enabled")
    @ConfigBoolean(defaultValue = DEFAULT_ENABLED)
    private boolean isEnabled = DEFAULT_ENABLED;

    public FeatureSettings(WbsAbstractSettings settings, String key) {
        this.settings = settings;
        this.key = key;
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    @Override
    public void reload(WbsValueReader reader) {
        ConfigTagged.super.reload(reader);

        if (isEnabled()) {
            enable();
        } else {
            disable();
        }
    }

    public void enable() {
        this.isEnabled = true;
    }

    public void disable() {
        this.isEnabled = false;
    }

    public void reloadFromParent(ConfigurationSection parentSection, WbsAbstractSettings settings) {
        reloadFromParent(parentSection, settings, key);
    }

    public boolean addSectionIfAbsent(ConfigurationSection parentSection, WbsAbstractSettings settings) {
        return addSectionIfAbsent(parentSection, settings, key);
    }

    public ConfigurationSection getRequiredSection(ConfigurationSection parentSection, WbsAbstractSettings settings) {
        return getRequiredSection(parentSection, settings, key);
    }

    public String key() {
        return key;
    }

    public Component display() {
        return Component.text(key()).color(
                isEnabled() ?
                        NamedTextColor.GREEN :
                        NamedTextColor.RED
        );
    }

    @Nullable
    public TextComponent description() {
        return null;
    }

    @Override
    public ConfigurationSection createSection(ConfigurationSection parentSection, String key) {
        ConfigurationSection section = ConfigTagged.super.createSection(parentSection, key);

        TextComponent description = description();
        if (description != null) {
            parentSection.setComments(key, List.of(
                    PlainTextComponentSerializer.plainText().serialize(description).split("\n"))
            );
        }

        return section;
    }
}
