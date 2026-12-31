package net.pajamasoft.pjmechanics;
import net.pajamasoft.pjcomputers.MenuType;
import net.pajamasoft.pjenchants.Enchant;
import net.pajamasoft.pjenchants.PJEnchants;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.ShulkerBox;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.Directional;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import net.pajamasoft.pjcomputers.PJPlayer;
import net.pajamasoft.pjcomputers.PJComputers;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import static net.pajamasoft.pjenchants.PJEnchants.getEnchantLevel;
import static net.pajamasoft.pjenchants.PJEnchants.hasEnchantment;
import static net.pajamasoft.pjmechanics.PJMechanics.*;

public class listener implements Listener{

    PJMechanics mech;
    HashMap<UUID,Long> cooldown = new HashMap<>();

    listener(PJMechanics mech, PJComputers pjc, PJEnchants pje) {
        this.mech = mech;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e){
        Player p = e.getPlayer();
        mech.playermap.putIfAbsent(p.getUniqueId(),p);
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent e){
        Player p = e.getPlayer();
        mech.playermap.remove(p.getUniqueId());
    }

    @EventHandler
    public void onInvClick(InventoryClickEvent e){
        if(!(e.getWhoClicked() instanceof Player))
            return;
        Player p = (Player)e.getWhoClicked();
        int slot = e.getRawSlot();
        Inventory inv = e.getClickedInventory();
        if(inv==null)
            return;
        if(!isEnabled(MechanicType.SALVAGE))
            return;

        if(inv.getType().equals(InventoryType.WORKBENCH)){
            if(slot==0){
                boolean empty = true;
                for(int i=0;i<10;i++) {
                    if(inv.getItem(i) != null)
                        if(!inv.getItem(i).getType().equals(Material.AIR))
                            empty = false;
                }
                if(!empty)
                    return;

                ItemStack item = e.getCursor();
                int salvaged_amt = 0;
                if(!item.isEmpty()){
                    Material mat = item.getType();
                    try{
                        if(mech.getSalvage(mat)!=null){
                            e.setCancelled(true);
                            ItemStack salvage = mech.getSalvage(mat);
                            if(item.getItemMeta() instanceof Damageable){
                                if(mat.getMaxDurability()>1) {
                                    Damageable meta = (Damageable) item.getItemMeta();
                                    double max_dur = mat.getMaxDurability();
                                    double frac = (max_dur - meta.getDamage()) / max_dur;
                                    salvaged_amt = (int) (frac * salvage.getAmount());
                                    salvage.setAmount(salvaged_amt);
                                }
                                else salvage.setAmount(mech.getSalvage(mat).getAmount());
                            }
                            else salvage.setAmount(mech.getSalvage(mat).getAmount());
                            e.getCursor().setAmount(item.getAmount()-1);
                            inv.setItem(1,salvage);
                            p.getWorld().playSound(p.getLocation(),Sound.BLOCK_ANVIL_USE,0.1F,0.1F);
                        }
                    }catch(Exception ex){
                        //ex.printStackTrace();
                    }
                }
            }
        }
    }

    @EventHandler
    public void onCloseInv(InventoryCloseEvent e) {
        Player p = (Player) e.getPlayer();

        if(inMenu.contains(p.getUniqueId())) {
            Bukkit.getScheduler().scheduleSyncDelayedTask(mech, () -> {
                if (!p.getOpenInventory().getTitle().contains("§lMechanics")) {
                    setInMenu(p, false);
                }
            }, 5L);
        }
    }

    @EventHandler
    public void onClickInMenu(InventoryClickEvent e){
        Player p = (Player) e.getWhoClicked();
        if(!isInMenu(p))
            return;

        int slot = e.getRawSlot();

        if(slot < 54)
            e.setCancelled(true);

        if(slot == 8 && computer != null){
            computer.openMenu(p, MenuType.ADMIN);
        }

        if(slot > 8 && slot < 9 + MechanicType.values().length){
            MechanicType type = MechanicType.values()[slot - 9];
            updateSetting(type,!isEnabled(type));
            p.playSound(p.getLocation(),Sound.UI_BUTTON_CLICK,1,1);
            mech.openMenu(p);
        }


    }

    @EventHandler
    public void onHit(EntityCombustByEntityEvent e){
        if(isEnabled(MechanicType.ZOMBIE_FIRE) && e.getCombuster() instanceof Zombie && e.getEntity() instanceof Player){
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onTarget(EntityTargetLivingEntityEvent e) {
        Entity ent = e.getEntity();
        if (ent instanceof Monster) {
            Monster mon = (Monster) ent;
            if (mon.getEquipment().getHelmet().getType().equals(Material.CARVED_PUMPKIN))
                e.setCancelled(true);
            try {
                if (isEnabled(MechanicType.BLINDING_MOBS) && mon.hasPotionEffect(PotionEffectType.BLINDNESS))
                    e.setCancelled(true);
            } catch (Exception ex) {
                //
            }
        }

        if (isEnabled(MechanicType.PIGLINS_RECOGNIZE_GOLD_TRIM)){
            if (ent instanceof Piglin || ent instanceof PiglinBrute) {
                if (e.getReason() == EntityTargetEvent.TargetReason.CLOSEST_PLAYER) {
                    if (e.getTarget() instanceof Player p) {
                        UUID id = p.getUniqueId();
                        List<ItemStack> armor = Arrays.asList(p.getInventory().getArmorContents());
                        boolean hasGoldTrim = false;
                        for (ItemStack i : armor)
                            if (i != null)
                                if (i.getItemMeta() != null)
                                    if (i.getItemMeta() instanceof ArmorMeta) {
                                        ArmorMeta meta = (ArmorMeta) i.getItemMeta();
                                        if (meta.hasTrim())
                                            if (meta.getTrim().getMaterial().equals(TrimMaterial.GOLD)) {
                                                hasGoldTrim = true;
                                                break;
                                            }
                                    }
                        if (hasGoldTrim) {
                            e.setCancelled(true);
                        }
                    }
                }
            }
        }
    }

    @EventHandler
    public void onRightClickEntity(PlayerInteractAtEntityEvent e){
        Player p = e.getPlayer();
        Entity ent = e.getRightClicked();

        if(ent instanceof Boat || ent instanceof Minecart) {
            if(p.isSneaking()){
                Material mat = null;
                if(isEnabled(MechanicType.PICKUP_BOATS) && ent instanceof Boat) {
                    Boat b = (Boat)ent;
                    mat = b.getBoatMaterial();
                    if(b.getPassengers().size()>0)
                        return;
                }
                else if(isEnabled(MechanicType.PICKUP_MINECARTS)){
                    Minecart m = (Minecart)ent;
                    mat = m.getMinecartMaterial();
                    if(!m.getPassengers().isEmpty())
                        e.setCancelled(true);
                }
                if(mat != null) {
                    ItemStack item = new ItemStack(mat, 1);
                    ent.remove();
                    p.getInventory().addItem(item);
                    p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1, 1);
                }
            }
        }

        if(!(ent instanceof Animals || ent instanceof Ghast || ent instanceof Wither || ent instanceof EnderDragon || ent instanceof Phantom ||
                ent instanceof Slime || ent instanceof Spider || ent instanceof Creeper || ent instanceof Player) && ent instanceof LivingEntity){
            LivingEntity armorable = (LivingEntity)ent;
            ItemStack item = p.getInventory().getItemInMainHand();
            if(isEnabled(MechanicType.PUMPKIN_HEAD) && item.getType().equals(Material.CARVED_PUMPKIN)){
                if(armorable.getEquipment() == null)
                    return;
                if(armorable.getEquipment().getHelmet() == null){
                    item.setAmount(item.getAmount() - 1);
                    armorable.getEquipment().setHelmet(new ItemStack(Material.CARVED_PUMPKIN,1));
                    if(ent instanceof Monster){
                        Monster mon = (Monster)ent;
                        mon.setTarget(null);
                    }
                }
                else if(armorable.getEquipment().getHelmet().getType().equals(Material.AIR)){
                    item.setAmount(item.getAmount() - 1);
                    armorable.getEquipment().setHelmet(new ItemStack(Material.CARVED_PUMPKIN,1));
                    if(ent instanceof Monster){
                        Monster mon = (Monster)ent;
                        mon.setTarget(null);
                    }
                }
            }
        }

    }

    @EventHandler
    public void onPotion(EntityPotionEffectEvent e){
        if(!(e.getEntity() instanceof Monster mon) || e.getNewEffect() == null)
            return;
        if(isEnabled(MechanicType.BLINDING_MOBS) && e.getNewEffect().getType().equals(PotionEffectType.BLINDNESS))
            mon.setTarget(null);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e){
        if(e.getCause() != EntityDamageEvent.DamageCause.FALL || !(e.getEntity() instanceof LivingEntity) || !isEnabled(MechanicType.SOFT_LANDING_BLOCKS))
            return;
        LivingEntity ent = (LivingEntity)e.getEntity();
        double damage = e.getDamage();
        String mat = ""+ent.getLocation().subtract(0,1,0).getBlock().getType();
        mat = mat.toUpperCase();
        if(mat.contains("LEAVES") || mat.contains("WOOL") || mat.contains("SNOW_BLOCK"))
            damage = damage/3;
        if(mat.contains("LEAVES") || mat.contains("HAY") || mat.contains("SNOW_BLOCK"))
            if(damage > 3)
                ent.teleport(ent.getLocation().subtract(0,0.1,0));
        e.setDamage(damage);

    }

    @EventHandler
    public void onRightClickHand(PlayerInteractEvent e){
        Player p = e.getPlayer();
        UUID id = p.getUniqueId();
        Action a = e.getAction();
        ItemStack hand = p.getInventory().getItemInMainHand();
        ItemStack offhand = p.getInventory().getItemInOffHand();
        if(e.getItem()==null)
            return;
        if(!a.isRightClick())
            return;

        cooldown.putIfAbsent(id,0L);

        Material mat = hand.getType();
        Vector dir = p.getLocation().getDirection();

        if (!a.isRightClick())
            return;

        if(System.currentTimeMillis()-cooldown.get(id) >= 100){
            cooldown.put(id,System.currentTimeMillis());
            if (
                    mat == Material.COBWEB ||
                            mat == Material.TORCH ||
                            mat == Material.REDSTONE_TORCH ||
                            mat == Material.SOUL_TORCH ||
                            mat == Material.END_ROD ||
                            mat == Material.GLOW_INK_SAC
            )
                if (e.getAction().equals(Action.RIGHT_CLICK_BLOCK))
                    return;
            if (
                    (isEnabled(MechanicType.THROW_TORCHES) && mat == Material.TORCH) ||
                            (isEnabled(MechanicType.THROW_SLIMEBALLS) && mat == Material.SLIME_BALL) ||
                            (isEnabled(MechanicType.THROW_MAGMA_CREAM) && mat == Material.MAGMA_CREAM) ||
                            (isEnabled(MechanicType.THROW_COBWEBS) && mat == Material.COBWEB) ||
                            (isEnabled(MechanicType.THROW_CLAY) && mat == Material.CLAY_BALL) ||
                            (isEnabled(MechanicType.THROW_INK_SACS) && mat == Material.INK_SAC) ||
                            (isEnabled(MechanicType.THROW_GLOW_INK_SACS) && mat == Material.GLOW_INK_SAC) ||
                            (isEnabled(MechanicType.THROW_TORCHES) && mat == Material.REDSTONE_TORCH) ||
                            (isEnabled(MechanicType.THROW_TORCHES) && mat == Material.SOUL_TORCH) ||
                            (isEnabled(MechanicType.THROW_TORCHES) && mat == Material.COPPER_TORCH) ||
                            (isEnabled(MechanicType.THROW_END_RODS) && mat == Material.END_ROD)
            ) {
                e.setCancelled(true);
                hand.setAmount(hand.getAmount() - 1);
                Snowball thrown = p.getWorld().spawn(p.getEyeLocation().add(p.getLocation().getDirection().multiply(0.2)), Snowball.class);
                thrown.setShooter(p);
                thrown.setItem(new ItemStack(mat, 1));
                thrown.setVelocity(dir.multiply(1.3));
            }
            if (isEnabled(MechanicType.THROW_FIRE_CHARGES) && mat == Material.FIRE_CHARGE && a.equals(Action.RIGHT_CLICK_AIR)) {
                e.setCancelled(true);
                SmallFireball fireball = p.getWorld().spawn(p.getEyeLocation().add(p.getLocation().getDirection()), SmallFireball.class);
                fireball.setShooter(p);
                fireball.setVelocity(dir.multiply(1.2));
                hand.setAmount(hand.getAmount() - 1);
            }
            if(isEnabled(MechanicType.PORTABLE_ENDER_CHEST) && mat == Material.ENDER_CHEST && a.equals(Action.RIGHT_CLICK_AIR)){
                e.setCancelled(true);
                p.openInventory(p.getEnderChest());
                p.playSound(p.getLocation(),Sound.BLOCK_ENDER_CHEST_OPEN,1,1);
            }
        }
    }

    @EventHandler
    public void onRightClickBlock(PlayerInteractEvent e){
        Player p = e.getPlayer();
        if(e.getAction() != Action.RIGHT_CLICK_BLOCK)
            return;
        if(!isEnabled(MechanicType.HOE_SMART_REPLANT))
            return;

        if(!p.getInventory().getItemInMainHand().getType().toString().contains("HOE"))
            return;

        ItemStack hoe = p.getInventory().getItemInMainHand();
        Block b = e.getClickedBlock();
        if(b == null)
            return;

        if(computer != null)
            if(!computer.canModifyChunk(p,b.getChunk()))
                return;
        if(!(b.getBlockData() instanceof Ageable))
            return;
        Ageable crop = (Ageable)b.getBlockData();
        List<ItemStack> drops = b.getDrops(hoe).stream().toList();
        if(crop.getAge() == crop.getMaximumAge()) {
            for (ItemStack item : drops) {
                if (item.getType().toString().contains("SEED") || item.getType() == Material.CARROT || item.getType() == Material.POTATO)
                    item.setAmount(item.getAmount() - 1);
                if (pje != null) {
                    if (item.getType() == Material.POTATO) {
                        if (hasEnchantment(hoe, Enchant.FORGING)) {
                            item.setType(Material.BAKED_POTATO);
                        }
                        if (hasEnchantment(hoe, Enchant.TALENT)) {
                            int exp = (int) (Math.random() * (getEnchantLevel(hoe, Enchant.TALENT) + 1));
                            ExperienceOrb orb = b.getWorld().spawn(b.getLocation().add(0.5, 0, 0.5), ExperienceOrb.class);
                            orb.setExperience(exp);
                        }
                    }
                    else if(item.getType() == Material.WHEAT) {
                        if (hasEnchantment(hoe, Enchant.FORGING)) {
                            item.setType(Material.BREAD);
                        }
                    }
                }
                b.getWorld().dropItemNaturally(b.getLocation().add(0.5,0,0.5),item);
                if(computer != null){
                    PJPlayer pjp = computer.findPlayer(p.getUniqueId());
                    if(pjp != null)
                        pjp.addCropsHarvested(item.getAmount());
                }
            }
            crop.setAge(0);
            b.setBlockData(crop);
            b.getWorld().playSound(b.getLocation(),Sound.BLOCK_CROP_BREAK,1,1);
            b.getWorld().playSound(b.getLocation(),Sound.ITEM_CROP_PLANT,1,1);
            if(p.getGameMode() != GameMode.CREATIVE) {
                double chance = (100.0 / (hoe.getEnchantmentLevel(Enchantment.UNBREAKING) + 1));
                if (Math.random() * 100 <= chance) {
                    Damageable dmg = (Damageable) hoe.getItemMeta();
                    dmg.setDamage(dmg.getDamage() + 1);
                    if(dmg.getDamage() >= dmg.getMaxDamage()){
                        hoe.setAmount(0);
                        p.getWorld().playSound(p.getLocation(),Sound.ENTITY_ITEM_BREAK,1,1);
                    }
                    else {
                        hoe.setItemMeta(dmg);
                    }
                }
            }

        }


    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent e){
        Projectile proj = e.getEntity();

        if(teams != null){
            if(e.getEntity().getShooter() instanceof Player p){
                if(!teams.canModifyChunk(p,proj.getChunk()))
                    return;
            }
            else if(teams.canModifyChunk(proj.getChunk())){
                return;
            }
        }

        if(proj instanceof Snowball){
            Snowball snowball = (Snowball)proj;
            Material mat = snowball.getItem().getType();
            if(e.getHitBlock() != null) {
                BlockFace bf = e.getHitBlockFace();
                Block b = e.getHitBlock().getRelative(bf);
                if(computer != null) {
                    
                    if(snowball.getShooter() instanceof Player p){
                        if(!computer.canModifyChunk(p,b.getChunk())){
                            e.setCancelled(true);
                            return;
                        }
                    }
                    else if (!computer.canModifyChunk(b.getChunk())){
                        e.setCancelled(true);
                        return;
                    }
                }

                if (mat == Material.TORCH ||
                        mat == Material.REDSTONE_TORCH ||
                        mat == Material.SOUL_TORCH ||
                        mat == Material.END_ROD ||
                        mat == Material.COBWEB ||
                        mat == Material.COPPER_TORCH) {
                    if (b.getType().equals(Material.AIR)) {
                        if(mat == Material.COBWEB) {
                            b.setType(Material.COBWEB);
                            return;
                        }
                        else if (bf == BlockFace.UP) {
                            b.setType(mat);
                            return;
                        } else if (mat == Material.END_ROD) {
                            b.setType(Material.END_ROD);
                            Directional t = (Directional) b.getBlockData();
                            t.setFacing(bf);
                            b.setBlockData(t);
                            b.getState().update();
                            return;
                        } else if (bf != BlockFace.DOWN) {
                            if (mat == Material.TORCH)
                                b.setType(Material.WALL_TORCH);
                            else if (mat == Material.REDSTONE_TORCH)
                                b.setType(Material.REDSTONE_WALL_TORCH);
                            else if (mat == Material.SOUL_TORCH)
                                b.setType(Material.SOUL_WALL_TORCH);
                            else if(mat == Material.COPPER_TORCH)
                                b.setType(Material.COPPER_WALL_TORCH);
                            Directional t = (Directional) b.getBlockData();
                            t.setFacing(bf);
                            b.setBlockData(t);
                            b.getState().update();
                            return;
                        }
                    }
                    else b.getWorld().dropItem(b.getLocation(),new ItemStack(mat,1));
                }
            }
            if(e.getHitEntity() != null) {
                if (e.getHitEntity() instanceof LivingEntity){
                    LivingEntity ent = (LivingEntity) e.getHitEntity();
                    if(mat == Material.TORCH || mat == Material.MAGMA_CREAM || mat == Material.SOUL_TORCH || mat == Material.COPPER_TORCH)
                        ent.setFireTicks(60);
                    if(mat == Material.SLIME_BALL || mat == Material.MAGMA_CREAM || mat == Material.CLAY_BALL) {
                        ent.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 0));
                        ent.addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE,60,0));
                    }
                    if(mat == Material.COBWEB){
                        Block b = ent.getLocation().getBlock();
                        if(b.getType().equals(Material.AIR))
                            b.setType(Material.COBWEB);
                    }
                    if(isEnabled(MechanicType.SNOWBALL_FREEZE) && (mat == Material.SNOWBALL || proj instanceof IceBall))
                        ent.setFreezeTicks(440);
                    if(mat == Material.GLOW_INK_SAC || mat == Material.END_ROD)
                        ent.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING,300,0));
                    if(mat == Material.INK_SAC)
                        ent.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS,60,0));
                }
            }
        }
    }
}
