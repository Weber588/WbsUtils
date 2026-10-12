package wbs.utils.util.listeners;

import io.papermc.paper.event.block.BeaconActivatedEvent;
import io.papermc.paper.event.block.BeaconDeactivatedEvent;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.block.Beacon;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.jspecify.annotations.NullMarked;
import wbs.utils.WbsUtils;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@NullMarked
public final class ActiveBeaconsListener implements Listener {
    private ActiveBeaconsListener() {}

    private static boolean isListening;
    public static void startListening() {
        if (!isListening) {
            Bukkit.getPluginManager().registerEvents(new ActiveBeaconsListener(), WbsUtils.getInstance());
            isListening = true;
        }
    }

    private static final Map<Block, Beacon> LOADED_BEACONS = new HashMap<>();

    public static Map<Block, Beacon> getLoadedBeacons() {
        if (!isListening) {
            throw new IllegalStateException("Not listening! Call #startListening() in onEnable method");
        }
        return new HashMap<>(LOADED_BEACONS);
    }
    public static Map<Block, Beacon> getActiveBeacons() {
        if (!isListening) {
            throw new IllegalStateException("Not listening! Call #startListening() in onEnable method");
        }
        HashMap<Block, Beacon> active = new HashMap<>();

        LOADED_BEACONS.forEach(((block, beacon) -> {
            if (beacon.getTier() > 0) {
                active.put(block, beacon);
            }
        }));

        return active;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onBeaconActivate(BeaconActivatedEvent event) {
        LOADED_BEACONS.put(event.getBlock(), event.getBeacon());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onBeaconDeactivate(BeaconDeactivatedEvent event) {
        Beacon beacon = event.getBeacon();
        if (beacon != null) {
            LOADED_BEACONS.put(event.getBlock(), beacon);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onBeaconDestroy(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.getType() != Material.BEACON) {
            return;
        }

        LOADED_BEACONS.remove(block);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onChunkUnload(ChunkUnloadEvent event) {
        Set<Block> blocks = new HashSet<>(LOADED_BEACONS.keySet());

        blocks.forEach(block -> {
            if (block.getChunk().equals(event.getChunk())) {
                LOADED_BEACONS.remove(block);
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onChunkLoad(ChunkLoadEvent event) {
        Chunk chunk = event.getChunk();

        chunk.getTileEntities(block -> block.getType() == Material.BEACON, false)
                .forEach(state -> {
                    if (state instanceof Beacon beacon) {
                        LOADED_BEACONS.put(beacon.getBlock(), beacon);
                    }
                });
    }
}
