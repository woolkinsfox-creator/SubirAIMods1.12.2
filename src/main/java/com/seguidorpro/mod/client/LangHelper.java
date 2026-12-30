package com.seguidorpro.mod.client;

import net.minecraft.entity.player.EntityPlayer;
import java.util.HashMap;
import java.util.Map;

public class LangHelper {
    private static final Map<String, Map<String, String>> TEXTOS = new HashMap<String, Map<String, String>>();

    static {
        Map<String, String> es = new HashMap<String, String>();
        es.put("not_yours", "Este seguidor pertenece a otro jugador.");
        es.put("mode_follow", "%s: Seguirte");
        es.put("mode_stay", "%s: Quieto");
        es.put("mode_patrol", "%s: Patrullar");
        es.put("no_pickaxe", "%s: No tengo pico.");
        es.put("no_axe", "%s: No tengo hacha.");
        es.put("mining_start", "%s: Escaneando minerales en 100x100...");
        es.put("mining_done", "%s: No encontre mas minerales en el rango 100x100.");
        es.put("chopping_start", "%s: Buscando arboles para talar...");
        es.put("chopping_done", "%s: No encontre mas arboles cercanos.");
        es.put("home_set", "%s: Hogar asignado en la cama (%d, %d, %d).");
        es.put("home_none", "%s: No encontre ninguna cama libre dentro de una habitacion con puerta.");
        es.put("level_up", "%s subio al nivel %d.");
        es.put("recovering", "%s ha caido y se esta regenerando...");
        es.put("recovered", "%s se ha recuperado por completo.");
        es.put("no_food_sleep", "%s: No tengo comida, ire a dormir para curarme.");
        es.put("gave_food", "%s: Toma algo de comida para recuperar hambre.");
        es.put("using_backpack", "%s: Inventario lleno, guardando en mochila.");
        es.put("all_backpacks_full", "%s: Mi inventario y todas mis mochilas estan llenas.");
        TEXTOS.put("es", es);

        Map<String, String> en = new HashMap<String, String>();
        en.put("not_yours", "This follower belongs to another player.");
        en.put("mode_follow", "%s: Following you");
        en.put("mode_stay", "%s: Staying put");
        en.put("mode_patrol", "%s: Patrolling");
        en.put("no_pickaxe", "%s: I don't have a pickaxe.");
        en.put("no_axe", "%s: I don't have an axe.");
        en.put("mining_start", "%s: Scanning ores in 100x100...");
        en.put("mining_done", "%s: No more ores found in 100x100 range.");
        en.put("chopping_start", "%s: Looking for trees to chop...");
        en.put("chopping_done", "%s: No more trees found nearby.");
        en.put("home_set", "%s: Home set at bed (%d, %d, %d).");
        en.put("home_none", "%s: No free bed found inside a closed room with a door.");
        en.put("level_up", "%s leveled up to %d.");
        en.put("recovering", "%s fell and is regenerating...");
        en.put("recovered", "%s has fully recovered.");
        en.put("no_food_sleep", "%s: I have no food, going to sleep to heal.");
        en.put("gave_food", "%s: Here is some food for your hunger.");
        en.put("using_backpack", "%s: Inventory full, storing in backpack.");
        en.put("all_backpacks_full", "%s: My inventory and all backpacks are full.");
        TEXTOS.put("en", en);
    }

    public static String getLang(EntityPlayer player) {
        return "es";
    }

    public static String msg(String lang, String key, Object... args) {
        Map<String, String> map = TEXTOS.get(lang);
        if (map == null) map = TEXTOS.get("es");
        String template = map.get(key);
        if (template == null) template = TEXTOS.get("es").getOrDefault(key, key);
        try {
            return args.length > 0 ? String.format(template, args) : template;
        } catch (Exception e) {
            return template;
        }
    }
}
