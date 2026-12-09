package com.crown.smp;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;
import java.util.Random;

public class CrownPlugin extends JavaPlugin implements Listener {

    private final String CROWN_NAME = ChatColor.GOLD + "" + ChatColor.BOLD + "Crown of the Ritual";
    private final Random random = new Random();

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        registerCrownRecipe();
        startPassiveTask();
        getLogger().info("CrownOfTheRitual Plugin Enabled!");
    }

    private ItemStack createCrown() {
        ItemStack crown = new ItemStack(Material.GOLDEN_HELMET);
        ItemMeta meta = crown.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(CROWN_NAME);
            meta.setCustomModelData(1001);
            meta.setUnbreakable(true);
            meta.setLore(Arrays.asList(
                    ChatColor.GRAY + "A mystical crown forged with illegal power.",
                    ChatColor.YELLOW + "Passive: " + ChatColor.WHITE + "30 Hearts, Strength III, Speed II, Regen I",
                    ChatColor.YELLOW + "Ability: " + ChatColor.WHITE + "Sneak 5s to grant Illegal Enchantments"
            ));
            crown.setItemMeta(meta);
        }
        return crown;
    }

    private boolean isCrown(ItemStack item) {
        if (item == null || item.getType() != Material.GOLDEN_HELMET || !item.hasItemMeta()) return false;
        return CROWN_NAME.equals(item.getItemMeta().getDisplayName());
    }

    private void registerCrownRecipe() {
        NamespacedKey key = new NamespacedKey(this, "crown_of_the_ritual");
        ShapedRecipe recipe = new ShapedRecipe(key, createCrown());
        recipe.shape("EHE", "TCT", "GGG");
        recipe.setIngredient('E', Material.ENCHANTED_GOLDEN_APPLE);
        recipe.setIngredient('H', Material.HEAVY_CORE);
        recipe.setIngredient('T', Material.TOTEM_OF_UNDYING);
        recipe.setIngredient('C', Material.TURTLE_HELMET);
        recipe.setIngredient('G', Material.GOLD_BLOCK);
        Bukkit.addRecipe(recipe);
    }

    @EventHandler
    public void onCraft(CraftItemEvent event) {
        if (isCrown(event.getRecipe().getResult())) {
            if (event.getWhoClicked() instanceof Player player) {
                int x = player.getLocation().getBlockX();
                int y = player.getLocation().getBlockY();
                int z = player.getLocation().getBlockZ();

                Bukkit.broadcastMessage(ChatColor.RED + "" + ChatColor.BOLD + "[CROWN RITUAL] " +
                        ChatColor.YELLOW + player.getName() + ChatColor.WHITE + " has crafted the " + CROWN_NAME + "!");
                Bukkit.broadcastMessage(ChatColor.RED + "Location: " + ChatColor.WHITE + "X: " + x + ", Y: " + y + ", Z: " + z);

                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 1.0f);
                }
            }
        }
    }

    private void startPassiveTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    ItemStack helmet = player.getInventory().getHelmet();
                    if (isCrown(helmet)) {
                        if (player.getAttribute(Attribute.MAX_HEALTH) != null) {
                            player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(60.0);
                        }
                        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 60, 2, false, false));
                        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 1, false, false));
                        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 60, 0, false, false));
                    } else {
                        if (player.getAttribute(Attribute.MAX_HEALTH) != null &&
                                player.getAttribute(Attribute.MAX_HEALTH).getBaseValue() == 60.0) {
                            player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(20.0);
                        }
                    }
                }
            }
        }.runTaskTimer(this, 0L, 20L);
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        if (!event.isSneaking()) return;
        if (!isCrown(player.getInventory().getHelmet())) return;

        new BukkitRunnable() {
            int seconds = 0;

            @Override
            public void run() {
                if (!player.isOnline() || !player.isSneaking() || !isCrown(player.getInventory().getHelmet())) {
                    this.cancel();
                    return;
                }
                seconds++;
                player.sendActionBar(ChatColor.GOLD + "Charging Crown Enchantment: " + ChatColor.YELLOW + seconds + "/5s");

                if (seconds >= 5) {
                    applyIllegalEnchantments(player);
                    this.cancel();
                }
            }
        }.runTaskTimer(this, 20L, 20L);
    }

    private void applyIllegalEnchantments(Player player) {
        player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1.0f, 1.0f);
        player.sendMessage(ChatColor.GOLD + "" + ChatColor.BOLD + "[Crown] " + ChatColor.GREEN + "Illegal Enchantments applied to your gear!");

        int protLevel = random.nextInt(3) + 5;
        ItemStack chest = player.getInventory().getChestplate();
        ItemStack legs = player.getInventory().getLeggings();
        ItemStack boots = player.getInventory().getBoots();

        if (chest != null && chest.getType() != Material.AIR) chest.addUnsafeEnchantment(Enchantment.PROTECTION, protLevel);
        if (legs != null && legs.getType() != Material.AIR) legs.addUnsafeEnchantment(Enchantment.PROTECTION, protLevel);
        if (boots != null && boots.getType() != Material.AIR) boots.addUnsafeEnchantment(Enchantment.PROTECTION, protLevel);

        ItemStack mainHand = player.getInventory().getItemInMainHand();
        if (mainHand.getType().name().endsWith("_SWORD") || mainHand.getType().name().endsWith("_AXE")) {
            mainHand.addUnsafeEnchantment(Enchantment.SHARPNESS, 6);
        }
    }
}
