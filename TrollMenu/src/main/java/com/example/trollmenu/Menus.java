package com.example.trollmenu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.List;
import java.util.UUID;

public final class Menus {
    public static final int PAGE_SIZE = 45;   // slots 0-44 hold pranks
    public static final int PREV_SLOT = 47;
    public static final int BACK_SLOT = 49;
    public static final int NEXT_SLOT = 51;
    public static final int RANDOM_SLOT = 53;

    /** Holder for the player-picker screen. */
    public static final class PickerHolder implements InventoryHolder {
        private Inventory inv;
        @Override public Inventory getInventory() { return inv; }
    }

    /** Holder for the prank screen; remembers who is being pranked and which page. */
    public static final class ActionHolder implements InventoryHolder {
        public final UUID target;
        public final int page;
        private Inventory inv;
        public ActionHolder(UUID target, int page) { this.target = target; this.page = page; }
        @Override public Inventory getInventory() { return inv; }
    }

    public static void openPicker(Player admin) {
        PickerHolder holder = new PickerHolder();
        Inventory inv = Bukkit.createInventory(holder, 54, Component.text("Troll Menu: Pick a Player"));
        holder.inv = inv;

        int slot = 0;
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (slot >= 45) break;
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            meta.setOwningPlayer(p);
            meta.displayName(plain(p.getName(), NamedTextColor.GREEN));
            meta.lore(List.of(plain("Click to troll", NamedTextColor.GRAY)));
            head.setItemMeta(meta);
            inv.setItem(slot++, head);
        }
        admin.openInventory(inv);
    }

    public static void openActions(Player admin, Player target) {
        openActions(admin, target, 0);
    }

    public static void openActions(Player admin, Player target, int page) {
        List<Prank> pranks = Pranks.ALL;
        int pages = Math.max(1, (pranks.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, pages - 1));

        ActionHolder holder = new ActionHolder(target.getUniqueId(), page);
        Inventory inv = Bukkit.createInventory(holder, 54,
                Component.text("Trolling: " + target.getName() + " (" + (page + 1) + "/" + pages + ")"));
        holder.inv = inv;

        int start = page * PAGE_SIZE;
        for (int i = start; i < pranks.size() && i < start + PAGE_SIZE; i++) {
            Prank p = pranks.get(i);
            inv.setItem(i - start, item(p.icon(), p.name(), NamedTextColor.YELLOW, p.description()));
        }
        if (page > 0) {
            inv.setItem(PREV_SLOT, item(Material.SPECTRAL_ARROW, "Previous Page", NamedTextColor.AQUA, "Page " + page));
        }
        if (page < pages - 1) {
            inv.setItem(NEXT_SLOT, item(Material.SPECTRAL_ARROW, "Next Page", NamedTextColor.AQUA, "Page " + (page + 2)));
        }
        inv.setItem(BACK_SLOT, item(Material.ARROW, "Back", NamedTextColor.RED, "Pick a different player"));
        inv.setItem(RANDOM_SLOT, item(Material.ENDER_EYE, "Random Prank", NamedTextColor.LIGHT_PURPLE, "Pure chaos"));
        admin.openInventory(inv);
    }

    private static ItemStack item(Material mat, String name, NamedTextColor color, String lore) {
        ItemStack stack = new ItemStack(mat);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(plain(name, color));
        meta.lore(List.of(plain(lore, NamedTextColor.GRAY)));
        stack.setItemMeta(meta);
        return stack;
    }

    private static Component plain(String text, NamedTextColor color) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }
}
