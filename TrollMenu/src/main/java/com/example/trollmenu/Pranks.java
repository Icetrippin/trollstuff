package com.example.trollmenu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Bat;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * All pranks are harmless: no damage, no item loss, no bans, nothing permanent.
 * Add your own by appending to ALL (keep it to 45 or fewer for one menu page).
 */
public final class Pranks {
    private static JavaPlugin plugin() { return JavaPlugin.getProvidingPlugin(Pranks.class); }

    private static void later(Runnable r, long ticks) {
        Bukkit.getScheduler().runTaskLater(plugin(), r, ticks);
    }

    private static void msg(Player p, String text, NamedTextColor color) {
        p.sendMessage(Component.text(text, color));
    }

    private static void effect(Player p, PotionEffectType type, int seconds, int amp) {
        p.addPotionEffect(new PotionEffect(type, seconds * 20, amp));
    }

    /** Runs a task every `period` ticks for `totalTicks`, stopping early if the player leaves. */
    private static void repeat(Player p, long period, long totalTicks, Runnable r) {
        new BukkitRunnable() {
            long elapsed = 0;
            @Override public void run() {
                if (!p.isOnline() || elapsed >= totalTicks) { cancel(); return; }
                r.run();
                elapsed += period;
            }
        }.runTaskTimer(plugin(), 0L, period);
    }

    public static final List<Prank> ALL = List.of(
        // ---------- Original 15 ----------
        new Prank("Fake Explosion", Material.TNT, "Boom sound + particles, zero damage", p -> {
            Location l = p.getLocation();
            p.spawnParticle(Particle.EXPLOSION_EMITTER, l, 1);
            p.playSound(l, Sound.ENTITY_GENERIC_EXPLODE, 1f, 1f);
        }),

        new Prank("Creeper Hiss", Material.CREEPER_HEAD, "That sound. Right behind them.", p ->
            p.playSound(p.getLocation(), Sound.ENTITY_CREEPER_PRIMED, 1f, 1f)),

        new Prank("Chicken Swarm", Material.EGG, "12 chickens appear, gone in 15s", p -> {
            World w = p.getWorld();
            List<Entity> chickens = new ArrayList<>();
            for (int i = 0; i < 12; i++) {
                Chicken c = w.spawn(p.getLocation(), Chicken.class);
                c.setInvulnerable(true);
                chickens.add(c);
            }
            later(() -> chickens.forEach(Entity::remove), 300L);
        }),

        new Prank("Spin Camera", Material.COMPASS, "Spins their view for 2 seconds", p ->
            repeat(p, 1L, 40L, () ->
                p.setRotation(p.getLocation().getYaw() + 18f, p.getLocation().getPitch()))),

        new Prank("Fake Ban Notice", Material.BARRIER, "Scary message only. No actual ban.", p -> {
            msg(p, "You have been banned from this server.", NamedTextColor.RED);
            msg(p, "Reason: Too much fun", NamedTextColor.RED);
            p.showTitle(Title.title(
                Component.text("BANNED", NamedTextColor.DARK_RED),
                Component.text("just kidding :)", NamedTextColor.GRAY),
                Title.Times.times(Duration.ofMillis(300), Duration.ofSeconds(3), Duration.ofMillis(500))));
        }),

        new Prank("Fake OP Message", Material.COMMAND_BLOCK, "Looks like they got opped (they didn't)", p ->
            msg(p, "[Server: Made " + p.getName() + " a server operator]", NamedTextColor.GRAY)),

        new Prank("Herobrine Joined", Material.SOUL_LANTERN, "Fake join message + creepy sound", p -> {
            msg(p, "Herobrine joined the game", NamedTextColor.YELLOW);
            p.playSound(p.getLocation(), Sound.AMBIENT_CAVE, 1f, 0.6f);
        }),

        new Prank("Lightning Strike", Material.LIGHTNING_ROD, "Visual + thunder, no damage or fire", p ->
            p.getWorld().strikeLightningEffect(p.getLocation())),

        new Prank("Firework Show", Material.FIREWORK_ROCKET, "Instant burst right on them", p -> {
            Firework fw = p.getWorld().spawn(p.getLocation(), Firework.class);
            FireworkMeta meta = fw.getFireworkMeta();
            meta.addEffect(FireworkEffect.builder()
                .with(FireworkEffect.Type.BALL_LARGE)
                .withColor(Color.RED, Color.LIME, Color.AQUA)
                .withFlicker().build());
            fw.setFireworkMeta(meta);
            fw.detonate();
        }),

        new Prank("Shuffle Hotbar", Material.HOPPER, "Scrambles hotbar order (nothing lost)", p -> {
            List<ItemStack> bar = new ArrayList<>();
            for (int i = 0; i < 9; i++) bar.add(p.getInventory().getItem(i));
            Collections.shuffle(bar);
            for (int i = 0; i < 9; i++) p.getInventory().setItem(i, bar.get(i));
        }),

        new Prank("Freeze 5s", Material.BLUE_ICE, "Can't move or jump for 5 seconds", p -> {
            p.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 10, false, false));
            p.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 100, 200, false, false));
        }),

        new Prank("Blind 5s", Material.INK_SAC, "Blindness for 5 seconds", p ->
            effect(p, PotionEffectType.BLINDNESS, 5, 0)),

        new Prank("Moon Launch", Material.FEATHER, "Float up, then gently float back down", p -> {
            effect(p, PotionEffectType.LEVITATION, 3, 10);
            later(() -> effect(p, PotionEffectType.SLOW_FALLING, 20, 0), 60L);
        }),

        new Prank("Wobbly Vision", Material.POISONOUS_POTATO, "Nausea for 10 seconds", p ->
            effect(p, PotionEffectType.NAUSEA, 10, 0)),

        new Prank("Spooky Sounds", Material.SKELETON_SKULL, "Scary sound sequence from nowhere", p -> {
            Sound[] sounds = { Sound.ENTITY_ENDERMAN_STARE, Sound.ENTITY_GHAST_SCREAM,
                               Sound.ENTITY_ZOMBIE_AMBIENT, Sound.ENTITY_WARDEN_HEARTBEAT };
            for (int i = 0; i < sounds.length; i++) {
                final Sound s = sounds[i];
                later(() -> p.playSound(p.getLocation(), s, 1f, 1f), i * 30L);
            }
        }),

        // ---------- Anti-hacker pack (25 new) ----------
        new Prank("Fake AntiCheat Flag", Material.REDSTONE_TORCH, "Fake 'failed Fly check' alerts", p -> {
            msg(p, "[AntiCheat] " + p.getName() + " failed Fly (VL: 47)", NamedTextColor.RED);
            later(() -> msg(p, "[AntiCheat] " + p.getName() + " failed Reach (VL: 12)", NamedTextColor.RED), 20L);
            later(() -> msg(p, "[AntiCheat] " + p.getName() + " failed KillAura (VL: 31)", NamedTextColor.RED), 40L);
            p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1f, 0.5f);
        }),

        new Prank("Screenshare Demand", Material.SPYGLASS, "'Staff needs a screenshare NOW'", p -> {
            p.showTitle(Title.title(
                Component.text("SCREENSHARE", NamedTextColor.RED),
                Component.text("Join voice chat in 60 seconds", NamedTextColor.GRAY),
                Title.Times.times(Duration.ofMillis(300), Duration.ofSeconds(4), Duration.ofMillis(500))));
            msg(p, "[Staff] Do NOT log out. Do NOT delete anything.", NamedTextColor.DARK_RED);
            p.playSound(p.getLocation(), Sound.BLOCK_ANVIL_LAND, 1f, 0.8f);
        }),

        new Prank("Fake Trace", Material.ENDER_EYE, "'Tracing connection...' (nothing real)", p -> {
            String[] lines = { "Tracing connection...", "Scanning client mods...", "Reading mod list...",
                               "Flagged: unknown modifications", "Report filed." };
            for (int i = 0; i < lines.length; i++) {
                final String line = lines[i];
                later(() -> msg(p, "[Security] " + line, NamedTextColor.DARK_GREEN), i * 30L);
            }
        }),

        new Prank("Fake Ban Wave", Material.IRON_BARS, "'Ban wave started' message", p -> {
            msg(p, "[Server] Ban wave in progress...", NamedTextColor.DARK_RED);
            later(() -> msg(p, "[Server] 3 players removed. More to follow.", NamedTextColor.RED), 40L);
            p.playSound(p.getLocation(), Sound.ENTITY_WITHER_AMBIENT, 1f, 0.7f);
        }),

        new Prank("Reported Notice", Material.WRITABLE_BOOK, "'You've been reported 12 times'", p -> {
            msg(p, "[Report] You have been reported 12 times for suspicious movement.", NamedTextColor.GOLD);
            msg(p, "[Report] Staff are reviewing your gameplay.", NamedTextColor.GOLD);
        }),

        new Prank("Fake Inventory Wipe", Material.CHEST, "'Inventory cleared'... then a reveal", p -> {
            msg(p, "[AntiCheat] Illegal items detected. Inventory cleared.", NamedTextColor.RED);
            p.playSound(p.getLocation(), Sound.ENTITY_ITEM_BREAK, 1f, 1f);
            later(() -> {
                msg(p, "Just kidding. Everything is still there. Play legit.", NamedTextColor.GREEN);
                p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
            }, 160L);
        }),

        new Prank("Setback Spam", Material.COBWEB, "Rubber-bands them back for 5s", p -> {
            Location spot = p.getLocation().clone();
            repeat(p, 4L, 100L, () -> p.teleport(spot));
        }),

        new Prank("Fake Gamemode Change", Material.GRASS_BLOCK, "Message says they're in Adventure", p ->
            msg(p, "Your game mode has been updated to Adventure Mode", NamedTextColor.GRAY)),

        new Prank("Mining Fatigue", Material.IRON_PICKAXE, "Super slow digging for 15s", p ->
            effect(p, PotionEffectType.MINING_FATIGUE, 15, 3)),

        new Prank("Weakness Debuff", Material.WOODEN_SWORD, "Weak hits for 30 seconds", p ->
            effect(p, PotionEffectType.WEAKNESS, 30, 1)),

        new Prank("Hunger Pangs", Material.ROTTEN_FLESH, "Hunger effect for 15 seconds", p ->
            effect(p, PotionEffectType.HUNGER, 15, 1)),

        new Prank("Glowing Highlight", Material.GLOWSTONE_DUST, "Glows through walls for 30s", p ->
            effect(p, PotionEffectType.GLOWING, 30, 0)),

        new Prank("Lights Out", Material.BLACK_CONCRETE, "Darkness for 10 seconds", p ->
            effect(p, PotionEffectType.DARKNESS, 10, 0)),

        new Prank("Stare at the Floor", Material.DIRT, "Forces their view straight down 3s", p ->
            repeat(p, 1L, 60L, () -> p.setRotation(p.getLocation().getYaw(), 90f))),

        new Prank("Fake Restart", Material.CLOCK, "'Server restarting in 10...' countdown", p -> {
            final int[] n = { 10 };
            new BukkitRunnable() {
                @Override public void run() {
                    if (!p.isOnline()) { cancel(); return; }
                    if (n[0] > 0) {
                        p.sendActionBar(Component.text("Server restarting in " + n[0] + "...", NamedTextColor.RED));
                        n[0]--;
                    } else {
                        p.sendActionBar(Component.text("Just kidding. Play legit.", NamedTextColor.GREEN));
                        cancel();
                    }
                }
            }.runTaskTimer(plugin(), 0L, 20L);
        }),

        new Prank("Fake Kick Message", Material.OAK_DOOR, "Looks like a kick (they stay online)", p -> {
            msg(p, "Disconnected: Flying is not enabled on this server", NamedTextColor.RED);
            p.playSound(p.getLocation(), Sound.BLOCK_WOODEN_DOOR_CLOSE, 1f, 1f);
        }),

        new Prank("Anvil Drop", Material.ANVIL, "Heavy anvil crash sound + title", p -> {
            p.playSound(p.getLocation(), Sound.BLOCK_ANVIL_LAND, 1f, 0.7f);
            p.showTitle(Title.title(
                Component.text("BANHAMMER", NamedTextColor.DARK_RED),
                Component.text("incoming", NamedTextColor.GRAY),
                Title.Times.times(Duration.ofMillis(100), Duration.ofSeconds(2), Duration.ofMillis(400))));
        }),

        new Prank("Raid Horn", Material.GOAT_HORN, "Ominous horn from nowhere", p ->
            p.playSound(p.getLocation(), Sound.EVENT_RAID_HORN, 1f, 1f)),

        new Prank("Warden Nearby", Material.SCULK_SHRIEKER, "Heartbeat, roar and darkness", p -> {
            effect(p, PotionEffectType.DARKNESS, 8, 0);
            p.playSound(p.getLocation(), Sound.ENTITY_WARDEN_HEARTBEAT, 1f, 1f);
            later(() -> p.playSound(p.getLocation(), Sound.ENTITY_WARDEN_ROAR, 1f, 1f), 60L);
        }),

        new Prank("Fake Wither", Material.WITHER_SKELETON_SKULL, "Wither spawn sound, only they hear it", p ->
            p.playSound(p.getLocation(), Sound.ENTITY_WITHER_SPAWN, 1f, 1f)),

        new Prank("Cheater Tag", Material.NAME_TAG, "'[CHEATER]' name for 60s, then restored", p -> {
            Component origName = p.displayName();
            Component origList = p.playerListName();
            Component tagged = Component.text("[CHEATER] ", NamedTextColor.RED)
                .append(Component.text(p.getName(), NamedTextColor.WHITE));
            p.displayName(tagged);
            p.playerListName(tagged);
            later(() -> {
                if (!p.isOnline()) return;
                p.displayName(origName);
                p.playerListName(origList);
            }, 1200L);
        }),

        new Prank("Hotbar Roulette", Material.CRAFTING_TABLE, "Random held slot for 5 seconds", p ->
            repeat(p, 5L, 100L, () ->
                p.getInventory().setHeldItemSlot(ThreadLocalRandom.current().nextInt(9)))),

        new Prank("Three Strikes", Material.YELLOW_DYE, "Warning 1/3, 2/3, 3/3...", p -> {
            msg(p, "[Warning 1/3] Suspicious activity detected.", NamedTextColor.YELLOW);
            later(() -> msg(p, "[Warning 2/3] Stop whatever you're doing.", NamedTextColor.GOLD), 40L);
            later(() -> msg(p, "[Warning 3/3] Final warning.", NamedTextColor.RED), 80L);
            later(() -> msg(p, "Fine. Last chance. Play legit.", NamedTextColor.GREEN), 120L);
        }),

        new Prank("Caught Red-Handed", Material.GOLDEN_APPLE, "Fake advancement: Caught Red-Handed", p ->
            msg(p, p.getName() + " has made the advancement [Caught Red-Handed]", NamedTextColor.GREEN)),

        new Prank("Bat Swarm", Material.BAT_SPAWN_EGG, "15 bats flutter around for 10s", p -> {
            List<Entity> bats = new ArrayList<>();
            for (int i = 0; i < 15; i++) {
                Bat b = p.getWorld().spawn(p.getLocation().add(0, 2, 0), Bat.class);
                b.setInvulnerable(true);
                bats.add(b);
            }
            later(() -> bats.forEach(Entity::remove), 200L);
        }),

        // ---------- Pack 3: extra things to do to them (14 new) ----------
        new Prank("Villager Choir", Material.EMERALD, "A chorus of disapproving 'hmms'", p -> {
            for (int i = 0; i < 6; i++) {
                final float pitch = 0.7f + i * 0.1f;
                later(() -> p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, pitch), i * 8L);
            }
        }),

        new Prank("Moo Chorus", Material.MILK_BUCKET, "Cows mooing from nowhere", p -> {
            for (int i = 0; i < 5; i++) {
                final float pitch = 0.6f + ThreadLocalRandom.current().nextFloat();
                later(() -> p.playSound(p.getLocation(), Sound.ENTITY_COW_AMBIENT, 1f, pitch), i * 10L);
            }
        }),

        new Prank("Arrow Hit Sounds", Material.ARROW, "Sounds like they're getting shot (no damage)", p -> {
            for (int i = 0; i < 5; i++) {
                later(() -> p.playSound(p.getLocation(), Sound.ENTITY_ARROW_HIT_PLAYER, 1f, 1f), i * 6L);
            }
        }),

        new Prank("Footsteps Behind", Material.LEATHER_BOOTS, "Zombie footsteps creeping up behind", p -> {
            Vector back = p.getLocation().getDirection().setY(0).normalize();
            for (int i = 0; i < 8; i++) {
                final double dist = 5.0 - i * 0.5;
                later(() -> {
                    Location spot = p.getLocation().clone().subtract(back.clone().multiply(dist));
                    p.playSound(spot, Sound.ENTITY_ZOMBIE_STEP, 1f, 0.9f);
                }, i * 10L);
            }
        }),

        new Prank("Earthquake", Material.COARSE_DIRT, "Shakes their camera for 3 seconds", p ->
            repeat(p, 1L, 60L, () -> {
                float yaw = p.getLocation().getYaw() + ThreadLocalRandom.current().nextFloat() * 12f - 6f;
                float pitch = p.getLocation().getPitch() + ThreadLocalRandom.current().nextFloat() * 8f - 4f;
                p.setRotation(yaw, Math.max(-80f, Math.min(80f, pitch)));
            })),

        new Prank("Heart Shower", Material.PINK_DYE, "Hearts float around them for 5s", p ->
            repeat(p, 5L, 100L, () ->
                p.getWorld().spawnParticle(Particle.HEART, p.getLocation().add(0, 1.2, 0), 8, 0.6, 0.6, 0.6, 0))),

        new Prank("Smoke Screen", Material.GRAY_DYE, "Thick smoke cloud around them for 5s", p ->
            repeat(p, 5L, 100L, () ->
                p.getWorld().spawnParticle(Particle.LARGE_SMOKE, p.getLocation().add(0, 1, 0), 25, 0.7, 0.7, 0.7, 0.02))),

        new Prank("Fake Totem Pop", Material.TOTEM_OF_UNDYING, "Totem sparkles + sound, nothing used", p -> {
            p.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, p.getLocation().add(0, 1, 0), 60, 0.5, 0.8, 0.5, 0.3);
            p.playSound(p.getLocation(), Sound.ITEM_TOTEM_USE, 1f, 1f);
        }),

        new Prank("Slow Motion", Material.SOUL_SAND, "Slowness for 15 seconds", p ->
            effect(p, PotionEffectType.SLOWNESS, 15, 2)),

        new Prank("Sonic Mode", Material.SUGAR, "Super speed for 10 seconds", p ->
            effect(p, PotionEffectType.SPEED, 10, 4)),

        new Prank("Bunny Hop", Material.RABBIT_FOOT, "Huge jumps for 10s (safe landings)", p -> {
            effect(p, PotionEffectType.JUMP_BOOST, 10, 6);
            effect(p, PotionEffectType.SLOW_FALLING, 14, 0);
        }),

        new Prank("Jumpscare", Material.CARVED_PUMPKIN, "BOO title + scream", p -> {
            p.showTitle(Title.title(
                Component.text("BOO!", NamedTextColor.DARK_RED),
                Component.empty(),
                Title.Times.times(Duration.ofMillis(50), Duration.ofSeconds(1), Duration.ofMillis(300))));
            p.playSound(p.getLocation(), Sound.ENTITY_ENDERMAN_SCREAM, 1f, 0.8f);
        }),

        new Prank("Fake Death Message", Material.WITHER_ROSE, "Fake 'was slain by Herobrine' line", p ->
            msg(p, p.getName() + " was slain by Herobrine", NamedTextColor.WHITE)),

        new Prank("Dragon Growl", Material.DRAGON_HEAD, "Ender Dragon growl in their ears", p ->
            p.playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1f, 1f))
    );

    private Pranks() {}
}
