package com.example.trollmenu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class MenuListener implements Listener {

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        InventoryHolder h = e.getView().getTopInventory().getHolder();
        if (h instanceof Menus.PickerHolder || h instanceof Menus.ActionHolder) e.setCancelled(true);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        InventoryHolder holder = e.getView().getTopInventory().getHolder();
        boolean ours = holder instanceof Menus.PickerHolder || holder instanceof Menus.ActionHolder;
        if (!ours) return;

        e.setCancelled(true); // never let anyone take items out of the menu
        if (!(e.getWhoClicked() instanceof Player admin)) return;
        if (e.getClickedInventory() != e.getView().getTopInventory()) return;
        if (e.getCurrentItem() == null) return;
        if (!admin.hasPermission("troll.use")) { admin.closeInventory(); return; }

        if (holder instanceof Menus.PickerHolder) {
            if (e.getCurrentItem().getItemMeta() instanceof SkullMeta meta) {
                OfflinePlayer off = meta.getOwningPlayer();
                Player target = off == null ? null : Bukkit.getPlayer(off.getUniqueId());
                if (target == null) {
                    admin.sendMessage(Component.text("That player is offline.", NamedTextColor.RED));
                    admin.closeInventory();
                    return;
                }
                Menus.openActions(admin, target);
            }
            return;
        }

        Menus.ActionHolder ah = (Menus.ActionHolder) holder;
        Player target = Bukkit.getPlayer(ah.target);
        if (target == null) {
            admin.sendMessage(Component.text("Target went offline.", NamedTextColor.RED));
            admin.closeInventory();
            return;
        }

        int slot = e.getSlot();
        List<Prank> pranks = Pranks.ALL;

        if (slot == Menus.BACK_SLOT) {
            Menus.openPicker(admin);
        } else if (slot == Menus.PREV_SLOT) {
            if (ah.page > 0) Menus.openActions(admin, target, ah.page - 1);
        } else if (slot == Menus.NEXT_SLOT) {
            Menus.openActions(admin, target, ah.page + 1);
        } else if (slot == Menus.RANDOM_SLOT) {
            run(admin, pranks.get(ThreadLocalRandom.current().nextInt(pranks.size())), target);
        } else if (slot >= 0 && slot < Menus.PAGE_SIZE) {
            int index = ah.page * Menus.PAGE_SIZE + slot;
            if (index < pranks.size()) run(admin, pranks.get(index), target);
        }
    }

    private static void run(Player admin, Prank p, Player target) {
        try {
            p.action().accept(target);
            admin.sendMessage(Component.text("Ran " + p.name() + " on " + target.getName(), NamedTextColor.GREEN));
        } catch (Throwable t) { // e.g. a sound/effect renamed in a new Minecraft version
            admin.sendMessage(Component.text(p.name() + " is broken on this version (see console).", NamedTextColor.RED));
            Bukkit.getLogger().warning("[TrollMenu] Prank '" + p.name() + "' failed: " + t);
        }
    }
}
