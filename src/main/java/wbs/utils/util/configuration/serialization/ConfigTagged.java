package wbs.utils.util.configuration.serialization;

import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.ApiStatus;
import wbs.utils.exceptions.InvalidConfigurationException;
import wbs.utils.util.configuration.WbsValueReader;
import wbs.utils.util.plugin.WbsAbstractSettings;

import java.lang.reflect.Field;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

public interface ConfigTagged {
    default List<ConfigField<?, ?>> getConfigFields(WbsAbstractSettings settings) {
        List<ConfigField<?, ?>> values = new LinkedList<>();

        List<Field> fields = getAllDeclaredFields();
        for (Field field : fields) {
            if (!field.isAnnotationPresent(ConfigSerialize.class)) {
                continue;
            }

            ConfigField<?, ?> config = SerializationTypeManager.getConfigField(field, settings);
            if (config != null) {
                values.add(config);
            }
        }

        return values;
    }

    private List<Field> getAllDeclaredFields() {
        List<Field> fields = new LinkedList<>();
        Class<?> clazz = this.getClass();

        while (clazz != Object.class) {
            // Add all fields in order they're declared per-class, but with higher classes appearing first.
            fields.addAll(0, List.of(clazz.getDeclaredFields()));
            clazz = clazz.getSuperclass();
        }

        return fields;
    }

    default void reload(WbsValueReader reader) {
        WbsAbstractSettings settings = reader.settings();

        for (ConfigField<?, ?> configField : this.getConfigFields(settings)) {
            try {
                configField.fromConfigToField(reader.section(), this, reader.directory());
            } catch (InvalidConfigurationException e) {
                String dir = e.getDirectory();
                if (dir == null) {
                    dir = "Internal";
                }
                settings.logError(e.getMessage(), dir);
            }
        }

        configure(reader);
    }

    @ApiStatus.OverrideOnly
    default void configure(WbsValueReader reader) {

    }

    default boolean writeSection(ConfigurationSection section, WbsAbstractSettings settings) {
        boolean requireSave = false;

        for (ConfigField<?, ?> configField : getConfigFields(settings)) {
            try {
                requireSave |= configField.fromFieldToConfig(this, section);
            } catch (InvalidConfigurationException e) {
                String dir = e.getDirectory();
                if (dir == null) {
                    dir = "Internal";
                }
                settings.logError(e.getMessage(), dir);
            }
        }

        requireSave |= writeSectionInternal(section);
        return requireSave;
    }

    @ApiStatus.OverrideOnly
    default boolean writeSectionInternal(ConfigurationSection section) {
        return false;
    }

    default boolean addSectionIfAbsent(ConfigurationSection parentSection, WbsAbstractSettings settings, String key) {
        ConfigurationSection section = parentSection.getConfigurationSection(key);

        // Require that the section both exists and is not the default section to consider it present
        if (section != null && parentSection.isConfigurationSection(key)) {
            return false;
        }

        section = createSection(parentSection, key);

        writeSection(section, settings);
        return true;
    }

    default ConfigurationSection createSection(ConfigurationSection parentSection, String key) {
        return parentSection.createSection(key);
    }

    default ConfigurationSection getRequiredSection(ConfigurationSection parentSection, WbsAbstractSettings settings, String key) {
        addSectionIfAbsent(parentSection, settings, key);
        return Objects.requireNonNull(parentSection.getConfigurationSection(key));
    }

    default void reloadFromParent(ConfigurationSection parentSection, WbsAbstractSettings settings, String key) {
        ConfigurationSection section = getRequiredSection(parentSection, settings, key);

        WbsValueReader reader = new WbsValueReader(section, "enabled", parentSection.getName());
        reader.settings(settings);

        reload(reader);
    }

    default Object get(ConfigField<?, ?> field) throws IllegalAccessException {
        return field.readFromField(this);
    }
}
