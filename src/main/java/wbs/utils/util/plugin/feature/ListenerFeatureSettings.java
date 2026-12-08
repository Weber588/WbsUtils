package wbs.utils.util.plugin.feature;

import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.ApiStatus;
import wbs.utils.util.plugin.WbsPlugin;
import wbs.utils.util.plugin.WbsSettings;

import java.util.LinkedList;
import java.util.List;

@SuppressWarnings("unused")
public abstract class ListenerFeatureSettings extends FeatureSettings {
    private List<Listener> handlers = new LinkedList<>();

    public ListenerFeatureSettings(WbsSettings settings, String key) {
        super(settings, key);
    }

    private void unregisterListeners() {
        handlers.forEach(HandlerList::unregisterAll);
    }

    @Override
    public void enable() {
        super.enable();

        reloadListeners(settings.getPlugin());
    }

    @Override
    public void disable() {
        super.disable();

        unregisterListeners();
    }

    private void reloadListeners(WbsPlugin plugin) {
        unregisterListeners();

        this.handlers = registerListeners(plugin);
    }

    protected List<Listener> registerListeners(WbsPlugin plugin) {
        List<Listener> listeners = getListeners();

        listeners.forEach(listener -> {
            Bukkit.getPluginManager().registerEvents(listener, plugin);
        });

        return listeners;
    }

    @ApiStatus.OverrideOnly
    protected List<Listener> getListeners() {
        return List.of();
    }
}
