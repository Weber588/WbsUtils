package wbs.utils.util.plugin.feature;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.configuration.ConfigurationSection;
import org.jspecify.annotations.Nullable;
import wbs.utils.util.configuration.WbsValueReader;
import wbs.utils.util.plugin.WbsAbstractSettings;

import java.util.List;

public abstract class FeatureSettings implements ConfigTagged {
    protected final WbsAbstractSettings settings;
    private final String key;
    @ConfigSerialize(key = "enabled")
    private boolean isEnabled = false;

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
    public String description() {
        return null;
    }

    @Override
    public ConfigurationSection createSection(ConfigurationSection parentSection, String key) {
        ConfigurationSection section = ConfigTagged.super.createSection(parentSection, key);

        String description = description();
        if (description != null) {
            parentSection.setComments(key, List.of(description));
        }

        return section;
    }
}
