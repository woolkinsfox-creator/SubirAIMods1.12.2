package com.mobsai.mod.factions;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;
import java.util.*;

public class FactionManager {
    public static final int MAX_FACTION_MEMBERS = 200;
    private static final int DANGER_THRESHOLD = 50;
    private static final double MIN_FACTION_DISTANCE_SQ = 1024.0D;

    private static final String[] PREFIXES = {"Legion", "Horda", "Clan", "Orden", "Imperio", "Pacto", "Vanguardia", "Secta"};
    private static final String[] SUFFIXES = {"de Hierro", "Carmesi", "de Obsidiana", "del Abismo", "Sombria", "de Acero", "Eterna", "del Norte"};
    private static final String[] BOSS_NAMES = {"Kael", "Vorgath", "Malakor", "Zorak", "Tharok", "Draven", "Morgul", "Kryos", "Azazel", "Ragnar"};
    private static final String[] BOSS_TITLES = {"el Conquistador", "Forjahierro", "el Implacable", "Senor de la Guerra", "el Destructor", "el Sabio"};

    private static final List<String> activeFactions = new ArrayList<String>();
    private static final Map<String, BlockPos> factionCenters = new HashMap<String, BlockPos>();
    private static final Map<String, Integer> factionCounts = new HashMap<String, Integer>();
    private static final Map<String, UUID> factionLeaders = new HashMap<String, UUID>();
    private static final Map<UUID, BossInfoServer> bossBars = new HashMap<UUID, BossInfoServer>();
    private static final Set<String> dangerAnnounced = new HashSet<String>();
    private static final Map<String, String> diplomacy = new HashMap<String, String>();
    private static final Random rand = new Random();
    private static int diplomacyTimer = 0;

    public static void broadcastMessage(String msg) {
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server != null) {
            server.getPlayerList().sendMessage(new TextComponentString(msg));
        }
    }

    public static String generateRandomFactionName() {
        String name = PREFIXES[rand.nextInt(PREFIXES.length)] + " " + SUFFIXES[rand.nextInt(SUFFIXES.length)];
        if (activeFactions.contains(name)) {
            name = name + " " + (10 + rand.nextInt(89));
        }
        return name;
    }

    public static String generateRandomBossName() {
        return BOSS_NAMES[rand.nextInt(BOSS_NAMES.length)] + " " + BOSS_TITLES[rand.nextInt(BOSS_TITLES.length)];
    }

    public static String assignOrJoinFaction(EntityLiving mob) {
        if (mob.getEntityData().hasKey("MobFaction")) {
            return mob.getEntityData().getString("MobFaction");
        }
        BlockPos mobPos = mob.getPosition();
        String chosenFaction = null;
        double closestDist = Double.MAX_VALUE;
        for (String faction : activeFactions) {
            BlockPos center = factionCenters.get(faction);
            int count = factionCounts.getOrDefault(faction, 0);
            if (center != null && MAX_FACTION_MEMBERS > count) {
                double distSq = center.distanceSq(mobPos);
                if (MIN_FACTION_DISTANCE_SQ >= distSq && closestDist > distSq) {
                    closestDist = distSq;
                    chosenFaction = faction;
                }
            }
        }
        if (chosenFaction == null) {
            chosenFaction = generateRandomFactionName();
            activeFactions.add(chosenFaction);
            factionCenters.put(chosenFaction, mobPos);
            factionCounts.put(chosenFaction, 0);
        }
        mob.getEntityData().setString("MobFaction", chosenFaction);
        int newCount = factionCounts.getOrDefault(chosenFaction, 0) + 1;
        factionCounts.put(chosenFaction, newCount);
        if (newCount > DANGER_THRESHOLD && !dangerAnnounced.contains(chosenFaction)) {
            dangerAnnounced.add(chosenFaction);
            broadcastMessage(TextFormatting.DARK_RED + "[ALERTA] La faccion " + TextFormatting.GOLD + chosenFaction + TextFormatting.DARK_RED + " es un gran peligro (" + newCount + " miembros).");
        }
        return chosenFaction;
    }

    public static String getFaction(EntityLiving mob) { return mob.getEntityData().getString("MobFaction"); }
    public static BlockPos getFactionCenter(String faction) { return factionCenters.get(faction); }
    public static int getFactionPopulation(String faction) { return factionCounts.getOrDefault(faction, 1); }

    private static String getRelationKey(String f1, String f2) {
        if (f2.compareTo(f1) > 0) return f1 + ":" + f2;
        return f2 + ":" + f1;
    }

    public static boolean areEnemies(String f1, String f2) {
        if (f1 == null || f2 == null || f1.isEmpty() || f2.isEmpty() || f1.equals(f2)) return false;
        String key = getRelationKey(f1, f2);
        String status = diplomacy.get(key);
        if (status == null) {
            if (75 > rand.nextInt(100)) {
                diplomacy.put(key, "WAR");
                broadcastMessage(TextFormatting.RED + "[GUERRA] La faccion " + f1 + " ha declarado la guerra a " + f2 + "!");
                return true;
            } else {
                diplomacy.put(key, "ALLY");
                broadcastMessage(TextFormatting.GREEN + "[ALIANZA] Las facciones " + f1 + " y " + f2 + " han firmado una alianza!");
                return false;
            }
        }
        return "WAR".equals(status);
    }

    public static void tickDiplomacy() {
        diplomacyTimer++;
        if (200 > diplomacyTimer) return;
        diplomacyTimer = 0;
        if (2 > activeFactions.size()) return;
        String f1 = activeFactions.get(rand.nextInt(activeFactions.size()));
        String f2 = activeFactions.get(rand.nextInt(activeFactions.size()));
        if (f1.equals(f2)) return;
        String key = getRelationKey(f1, f2);
        String current = diplomacy.get(key);
        if ("ALLY".equals(current) && rand.nextInt(4) == 0) {
            diplomacy.put(key, "WAR");
            broadcastMessage(TextFormatting.RED + "[TRAICION] La alianza entre " + f1 + " y " + f2 + " se ha roto! Estalla la guerra.");
        } else if ("WAR".equals(current) && rand.nextInt(5) == 0) {
            diplomacy.put(key, "ALLY");
            broadcastMessage(TextFormatting.AQUA + "[PAZ] " + f1 + " y " + f2 + " han acordado una tregua y alianza.");
        }
    }

    public static double calculatePower(EntityLiving mob) {
        double power = mob.getMaxHealth();
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            ItemStack stack = mob.getItemStackFromSlot(slot);
            if (!stack.isEmpty()) power += 15.0 + (stack.isItemEnchanted() ? 20.0 : 0.0);
        }
        return power;
    }

    public static void updateLeader(EntityLiving mob) {
        World world = mob.world;
        if (world.isRemote || !mob.isEntityAlive()) return;
        String faction = assignOrJoinFaction(mob);
        UUID currentLeaderId = factionLeaders.get(faction);
        EntityLiving currentLeader = null;
        if (currentLeaderId != null) {
            for (Object obj : world.loadedEntityList) {
                if (obj instanceof EntityLiving) {
                    EntityLiving entity = (EntityLiving) obj;
                    if (entity.getUniqueID().equals(currentLeaderId) && entity.isEntityAlive()) {
                        currentLeader = entity;
                        break;
                    }
                }
            }
        }
        if (currentLeader == null || calculatePower(mob) > calculatePower(currentLeader)) {
            if (currentLeader != null && bossBars.containsKey(currentLeader.getUniqueID())) removeBossBar(currentLeader.getUniqueID());
            factionLeaders.put(faction, mob.getUniqueID());
            String bossName = generateRandomBossName();
            mob.setCustomNameTag(TextFormatting.GOLD + "[" + faction + "] Jefe " + bossName);
            mob.setAlwaysRenderNameTag(true);
            if (80.0D > mob.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).getBaseValue()) {
                mob.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(80.0D);
                mob.setHealth(80.0F);
            }
        }
        if (mob.getUniqueID().equals(factionLeaders.get(faction))) {
            BossInfoServer bossInfo = bossBars.get(mob.getUniqueID());
            if (bossInfo == null) {
                bossInfo = new BossInfoServer(new TextComponentString(mob.getCustomNameTag()), BossInfo.Color.RED, BossInfo.Overlay.PROGRESS);
                bossBars.put(mob.getUniqueID(), bossInfo);
            }
            bossInfo.setPercent(mob.getHealth() / mob.getMaxHealth());
            for (EntityPlayer p : world.playerEntities) {
                if (p instanceof EntityPlayerMP) {
                    EntityPlayerMP player = (EntityPlayerMP) p;
                    if (1200.0D > player.getDistanceSq(mob)) bossInfo.addPlayer(player);
                    else bossInfo.removePlayer(player);
                }
            }
        }
    }

    public static void onMobDeath(EntityLiving mob, DamageSource source) {
        String faction = getFaction(mob);
        UUID id = mob.getUniqueID();
        removeBossBar(id);
        if (faction == null || faction.isEmpty()) return;
        if (id.equals(factionLeaders.get(faction))) {
            factionLeaders.remove(faction);
            broadcastMessage(TextFormatting.YELLOW + "[CAIDA] El lider de la faccion " + faction + " (" + mob.getCustomNameTag() + ") ha caido en combate!");
            if (source != null && source.getTrueSource() instanceof EntityPlayer) {
                EntityPlayer killer = (EntityPlayer) source.getTrueSource();
                for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
                    ItemStack equip = mob.getItemStackFromSlot(slot);
                    if (!equip.isEmpty()) mob.entityDropItem(equip.copy(), 0.5F);
                }
                ItemStack rewardBook = new ItemStack(Items.ENCHANTED_BOOK);
                EnchantmentHelper.addRandomEnchantment(rand, rewardBook, 30, true);
                if (!killer.inventory.addItemStackToInventory(rewardBook)) killer.dropItem(rewardBook, false);
                killer.sendMessage(new TextComponentString(TextFormatting.LIGHT_PURPLE + "[RECOMPENSA] Has derrotado al lider y recibido su equipamiento y un libro encantado!"));
            }
        }
        int count = factionCounts.getOrDefault(faction, 1) - 1;
        if (0 >= count) {
            factionCounts.remove(faction);
            factionCenters.remove(faction);
            activeFactions.remove(faction);
            dangerAnnounced.remove(faction);
            broadcastMessage(TextFormatting.GRAY + "[DISOLUCION] La faccion " + faction + " ha caido y sus miembros restantes se han dispersado.");
        } else {
            factionCounts.put(faction, count);
        }
    }

    public static void removeBossBar(UUID id) {
        BossInfoServer bar = bossBars.remove(id);
        if (bar != null) {
            for (EntityPlayerMP player : new ArrayList<EntityPlayerMP>(bar.getPlayers())) bar.removePlayer(player);
            bar.setVisible(false);
        }
    }
}
