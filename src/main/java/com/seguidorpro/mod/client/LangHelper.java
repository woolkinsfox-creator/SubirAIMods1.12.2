package com.seguidorpro.mod.client;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.text.translation.I18n;
import java.util.HashMap;
import java.util.Map;

public class LangHelper {
    private static final Map<String, String> ES = new HashMap<String, String>();
    private static final Map<String, String> EN = new HashMap<String, String>();

    static {
        ES.put("item.invocador_seguidor", "Invocador de Seguidor");
        ES.put("gui.contratar.titulo", "Contratar este seguidor?");
        ES.put("gui.contratar.si", "Contratar");
        ES.put("gui.contratar.no", "No");
        ES.put("not_yours", "Este seguidor pertenece a otro jugador.");
        ES.put("mode_follow", "%s: Siguiendo");
        ES.put("mode_stay", "%s: Quieto");
        ES.put("mode_patrol", "%s: Patrullando");
        ES.put("no_pickaxe", "%s: No tengo un pico adecuado para este bloque.");
        ES.put("mining_start", "%s: Escaneando minerales en 100x100...");
        ES.put("mining_done", "%s: No encontre mas minerales cercanos.");
        ES.put("no_axe", "%s: No tengo hacha en mi inventario.");
        ES.put("chopping_start", "%s: Buscando arboles para talar...");
        ES.put("no_more_trees", "%s: No encontre mas arboles cercanos.");
        ES.put("no_more_ores", "%s: No encontre mas minerales.");
        ES.put("no_food_sleep", "%s: No tengo comida, ire a dormir para curarme.");
        ES.put("gave_food", "%s: Toma algo de comida!");
        ES.put("using_backpack", "%s: Inventario lleno, guardando en mochila.");
        ES.put("all_backpacks_full", "%s: Todas mis mochilas estan llenas.");
        ES.put("all_full", "%s: Mi inventario esta completamente lleno.");
        ES.put("home_set", "%s: Hogar asignado en la cama (%d, %d, %d).");
        ES.put("no_home_bed", "%s: No encontre una cama libre en una habitacion con puerta.");
        ES.put("level_up", "%s subio al nivel %d!");
        ES.put("downed", "%s ha caido y se esta regenerando...");
        ES.put("recovered", "%s se ha recuperado por completo!");

        EN.put("item.invocador_seguidor", "Follower Summoner");
        EN.put("gui.contratar.titulo", "Hire this follower?");
        EN.put("gui.contratar.si", "Hire");
        EN.put("gui.contratar.no", "No");
        EN.put("not_yours", "This follower belongs to another player.");
        EN.put("mode_follow", "%s: Following");
        EN.put("mode_stay", "%s: Staying");
        EN.put("mode_patrol", "%s: Patrolling");
        EN.put("no_pickaxe", "%s: I don't have a suitable pickaxe for this block.");
        EN.put("mining_start", "%s: Scanning ores in 100x100...");
        EN.put("mining_done", "%s: No more ores found nearby.");
        EN.put("no_axe", "%s: I don't have an axe in my inventory.");
        EN.put("chopping_start", "%s: Looking for trees to chop...");
        EN.put("no_more_trees", "%s: No more trees found nearby.");
        EN.put("no_more_ores", "%s: No more ores found.");
        EN.put("no_food_sleep", "%s: No food left, going to sleep to heal.");
        EN.put("gave_food", "%s: Here, take some food!");
        EN.put("using_backpack", "%s: Inventory full, storing in backpack.");
        EN.put("all_backpacks_full", "%s: All my backpacks are full.");
        EN.put("all_full", "%s: My inventory is completely full.");
        EN.put("home_set", "%s: Home set at bed (%d, %d, %d).");
        EN.put("no_home_bed", "%s: No free bed found inside a room with a door.");
        EN.put("level_up", "%s leveled up to level %d!");
        EN.put("downed", "%s went down and is regenerating...");
        EN.put("recovered", "%s has fully recovered!");
    }

    public static String getLang(EntityPlayer player) {
        return "es";
    }

    public static String tr(String key) {
        if (I18n.canTranslate(key)) {
            return I18n.translateToLocal(key);
        }
        return ES.containsKey(key) ? ES.get(key) : key;
    }

    public static String msg(String lang, String key, Object... args) {
        Map<String, String> map = (lang != null && lang.startsWith("en")) ? EN : ES;
        String pattern = map.containsKey(key) ? map.get(key) : (ES.containsKey(key) ? ES.get(key) : key);
        try {
            return args != null && args.length > 0 ? String.format(pattern, args) : pattern;
        } catch (Exception e) {
            return pattern;
        }
    }
}
