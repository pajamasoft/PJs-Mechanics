package net.pajamasoft.pjmechanics;

import org.bukkit.Material;

import java.util.List;

public enum MechanicType {

    SALVAGE(Material.ANVIL,"Allows salvaging of tools/armor using the crafting table"),
    PIGLINS_RECOGNIZE_GOLD_TRIM(Material.RAW_GOLD, "Applies the same calming effect of gold armor to gold armor trim"),
    PICKUP_BOATS(Material.OAK_BOAT, "Allows quick pickup of boats with shift+right-click"),
    PICKUP_MINECARTS(Material.MINECART, "Allows quick pickup of minecarts with shift+right-click"),
    THROW_SLIMEBALLS(Material.SLIME_BALL, "Allows throwing of slime balls"),
    THROW_MAGMA_CREAM(Material.MAGMA_CREAM, "Allows throwing of magma cream"),
    SNOWBALL_FREEZE(Material.SNOWBALL, "Allows snowballs to give players freezing effect"),
    THROW_INK_SACS(Material.INK_SAC, "Allows throwing of ink sacs"),
    THROW_GLOW_INK_SACS(Material.GLOW_INK_SAC, "Allows throwing of glow ink sacs"),
    THROW_TORCHES(Material.TORCH, "Allows throwing of torches"),
    THROW_END_RODS(Material.END_ROD, "Allows throwing of end rods"),
    THROW_CLAY(Material.CLAY_BALL, "Allows throwing of clay balls"),
    THROW_FIRE_CHARGES(Material.FIRE_CHARGE, "Allows throwing of fire charges"),
    THROW_COBWEBS(Material.COBWEB, "Allows throwing of cobwebs"),
    HOE_SMART_REPLANT(Material.DIAMOND_HOE, "Allows using hoes to auto-replant crops by right-clicking"),
    SOFT_LANDING_BLOCKS(Material.FEATHER, "Allows leaves, wool, and hay to reduce fall damage"),
    BLINDING_MOBS(Material.ENDER_EYE, "Enables using blindness to distract mobs"),
    PUMPKIN_HEAD(Material.PUMPKIN, "Enables equipping monsters with jack 'o lanterns"),
    PORTABLE_ENDER_CHEST(Material.ENDER_CHEST, "Allows opening ender chests without placing them down"),
    ZOMBIE_FIRE(Material.FLINT_AND_STEEL,"Prevents burning zombies from setting players on fire")
    ;

    private final Material icon;
    private final String description;

    MechanicType(Material mat, String description){
        icon = mat;
        this.description = description;
    }

    public Material getIcon(){
        return icon;
    }

    public String getDescription(){
        return description;
    }
}
