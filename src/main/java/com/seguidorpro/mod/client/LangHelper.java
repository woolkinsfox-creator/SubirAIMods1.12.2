package com.seguidorpro.mod.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.FMLCommonHandler;
import java.util.HashMap;
import java.util.Map;

public class LangHelper {
    private static final Map<String, String> ES = new HashMap<String, String>();
    private static final Map<String, String> EN = new HashMap<String, String>();
    private static final Map<String, String> PT = new HashMap<String, String>();
    private static final Map<String, String> JA = new HashMap<String, String>();

    static {
        ES.put("item_invocador", "Invocador de Seguidor (5 Usos)");
        ES.put("entity_seguidor", "Seguidor");
        ES.put("key_category", "Seguidor Pro AI");
        ES.put("key_menu", "Abrir Menu del Seguidor");
        ES.put("gui_hire_title", "Contratar este seguidor?");
        ES.put("gui_hire", "Contratar");
        ES.put("gui_no", "No");
        ES.put("gui_inv", "1. Inventario");
        ES.put("gui_mine", "2. Minar (100x100)");
        ES.put("gui_home", "3. Este es tu hogar");
        ES.put("gui_chop", "4. Talar");
        ES.put("gui_edit", "5. Editar (Nombre / Skin)");
        ES.put("gui_name", "Nombre del Seguidor:");
        ES.put("gui_save_name", "Guardar Nombre");
        ES.put("gui_change_skin", "Cambiar Skin (.png)");
        ES.put("gui_body_slim", "Cuerpo: Slim (3px)");
        ES.put("gui_body_def", "Cuerpo: Default (4px)");
        ES.put("gui_back", "Volver");
        ES.put("gui_inv_title", "Inventario del Seguidor");
        ES.put("gui_no_follower", "No tienes ningun seguidor contratado cerca.");

        EN.put("item_invocador", "Follower Summoner (5 Uses)");
        EN.put("entity_seguidor", "Follower");
        EN.put("key_category", "Follower Pro AI");
        EN.put("key_menu", "Open Follower Menu");
        EN.put("gui_hire_title", "Hire this follower?");
        EN.put("gui_hire", "Hire");
        EN.put("gui_no", "No");
        EN.put("gui_inv", "1. Inventory");
        EN.put("gui_mine", "2. Mine (100x100)");
        EN.put("gui_home", "3. This is your home");
        EN.put("gui_chop", "4. Chop Trees");
        EN.put("gui_edit", "5. Edit (Name / Skin)");
        EN.put("gui_name", "Follower Name:");
        EN.put("gui_save_name", "Save Name");
        EN.put("gui_change_skin", "Change Skin (.png)");
        EN.put("gui_body_slim", "Body: Slim (3px)");
        EN.put("gui_body_def", "Body: Default (4px)");
        EN.put("gui_back", "Back");
        EN.put("gui_inv_title", "Follower Inventory");
        EN.put("gui_no_follower", "No hired follower nearby.");

        PT.put("item_invocador", "Invocador de Seguidor (5 Usos)");
        PT.put("entity_seguidor", "Seguidor");
        PT.put("key_category", "Seguidor Pro AI");
        PT.put("key_menu", "Abrir Menu do Seguidor");
        PT.put("gui_hire_title", "Contratar este seguidor?");
        PT.put("gui_hire", "Contratar");
        PT.put("gui_no", "Nao");
        PT.put("gui_inv", "1. Inventario");
        PT.put("gui_mine", "2. Minerar (100x100)");
        PT.put("gui_home", "3. Esta e a sua casa");
        PT.put("gui_chop", "4. Cortar Arvores");
        PT.put("gui_edit", "5. Editar (Nome / Skin)");
        PT.put("gui_name", "Nome do Seguidor:");
        PT.put("gui_save_name", "Salvar Nome");
        PT.put("gui_change_skin", "Mudar Skin (.png)");
        PT.put("gui_body_slim", "Corpo: Slim (3px)");
        PT.put("gui_body_def", "Corpo: Default (4px)");
        PT.put("gui_back", "Voltar");
        PT.put("gui_inv_title", "Inventario do Seguidor");
        PT.put("gui_no_follower", "Nenhum seguidor contratado por perto.");

        JA.put("item_invocador", "Follower Summoner (5)");
        JA.put("entity_seguidor", "Follower");
        JA.put("key_category", "Seguidor Pro AI");
        JA.put("key_menu", "Follower Menu");
        JA.put("gui_hire_title", "Hire follower?");
        JA.put("gui_hire", "Hire");
        JA.put("gui_no", "No");
        JA.put("gui_inv", "1. Inventory");
        JA.put("gui_mine", "2. Mine (100x100)");
        JA.put("gui_home", "3. Set Home");
        JA.put("gui_chop", "4. Chop Trees");
        JA.put("gui_edit", "5. Edit (Name / Skin)");
        JA.put("gui_name", "Name:");
        JA.put("gui_save_name", "Save");
        JA.put("gui_change_skin", "Skin (.png)");
        JA.put("gui_body_slim", "Body: Slim (3px)");
        JA.put("gui_body_def", "Body: Default (4px)");
        JA.put("gui_back", "Back");
        JA.put("gui_inv_title", "Follower Inventory");
        JA.put("gui_no_follower", "No follower nearby.");
    }

    public static String tr(String key) {
        String lang = "es";
        try {
            if (FMLCommonHandler.instance().getSide().isClient()) {
                Minecraft mc = Minecraft.getMinecraft();
                if (mc != null && mc.gameSettings != null && mc.gameSettings.language != null) {
                    lang = mc.gameSettings.language.toLowerCase();
                }
            }
        } catch (Throwable ignored) {}

        Map<String, String> map = ES;
        if (lang.startsWith("en")) map = EN;
        else if (lang.startsWith("pt")) map = PT;
        else if (lang.startsWith("ja")) map = JA;

        return map.getOrDefault(key, ES.getOrDefault(key, key));
    }

    public static String msg(String lang, String key, Object... args) {
        String l = (lang == null) ? "es" : lang.toLowerCase();
        String base;
        if (l.startsWith("en")) {
            if ("no_pickaxe".equals(key)) base = "%s: I don't have a pickaxe.";
            else if ("no_axe".equals(key)) base = "%s: I don't have an axe.";
            else if ("no_suitable_pickaxe".equals(key)) base = "%s: I don't have a strong enough pickaxe.";
            else if ("using_backpack".equals(key)) base = "%s: Inventory full, storing items in backpack.";
            else if ("backpacks_full".equals(key)) base = "%s: Inventory and backpacks are completely full.";
            else if ("gave_food".equals(key)) base = "%s: Here is some food so you don't go hungry.";
            else if ("pet_hurt_no_food".equals(key)) base = "%s: Your pet %s is hurt and I have nothing to heal it.";
            else if ("pet_healed".equals(key)) base = "%s: I healed your pet %s.";
            else if ("tamed_wolf".equals(key)) base = "%s: I tamed a wolf to protect me.";
            else if ("fallen".equals(key)) base = "%s has fallen and is recovering health progressively.";
            else if ("recovered".equals(key)) base = "%s has fully recovered.";
            else if ("level_up".equals(key)) base = "%s leveled up to level %s.";
            else if ("not_yours".equals(key)) base = "This follower belongs to another player.";
            else base = "%s";
        } else if (l.startsWith("pt")) {
            if ("no_pickaxe".equals(key)) base = "%s: Nao tenho picareta.";
            else if ("no_axe".equals(key)) base = "%s: Nao tenho machado.";
            else if ("no_suitable_pickaxe".equals(key)) base = "%s: Nao tenho picareta forte o suficiente.";
            else if ("using_backpack".equals(key)) base = "%s: Inventario cheio, guardando itens na mochila.";
            else if ("backpacks_full".equals(key)) base = "%s: Inventario e mochilas estao cheios.";
            else if ("gave_food".equals(key)) base = "%s: Aqui esta comida para voce.";
            else if ("pet_hurt_no_food".equals(key)) base = "%s: Seu pet %s esta ferido e nao tenho como curar.";
            else if ("pet_healed".equals(key)) base = "%s: Curei seu pet %s.";
            else if ("tamed_wolf".equals(key)) base = "%s: Domei um lobo para me proteger.";
            else if ("fallen".equals(key)) base = "%s caiu e esta recuperando vida aos poucos.";
            else if ("recovered".equals(key)) base = "%s se recuperou totalmente.";
            else if ("level_up".equals(key)) base = "%s subiu para o nivel %s.";
            else if ("not_yours".equals(key)) base = "Este seguidor pertence a outro jogador.";
            else base = "%s";
        } else {
            if ("no_pickaxe".equals(key)) base = "%s: No tengo pico.";
            else if ("no_axe".equals(key)) base = "%s: No tengo hacha.";
            else if ("no_suitable_pickaxe".equals(key)) base = "%s: No tengo un pico adecuado para este bloque.";
            else if ("using_backpack".equals(key)) base = "%s: Inventario lleno, guardando objetos en la mochila.";
            else if ("backpacks_full".equals(key)) base = "%s: Inventario y mochilas estan llenos.";
            else if ("gave_food".equals(key)) base = "%s: Toma comida para que no tengas hambre.";
            else if ("pet_hurt_no_food".equals(key)) base = "%s: Tu mascota %s esta herida y no tengo con que curarla.";
            else if ("pet_healed".equals(key)) base = "%s: Cure a tu mascota %s.";
            else if ("tamed_wolf".equals(key)) base = "%s: Domestique un lobo para que me proteja.";
            else if ("fallen".equals(key)) base = "%s ha caido y se esta regenerando progresivamente.";
            else if ("recovered".equals(key)) base = "%s se ha regenerado por completo.";
            else if ("level_up".equals(key)) base = "%s subio al nivel %s.";
            else if ("not_yours".equals(key)) base = "Este seguidor pertenece a otro jugador.";
            else base = "%s";
        }
        return String.format(base, args);
    }
}
