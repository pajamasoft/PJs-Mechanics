package net.pajamasoft.pjmechanics;

import net.pajamasoft.pJsTeams.PJsTeams;
import net.pajamasoft.pjcomputers.Computer;
import net.pajamasoft.pjcomputers.PJComputers;
import net.pajamasoft.pjcomputers.PJPlayer;
import net.pajamasoft.pjenchants.PJEnchants;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.*;

import static net.pajamasoft.pjLib.PJLib.*;
import static net.pajamasoft.pjLib.PJLib.newItem;

public final class PJMechanics extends JavaPlugin {

    HashMap<UUID, Player> playermap = new HashMap<>();
    public static PJComputers computer;
    public static PJEnchants pje;
    public static PJsTeams teams;

    FileConfiguration config;
    File file;

    public static Map<MechanicType, Boolean> settings = new HashMap<>();
    public static List<UUID> inMenu = new ArrayList<>();

    @Override
    public void onEnable() {
        getLogger().info("[PJMechanics] Plugin is active");

        file = new File(getDataFolder(), "config.yml");
        config = YamlConfiguration.loadConfiguration(file);
        config.options().copyDefaults(true);

        try {
            computer = (PJComputers) Bukkit.getPluginManager().getPlugin("PJComputers");
        } catch (Exception ex) {
            //
        }
        try {
            pje = (PJEnchants) Bukkit.getPluginManager().getPlugin("PJEnchants");
        } catch (Exception ex) {
            //
        }
        try {
            teams = (PJsTeams) Bukkit.getPluginManager().getPlugin("PJsTeams");
        } catch (Exception ex) {
            //
        }
        getServer().getPluginManager().registerEvents(new listener(this, computer, pje), this);
        this.getCommand("mech").setExecutor(new commands(this));

        loadSettings();
    }

    @Override
    public void onDisable() {
        saveSettings();
        try {
            config.save(file);
        } catch (Exception e) {
            getLogger().info("[PJsCombat] There was an error saving the config.");
        }
        getLogger().info("[PJMechanics] Plugin has been disabled");
    }

    public void loadSettings() {
        for (MechanicType type : MechanicType.values()) {
            settings.putIfAbsent(type, true);
            String id = type.name();
            if (config.get(id) != null) {
                settings.put(type, config.getBoolean(id));
            }
        }
    }

    public void saveSettings() {
        for (MechanicType type : MechanicType.values()) {
            String id = type.name();
            config.set(id, isEnabled(type));
        }
    }

    public void openMenu(Player p) {

        String c = "§7§l";
        ItemStack window = getWindow(DyeColor.GRAY);

        setInMenu(p,true);
        if (computer != null) {
            PJPlayer pjp = computer.findPlayer(p.getUniqueId());
            Computer comp = pjp.getComputer();
            DyeColor color = comp.getWindowcolor();
            window = computer.getWindow(color);
            c = getTextColor(color) + "§l";
            pjp.setC(c);
        }
        Inventory inv = Bukkit.createInventory(p, 54, c + "Mechanics");

        for (int i = 1; i < 54; i++)
            inv.setItem(i, window);
        inv.setItem(0, newItem(Material.GRINDSTONE, c + "Mechanics", "§7Manage PJ's Mechanics"));
        if (computer != null)
            inv.setItem(8, computer.getItem("close"));
        for(MechanicType type : MechanicType.values()){
            boolean enabled =  settings.get(type);
            List<String> lore = new ArrayList<>(fitToLines(type.getDescription()));
            lore.replaceAll(s -> "§7" + s);
            lore.add("§e§oClick to toggle");
            inv.setItem(9+type.ordinal(),newItem(type.getIcon(),(enabled ? "§a" : "§c") + format(type.name()),lore,1));
        }

        p.openInventory(inv);
    }


    public ItemStack getSalvage(Material mat){
        switch(mat){
            case DIAMOND_PICKAXE:
            case DIAMOND_AXE:
                return new ItemStack(Material.DIAMOND,3);
            case DIAMOND_SWORD:
            case DIAMOND_HOE:
                return new ItemStack(Material.DIAMOND,2);
            case DIAMOND_SHOVEL:
            case DIAMOND_SPEAR:
                return new ItemStack(Material.DIAMOND,1);
            case DIAMOND_BOOTS:
                return new ItemStack(Material.DIAMOND,4);
            case DIAMOND_LEGGINGS:
                return new ItemStack(Material.DIAMOND,7);
            case DIAMOND_CHESTPLATE:
                return new ItemStack(Material.DIAMOND,8);
            case DIAMOND_HELMET:
                return new ItemStack(Material.DIAMOND,5);
            case IRON_PICKAXE:
            case IRON_AXE:
            case BUCKET:
                return new ItemStack(Material.IRON_INGOT,3);
            case IRON_HOE:
            case SHEARS:
            case IRON_SWORD:
            case IRON_DOOR:
                return new ItemStack(Material.IRON_INGOT,2);
            case IRON_SHOVEL:
            case IRON_SPEAR:
                return new ItemStack(Material.IRON_INGOT,1);
            case CAULDRON:
            case IRON_LEGGINGS:
                return new ItemStack(Material.IRON_INGOT,7);
            case IRON_CHESTPLATE:
                return new ItemStack(Material.IRON_INGOT,8);
            case IRON_BOOTS:
            case IRON_TRAPDOOR:
                return new ItemStack(Material.IRON_INGOT,4);
            case IRON_HELMET:
            case MINECART:
                return new ItemStack(Material.IRON_INGOT,5);
            case GOLDEN_PICKAXE:
            case GOLDEN_AXE:
                return new ItemStack(Material.GOLD_INGOT,3);
            case GOLDEN_HOE:
            case GOLDEN_SWORD:
                return new ItemStack(Material.GOLD_INGOT,2);
            case CLOCK:
            case GOLDEN_BOOTS:
                return new ItemStack(Material.GOLD_INGOT,4);
            case GOLDEN_HELMET:
                return new ItemStack(Material.GOLD_INGOT,5);
            case GOLDEN_LEGGINGS:
                return new ItemStack(Material.GOLD_INGOT,7);
            case GOLDEN_CHESTPLATE:
                return new ItemStack(Material.GOLD_INGOT,8);
            case GOLDEN_SHOVEL:
            case GOLDEN_SPEAR:
                return new ItemStack(Material.GOLD_INGOT,1);
            case COPPER_AXE:
            case COPPER_PICKAXE:
                return new ItemStack(Material.COPPER_INGOT,3);
            case COPPER_SWORD:
            case COPPER_HOE:
                return new ItemStack(Material.COPPER_INGOT,2);
            case COPPER_SPEAR:
            case COPPER_SHOVEL:
                return new ItemStack(Material.COPPER_INGOT,1);
            case COPPER_HELMET:
                return new ItemStack(Material.COPPER_INGOT,5);
            case COPPER_CHESTPLATE:
                return new ItemStack(Material.COPPER_INGOT,8);
            case COPPER_LEGGINGS:
                return new ItemStack(Material.COPPER_INGOT,7);
            case COPPER_BOOTS:
                return new ItemStack(Material.COPPER_INGOT,4);
            default:
                return null;
        }
    }

    public static boolean isEnabled(MechanicType type) {
        return settings.get(type);
    }

    public static void updateSetting(MechanicType type, boolean value) {
        settings.put(type, value);
    }

    public static boolean isInMenu(Player p){
        return inMenu.contains(p.getUniqueId());
    }

    public static void setInMenu(Player p, boolean val){
        if(val && !inMenu.contains(p.getUniqueId()))
            inMenu.add(p.getUniqueId());
        else if(!val)
            inMenu.remove(p.getUniqueId());
    }

}
