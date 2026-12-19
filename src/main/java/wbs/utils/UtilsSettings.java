package wbs.utils;

import org.bukkit.configuration.file.YamlConfiguration;
import wbs.utils.util.plugin.WbsPlugin;
import wbs.utils.util.plugin.WbsSettings;
import wbs.utils.util.pluginhooks.PluginHookManager;
import wbs.utils.util.pluginhooks.VaultWrapper;


public class UtilsSettings extends WbsSettings {
	UtilsSettings(WbsPlugin plugin) {
		super(plugin);
	}

	@Override
	public void reload() {
		String directory = "config.yml";
		YamlConfiguration config = this.loadDefaultConfig(directory);

		PluginHookManager.isConfigured = false;
		PluginHookManager.configure();

		VaultWrapper.isConfigured = false;
		VaultWrapper.configure();
	}
}
