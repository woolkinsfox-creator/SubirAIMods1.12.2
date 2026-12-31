package com.mobsai.mod.factions;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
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

    private static final String[] PREFIXES = {"Legion", "Horda", "Clan", "Orden", "Imperio", "Pacto", "Vanguardia", "Secta"};
    private static final String[] SUFFIXES = {"de Hierro", "Carmesi", "de Obsidiana", "del Abismo", "Sombria", "de Acero", "Eterna", "del Norte"};
    private static final String[] BOSS_NAMES = {"Kael", "Vorgath", "Malakor", "Zorak", "Tharok", "Draven", "Morgul", "Kryos", "Azazel", "Ragnar"};
    private static final String[] BOSS_TITLES = {"el Conquistador", "Forjahierro", "el Implacable", "Senor de la Guerra", "el Destructor", "el Sabio"};

    private static final List<String> activeFactions = new ArrayList<>();
    private static final Map<String, Integer> factionCounts = new HashMap<>();
    private static final Map<String, UUID> factionLeaders = new HashMap<>();
    private static final Map<UUID, BossInfoServer> bossBars = new HashMap<>();
    private static final Set<String> dangerAnnounced = new HashSet<>();
    private static final Map<String, String> diplomacy = new HashMap<>();
    private static final Random rand = new Random();

    public static void broadcastMessage(String msg) {
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server != null) {
            server.getPlayerList().sendMessage(new TextComponentString(msg));
        }
    }

    public static String generateRandomFactionName() {
        return PREFIXES[rand.nextInt(PREFIXES.length)] + " " + SUFFIXES[rand.nextInt(SUFFIXES.length)];
    }

    public static String generateRandomBossName() {
        return BOSS_NAMES[rand.nextInt(BOSS_NAMES.length)] + " " + BOSS_TITLES[rand.nextInt(BOSS_TITLES.length)];
    }

    public static String assignOrJoinFaction(EntityLiving mob) {
        if (mob.getEntityData().hasKey("MobFaction")) {
            return mob.getEntityData().getString("MobFaction");
        }

        if (activeFactions.size() < 4 || rand.nextInt(15) == 0) {
            String newFaction = generateRandomFactionName();
            if (!activeFactions.contains(newFaction)) {
                activeFactions.add(newFaction);
                factionCounts.put(newFaction, 0);
            }
        }

        Collections.shuffle(activeFactions);
        for (String faction : activeFactions) {
            int count = factionCounts.getOrDefault(faction, 0);
            if (count < MAX_FACTION_MEMBERS) {
                mob.getEntityData().setString("MobFaction", faction);
                count++;
                factionCounts.put(faction, count);

                if (count > DANGER_THRESHOLD && !dangerAnnounced.contains(faction)) {
                    dangerAnnounced.add(faction);
                    broadcastMessage(TextFormatting.DARK_RED + "[ALERTA] La faccion " + TextFormatting.GOLD + faction + TextFormatting.DARK_RED + " es un gran peligro (" + count + " miembros).");
                }
                return faction;
            }
        }

        String fallback = generateRandomFactionName();
        activeFactions.add(fallback);
        factionCounts.put(fallback, 1);
        mob.getEntityData().setString("MobFaction", fallback);
        return fallback;
    }

    public static String getFaction(EntityLiving mob) {
        return mob.getEntityData().getString("MobFaction");
    }

    public static boolean areEnemies(String f1, String f2) {
        if (f1 == null || f2 == null || f1.isEmpty() || f2.isEmpty() || f1.equals(f2)) return false;
        String key = f1.compareTo(f2)  e.getUniqueID().equals(currentLeaderId))) {
                if (entity.isEntityAlive()) {
                    currentLeader = entity;
                    break;
                }
            }
        }

        if (currentLeader == null || calculatePower(mob) > calculatePower(currentLeader)) {
            if (currentLeader != null && bossBars.containsKey(currentLeader.getUniqueID())) {
                BossInfoServer oldBar = bossBars.remove(currentLeader.getUniqueID());
                oldBar.setVisible(false);
            }
            factionLeaders.put(faction, mob.getUniqueID());
            String bossName = generateRandomBossName();
            mob.setCustomNameTag(TextFormatting.GOLD + "[" + faction + "] Jefe " + bossName);
            mob.setAlwaysRenderNameTag(true);
            if (mob.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).getBaseValue() < 80.0D) {
                mob.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(80.0D);
                mob.setHealth(80.0F);
            }
        }

        if (mob.getUniqueID().equals(factionLeaders.get(faction))) {
            BossInfoServer bossInfo = bossBars.computeIfAbsent(mob.getUniqueID(), id ->
                new BossInfoServer(new TextComponentString(mob.getCustomNameTag()), BossInfo.Color.RED, BossInfo.Overlay.PROGRESS)
            );
            bossInfo.setPercent(mob.getHealth() / mob.getMaxHealth());

            for (EntityPlayerMP player : world.getPlayers(EntityPlayerMP.class, p -> p.getDistanceSq(mob) < 1200)) {
                bossInfo.addPlayer(player);
            }
            for (EntityPlayerMP player : new ArrayList<>(bossInfo.getPlayers())) {
                if (player.getDistanceSq(mob) >= 1200 || !mob.isEntityAlive()) {
                    bossInfo.removePlayer(player);
                }
            }
        }
    }

    public static void onMobDeath(EntityLiving mob) {
        String faction = getFaction(mob);
        if (faction == null || faction.isEmpty()) return;

        UUID id = mob.getUniqueID();
        if (id.equals(factionLeaders.get(faction))) {
            factionLeaders.remove(faction);
            removeBossBar(id);
            broadcastMessage(TextFormatting.YELLOW + "[CAIDA] El lider de la faccion " + faction + " (" + mob.getCustomNameTag() + ") ha caido en combate!");
        }

        int count = factionCounts.getOrDefault(faction, 1) - 1;
        if (count <= 0) {
            factionCounts.remove(faction);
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
            bar.setVisible(false);
        }
    }
}
