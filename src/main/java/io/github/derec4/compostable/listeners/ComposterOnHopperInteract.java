package io.github.derec4.compostable.listeners;

import io.github.derec4.compostable.Compostable;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.Hopper;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.Levelled;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import static io.github.derec4.compostable.Compostable.customCompostables;

public class ComposterOnHopperInteract implements Listener {
    private Compostable plugin;
    private Set<Location> activeHoppers = new HashSet<>();
    private final long transferInterval;
    private BukkitTask task;

    public ComposterOnHopperInteract(Compostable plugin) {
        this.plugin = plugin;
        this.transferInterval = Math.max(1L, readTransferInterval());
    }

    /**
     * Reads the hopper transfer interval from the server configuration.
     */
    private long readTransferInterval() {
        try {
            return plugin.getServer().spigot().getConfig().getLong("world-settings.default.ticks-per.hopper-transfer", 8L);
        } catch (NoSuchMethodError e) {
            // Paper 26.4 removed Spigot#getConfig() and moved this setting from spigot.yml to paper-world-defaults.yml
            File paperConfig = new File("config", "paper-world-defaults.yml");
            return YamlConfiguration.loadConfiguration(paperConfig).getLong("tick-rates.hopper-transfer", 8L);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onHopperReceiveMove(InventoryMoveItemEvent event) {
        if (event.getDestination().getType() != InventoryType.HOPPER) {
            return;
        }
        if (!customCompostables.containsKey(event.getItem().getType())) {
            return;
        }
        trackHopper(event.getDestination());
    }

    @EventHandler(ignoreCancelled = true)
    public void onHopperReceiveClick(InventoryClickEvent event) {
        if (event.getInventory().getType() != InventoryType.HOPPER) {
            return;
        }
        trackHopper(event.getInventory());
    }

    @EventHandler(ignoreCancelled = true)
    public void onHopperPickup(InventoryPickupItemEvent event) {
        if (event.getInventory().getType() != InventoryType.HOPPER) {
            return;
        }
        if (!customCompostables.containsKey(event.getItem().getItemStack().getType())) {
            return;
        }
        trackHopper(event.getInventory());
    }

    private void trackHopper(Inventory inventory) {
        Location loc = inventory.getLocation();
        if (loc == null) {
            return;
        }

        Block hopperBlock = loc.getBlock();
        if (!(hopperBlock.getBlockData() instanceof Directional directional)) {
            return;
        }
        if (hopperBlock.getRelative(directional.getFacing()).getType() != Material.COMPOSTER) {
            return;
        }

        activeHoppers.add(hopperBlock.getLocation());
        if (task == null || task.isCancelled()) {
            task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::processHoppers, 1L, transferInterval);
        }
    }

    private void processHoppers() {
        Iterator<Location> it = activeHoppers.iterator();
        while (it.hasNext()) {
            Location loc = it.next();
            if (loc.getWorld() == null || !loc.getWorld().isChunkLoaded(loc.getBlockX() >> 4, loc.getBlockZ() >> 4)) {
                it.remove();
                continue;
            }

            Block block = loc.getBlock();
            if (block.getType() != Material.HOPPER
                    || !(block.getState() instanceof Hopper hopper)
                    || !(block.getBlockData() instanceof Directional directional)) {
                it.remove();
                continue;
            }

            Block composterBlock = block.getRelative(directional.getFacing());
            BlockData composterData = composterBlock.getBlockData();
            if (composterBlock.getType() != Material.COMPOSTER || !(composterData instanceof Levelled composter)) {
                it.remove();
                continue;
            }

            if (block.isBlockIndirectlyPowered() || composter.getLevel() >= composter.getMaximumLevel() - 1) {
                continue;
            }

            ItemStack target = findCustomCompostable(hopper.getInventory());
            if (target == null) {
                it.remove();
                continue;
            }

            Material type = target.getType();
            target.setAmount(target.getAmount() - 1);

            double chance = customCompostables.get(type);
            if (composter.getLevel() == 0 || Math.random() <= chance) {
                composter.setLevel(composter.getLevel() + 1);
                composterBlock.setBlockData(composter);
                composterBlock.getWorld().playSound(composterBlock.getLocation(), Sound.BLOCK_COMPOSTER_FILL_SUCCESS, 1.0f, 1.0f);

                if (composter.getLevel() == 7) {
                    composter.setLevel(8);
                    composterBlock.setBlockData(composter);
                    composterBlock.getWorld().playSound(composterBlock.getLocation(), Sound.BLOCK_COMPOSTER_READY, 1.0f, 1.0f);
                }
            } else {
                composterBlock.getWorld().playSound(composterBlock.getLocation(), Sound.BLOCK_COMPOSTER_FILL, 1.0f, 1.0f);
            }
        }

        if (activeHoppers.isEmpty() && task != null) {
            task.cancel();
            task = null;
        }
    }

    private ItemStack findCustomCompostable(Inventory inventory) {
        for (ItemStack item : inventory.getContents()) {
            if (item != null && customCompostables.containsKey(item.getType())) {
                return item;
            }
        }
        return null;
    }
}
