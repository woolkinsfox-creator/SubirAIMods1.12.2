package com.seguidorpro.mod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class LangHelper {

    @SideOnly(Side.CLIENT)
    public static String getClientLang() {
        try {
            if (Minecraft.getMinecraft() != null && Minecraft.getMinecraft().getLanguageManager() != null
                    && Minecraft.getMinecraft().getLanguageManager().getCurrentLanguage() != null) {
                return Minecraft.getMinecraft().getLanguageManager().getCurrentLanguage().getLanguageCode();
            }
        } catch (Throwable ignored) {}
        return "es_es";
    }

    public static String getLang(EntityPlayer player) {
        return "es_es";
    }

    public static String tr(String key) {
        return msg(getClientLang(), key);
    }

    public static String msg(String lang, String key, Object... args) {
        String l = lang == null ? "es" : lang.toLowerCase();
        String base = obtenerTexto(l, key);
        if (args != null && args.length > 0) {
            try {
                return String.format(base, args);
            } catch (Exception e) {
                return base;
            }
        }
        return base;
    }

    private static String obtenerTexto(String l, String key) {
        if (l.startsWith("en")) {
            if ("item_invocador".equals(key)) return "Follower Summoner";
            if ("gui.hire_title".equals(key)) return "Hire this follower?";
            if ("gui.hire".equals(key)) return "Hire";
            if ("gui.no".equals(key)) return "No";
            if ("not_yours".equals(key)) return "This follower belongs to another player.";
            if ("mode_follow".equals(key)) return "%s: Following you";
            if ("mode_stay".equals(key)) return "%s: Staying still";
            if ("mode_patrol".equals(key)) return "%s: Patrolling";
            if ("no_pickaxe".equals(key)) return "%s: I don't have a pickaxe.";
            if ("no_axe".equals(key)) return "%s: I don't have an axe.";
            if ("mining_start".equals(key)) return "%s: Scanning ores in 100x100...";
            if ("mining_done".equals(key)) return "%s: No more ores found in 100x100 range.";
            if ("no_more_ores".equals(key)) return "%s: No more ores found in 100x100 range.";
            if ("chopping_start".equals(key)) return "%s: Looking for trees to chop...";
            if ("chopping_done".equals(key)) return "%s: No more nearby trees found.";
            if ("no_more_trees".equals(key)) return "%s: No more nearby trees found.";
            if ("home_set".equals(key)) return "%s: Home set at bed (%d, %d, %d).";
            if ("no_bed".equals(key)) return "%s: No free bed found inside a room with a door.";
            if ("using_backpack".equals(key)) return "%s: My inventory is full, using my backpack.";
            if ("all_backpacks_full".equals(key)) return "%s: My inventory and all my backpacks are full!";
            if ("all_full".equals(key)) return "%s: My inventory and all my backpacks are full!";
            if ("gave_food".equals(key)) return "%s: You looked hungry, take some food!";
            if ("no_food_sleep".equals(key)) return "%s: I'm hurt and have no food, going to sleep to heal.";
            if ("recovering".equals(key)) return "%s has fallen and is recovering health slowly.";
            if ("recovered".equals(key)) return "%s has fully recovered!";
            if ("level_up".equals(key)) return "%s leveled up to level %d!";
            if ("tamed_wolf".equals(key)) return "%s tamed a wolf to protect us!";
            if ("pet_hurt".equals(key)) return "%s: Your pet %s is hurt and I have no food/medicine to heal it.";
        } else if (l.startsWith("pt")) {
            if ("item_invocador".equals(key)) return "Invocador de Seguidor";
            if ("gui.hire_title".equals(key)) return "Contratar este seguidor?";
            if ("gui.hire".equals(key)) return "Contratar";
            if ("gui.no".equals(key)) return "Nao";
            if ("not_yours".equals(key)) return "Este seguidor pertence a outro jogador.";
            if ("mode_follow".equals(key)) return "%s: Seguindo voce";
            if ("mode_stay".equals(key)) return "%s: Parado";
            if ("mode_patrol".equals(key)) return "%s: Patrulhando";
            if ("no_pickaxe".equals(key)) return "%s: Nao tenho picareta.";
            if ("no_axe".equals(key)) return "%s: Nao tenho machado.";
            if ("mining_start".equals(key)) return "%s: Procurando minerios em 100x100...";
            if ("mining_done".equals(key)) return "%s: Nao encontrei mais minerios.";
            if ("no_more_ores".equals(key)) return "%s: Nao encontrei mais minerios.";
            if ("chopping_start".equals(key)) return "%s: Procurando arvores para cortar...";
            if ("chopping_done".equals(key)) return "%s: Nao encontrei mais arvores.";
            if ("no_more_trees".equals(key)) return "%s: Nao encontrei mais arvores.";
            if ("home_set".equals(key)) return "%s: Casa definida na cama (%d, %d, %d).";
            if ("no_bed".equals(key)) return "%s: Nenhuma cama livre encontrada em um quarto com porta.";
            if ("using_backpack".equals(key)) return "%s: Inventario cheio, usando mochila.";
            if ("all_backpacks_full".equals(key)) return "%s: Inventario e mochilas cheios!";
            if ("all_full".equals(key)) return "%s: Inventario e mochilas cheios!";
            if ("gave_food".equals(key)) return "%s: Toma um pouco de comida!";
            if ("no_food_sleep".equals(key)) return "%s: Estou ferido e sem comida, vou dormir para curar.";
            if ("recovering".equals(key)) return "%s caiu e esta regenerando vida.";
            if ("recovered".equals(key)) return "%s recuperou toda a vida!";
            if ("level_up".equals(key)) return "%s subiu para o nivel %d!";
            if ("tamed_wolf".equals(key)) return "%s domesticou um lobo!";
            if ("pet_hurt".equals(key)) return "%s: Seu pet %s esta ferido e nao tenho comida.";
        }
        if ("item_invocador".equals(key)) return "Invocador de Seguidor";
        if ("gui.hire_title".equals(key)) return "Contratar este seguidor?";
        if ("gui.hire".equals(key)) return "Contratar";
        if ("gui.no".equals(key)) return "No";
        if ("not_yours".equals(key)) return "Este seguidor pertenece a otro jugador.";
        if ("mode_follow".equals(key)) return "%s: Seguirte";
        if ("mode_stay".equals(key)) return "%s: Quieto";
        if ("mode_patrol".equals(key)) return "%s: Patrullar";
        if ("no_pickaxe".equals(key)) return "%s: No tengo pico.";
        if ("no_axe".equals(key)) return "%s: No tengo hacha.";
        if ("mining_start".equals(key)) return "%s: Escaneando minerales en 100x100...";
        if ("mining_done".equals(key)) return "%s: No encontre mas minerales en el rango 100x100.";
        if ("no_more_ores".equals(key)) return "%s: No encontre mas minerales en el rango 100x100.";
        if ("chopping_start".equals(key)) return "%s: Buscando arboles para talar...";
        if ("chopping_done".equals(key)) return "%s: No encontre mas arboles cercanos.";
        if ("no_more_trees".equals(key)) return "%s: No encontre mas arboles cercanos.";
        if ("home_set".equals(key)) return "%s: Hogar asignado en la cama (%d, %d, %d).";
        if ("no_bed".equals(key)) return "%s: No encontre ninguna cama libre dentro de una habitacion con puerta.";
        if ("using_backpack".equals(key)) return "%s: Mi inventario esta lleno, usando mi mochila.";
        if ("all_backpacks_full".equals(key)) return "%s: Mi inventario y todas mis mochilas estan llenas!";
        if ("all_full".equals(key)) return "%s: Mi inventario y todas mis mochilas estan llenas!";
        if ("gave_food".equals(key)) return "%s: Tenias hambre, toma comida!";
        if ("no_food_sleep".equals(key)) return "%s: Estoy herido y no tengo comida, voy a dormir para curarme.";
        if ("recovering".equals(key)) return "%s ha caido y esta regenerando vida poco a poco.";
        if ("recovered".equals(key)) return "%s se ha recuperado por completo!";
        if ("level_up".equals(key)) return "%s subio al nivel %d!";
        if ("tamed_wolf".equals(key)) return "%s domestico un lobo para protegernos!";
        if ("pet_hurt".equals(key)) return "%s: Tu mascota %s esta herida y no tengo comida para curarla.";
        return key;
    }
}
