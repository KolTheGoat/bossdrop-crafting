package com.modforge.bossdrop;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Warden;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public final class BossDropCraftingPlugin extends JavaPlugin implements Listener, CommandExecutor {
    private final Random random = new Random();
    private final Map<String, MaterialSpec> materials = new LinkedHashMap<>();
    private NamespacedKey materialKey;

    @Override
    public void onEnable() {
        materialKey = new NamespacedKey(this, "bossdrop_material");
        defineMaterials();
        registerRecipes();
        Bukkit.getPluginManager().registerEvents(this, this);

        if (getCommand("bossdrop") != null) {
            getCommand("bossdrop").setExecutor(this);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("list")) {
            sender.sendMessage(ChatColor.GOLD + "BossDrop materials:");
            for (MaterialSpec spec : materials.values()) {
                sender.sendMessage(ChatColor.YELLOW + "- " + spec.displayName + ChatColor.GRAY + " from " + spec.source);
            }
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (args[0].equalsIgnoreCase("give")) {
            for (MaterialSpec spec : materials.values()) {
                player.getInventory().addItem(createMaterial(spec));
            }
            player.sendMessage(ChatColor.GREEN + "BossDrop materials added.");
            return true;
        }

        if (args[0].equalsIgnoreCase("summon")) {
            Warden boss = (Warden) player.getWorld().spawnEntity(player.getLocation(), EntityType.WARDEN);
            boss.setCustomName(ChatColor.DARK_AQUA + "" + ChatColor.BOLD + "Sonic Relic Warden");
            boss.setCustomNameVisible(true);
            if (boss.getAttribute(Attribute.GENERIC_MAX_HEALTH) != null) {
                boss.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(180.0);
                boss.setHealth(180.0);
            }
            boss.getPersistentDataContainer().set(materialKey, PersistentDataType.STRING, "sonic_relic");
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WARDEN_ROAR, 1.0f, 0.8f);
            player.sendMessage(ChatColor.DARK_AQUA + "Sonic Relic Warden summoned.");
            return true;
        }

        player.sendMessage(ChatColor.RED + "Usage: /bossdrop <give|summon|list>");
        return true;
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        String forcedDrop = entity.getPersistentDataContainer().get(materialKey, PersistentDataType.STRING);

        if (forcedDrop != null && materials.containsKey(forcedDrop)) {
            event.getDrops().add(createMaterial(materials.get(forcedDrop)));
            return;
        }

        MaterialSpec spec = switch (entity.getType()) {
            case WARDEN -> materials.get("sonic_relic");
            case WITHER -> materials.get("withered_core");
            case ENDER_DRAGON -> materials.get("dragon_heart");
            case ELDER_GUARDIAN -> materials.get("ancient_scale");
            default -> null;
        };

        if (spec != null && random.nextDouble() <= spec.dropChance) {
            event.getDrops().add(createMaterial(spec));
        }
    }

    private void defineMaterials() {
        materials.put("sonic_relic", new MaterialSpec(
                "sonic_relic",
                ChatColor.DARK_AQUA + "" + ChatColor.BOLD + "Sonic Relic",
                Material.ECHO_SHARD,
                "Warden bosses",
                0.65));
        materials.put("withered_core", new MaterialSpec(
                "withered_core",
                ChatColor.DARK_GRAY + "" + ChatColor.BOLD + "Withered Core",
                Material.NETHER_STAR,
                "Wither bosses",
                0.85));
        materials.put("dragon_heart", new MaterialSpec(
                "dragon_heart",
                ChatColor.LIGHT_PURPLE + "" + ChatColor.BOLD + "Dragon Heart",
                Material.DRAGON_BREATH,
                "Ender Dragon",
                1.0));
        materials.put("ancient_scale", new MaterialSpec(
                "ancient_scale",
                ChatColor.BLUE + "" + ChatColor.BOLD + "Ancient Scale",
                Material.PRISMARINE_SHARD,
                "Elder Guardians",
                0.55));
    }

    private void registerRecipes() {
        ShapedRecipe bossCore = new ShapedRecipe(new NamespacedKey(this, "boss_core_recipe"), createBossCore());
        bossCore.shape("SWS", "ADA", "SWS");
        bossCore.setIngredient('S', Material.ECHO_SHARD);
        bossCore.setIngredient('W', Material.NETHER_STAR);
        bossCore.setIngredient('A', Material.PRISMARINE_SHARD);
        bossCore.setIngredient('D', Material.DRAGON_BREATH);
        Bukkit.addRecipe(bossCore);
    }

    private ItemStack createMaterial(MaterialSpec spec) {
        ItemStack item = new ItemStack(spec.material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(spec.displayName);
        meta.setLore(java.util.List.of(
                ChatColor.GRAY + "Rare boss material.",
                ChatColor.GRAY + "Source: " + spec.source,
                ChatColor.DARK_GRAY + "BossDrop material: " + spec.id));
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.getPersistentDataContainer().set(materialKey, PersistentDataType.STRING, spec.id);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createBossCore() {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "" + ChatColor.BOLD + "Boss Core");
        meta.setLore(java.util.List.of(
                ChatColor.GRAY + "A condensed core made from boss relics.",
                ChatColor.GRAY + "Use in ModForge super weapon recipes.",
                ChatColor.DARK_GRAY + "BossDrop Crafting core"));
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.getPersistentDataContainer().set(materialKey, PersistentDataType.STRING, "boss_core");
        item.setItemMeta(meta);
        return item;
    }

    private record MaterialSpec(String id, String displayName, Material material, String source, double dropChance) {
    }
}
