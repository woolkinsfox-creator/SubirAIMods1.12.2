package com.seguidorpro.mod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.HashMap;
import java.util.Map;

public class LangHelper {

    private static final Map<String, String> ES = new HashMap<String, String>();
    private static final Map<String, String> EN = new HashMap<String, String>();
    private static final Map<String, String> PT = new HashMap<String, String>();
    private static final Map<String, String> JA = new HashMap<String, String>();

    static {
        ES.put("item_invocador", "Invocador de Seguidor (5 Usos)");
        ES.put("gui_hire_title", "¿Contratar este seguidor?");
        ES.put("gui_hire_yes", "Contratar");
        ES.put("gui_hire_no", "No");
        ES.put("not_yours", "%s: Este seguidor pertenece a otro jugador.");
        ES.put("mode_follow", "%s: Seguirte");
        ES.put("mode_stay", "%s: Quieto");
        ES.put("mode_patrol", "%s: Patrullar");
        ES.put("ko", "%s ha caido y se esta regenerando...");
        ES.put("recovered", "%s se ha recuperado por completo.");
        ES.put("give_food", "%s: Toma algo de comida.");
        ES.put("no_food_sleep", "%s: No tengo comida, voy a dormir para curarme.");
        ES.put("no_pickaxe", "%s: No tengo pico.");
        ES.put("mining_start", "%s: Escaneando minerales en 100x100...");
        ES.put("mining_done", "%s: No encontre mas minerales en el rango.");
        ES.put("no_axe", "%s: No tengo hacha.");
        ES.put("chopping_start", "%s: Buscando arboles para talar...");
        ES.put("no_more_trees", "%s: No encontre mas arboles cercanos.");
        ES.put("using_backpack", "%s: Inventario lleno, guardando en mochila.");
        ES.put("all_backpacks_full", "%s: Todas mis mochilas estan llenas.");
        ES.put("all_full", "%s: Tengo el inventario y mochilas llenos.");
        ES.put("home_set", "%s: Hogar asignado en la cama.");
        ES.put("no_home", "%s: No encontre ninguna cama libre dentro de una habitacion con puerta.");
        ES.put("level_up", "%s subio al nivel %s.");
        ES.put("tamed_wolf", "%s ha domesticado un lobo guardian.");

        EN.put("item_invocador", "Follower Summoner (5 Uses)");
        EN.put("gui_hire_title", "Hire this follower?");
        EN.put("gui_hire_yes", "Hire");
        EN.put("gui_hire_no", "No");
        EN.put("not_yours", "%s: This follower belongs to another player.");
        EN.put("mode_follow", "%s: Following you");
        EN.put("mode_stay", "%s: Staying put");
        EN.put("mode_patrol", "%s: Patrolling");
        EN.put("ko", "%s has fallen and is regenerating...");
        EN.put("recovered", "%s has fully recovered.");
        EN.put("give_food", "%s: Here, take some food.");
        EN.put("no_food_sleep", "%s: I have no food, going to sleep to heal.");
        EN.put("no_pickaxe", "%s: I have no pickaxe.");
        EN.put("mining_start", "%s: Scanning ores in 100x100...");
        EN.put("mining_done", "%s: No more ores found in range.");
        EN.put("no_axe", "%s: I have no axe.");
        EN.put("chopping_start", "%s: Looking for trees to chop...");
        EN.put("no_more_trees", "%s: No more trees found nearby.");
        EN.put("using_backpack", "%s: Inventory full, storing in backpack.");
        EN.put("all_backpacks_full", "%s: All my backpacks are full.");
        EN.put("all_full", "%s: My inventory and backpacks are full.");
        EN.put("home_set", "%s: Home set at the bed.");
        EN.put("no_home", "%s: No free bed found inside a closed room.");
        EN.put("level_up", "%s reached level %s.");
        EN.put("tamed_wolf", "%s tamed a guard wolf.");

        PT.put("item_invocador", "Invocador de Seguidor (5 Usos)");
        PT.put("gui_hire_title", "Contratar este seguidor?");
        PT.put("gui_hire_yes", "Contratar");
        PT.put("gui_hire_no", "Nao");
        PT.put("not_yours", "%s: Este seguidor pertence a outro jogador.");
        PT.put("mode_follow", "%s: Seguindo voce");
        PT.put("mode_stay", "%s: Parado");
        PT.put("mode_patrol", "%s: Patrulhando");
        PT.put("ko", "%s caiu e esta se regenerando...");
        PT.put("recovered", "%s se recuperou completamente.");
        PT.put("give_food", "%s: Pegue um pouco de comida.");
        PT.put("no_food_sleep", "%s: Sem comida, vou dormir para me curar.");
        PT.put("no_pickaxe", "%s: Nao tenho picareta.");
        PT.put("mining_start", "%s: Procurando minerios em 100x100...");
        PT.put("mining_done", "%s: Nao encontrei mais minerios.");
        PT.put("no_axe", "%s: Nao tenho machado.");
        PT.put("chopping_start", "%s: Procurando arvores para cortar...");
        PT.put("no_more_trees", "%s: Nao encontrei mais arvores.");
        PT.put("using_backpack", "%s: Inventario cheio, guardando na mochila.");
        PT.put("all_backpacks_full", "%s: Todas as mochilas estao cheias.");
        PT.put("all_full", "%s: Inventario e mochilas cheios.");
        PT.put("home_set", "%s: Casa definida na cama.");
        PT.put("no_home", "%s: Nenhuma cama livre encontrada.");
        PT.put("level_up", "%s subiu para o nivel %s.");
        PT.put("tamed_wolf", "%s domesticou um lobo guardiao.");

        JA.put("item_invocador", "フォロワー召喚器 (5回使用)");
        JA.put("gui_hire_title", "このフォロワーを雇いますか？");
        JA.put("gui_hire_yes", "雇う");
        JA.put("gui_hire_no", "いいえ");
        JA.put("not_yours", "%s: このフォロワーは他のプレイヤーのものです。");
        JA.put("mode_follow", "%s: 追従モード");
        JA.put("mode_stay", "%s: 待機モード");
        JA.put("mode_patrol", "%s: 巡回モード");
        JA.put("ko", "%s は倒れ、回復中です...");
        JA.put("recovered", "%s は完全に回復しました。");
        JA.put("give_food", "%s: 食べ物をどうぞ。");
        JA.put("no_food_sleep", "%s: 食料がないため寝て回復します。");
        JA.put("no_pickaxe", "%s: ツルハシがありません。");
        JA.put("mining_start", "%s: 100x100範囲の鉱石を探索中...");
        JA.put("mining_done", "%s: 範囲内に鉱石が見つかりませんでした。");
        JA.put("no_axe", "%s: 斧がありません。");
        JA.put("chopping_start", "%s: 伐採する木を探しています...");
        JA.put("no_more_trees", "%s: 近くに木が見つかりませんでした。");
        JA.put("using_backpack", "%s: インベントリ満杯、バックパックに収納します。");
        JA.put("all_backpacks_full", "%s: すべてのバックパックがいっぱいです。");
        JA.put("all_full", "%s: インベントリとバックパックがいっぱいです。");
        JA.put("home_set", "%s: ベッドを自宅に設定しました。");
        JA.put("no_home", "%s: ドア付きの部屋に空きベッドが見つかりません。");
        JA.put("level_up", "%s はレベル %s に上がりました。");
        JA.put("tamed_wolf", "%s は番犬を手なずけました。");
    }

    public static String getLang(EntityPlayer player) {
        return "es";
    }

    @SideOnly(Side.CLIENT)
    public static String tr(String key, Object... args) {
        String code = "es";
        try {
            if (Minecraft.getMinecraft().gameSettings != null && Minecraft.getMinecraft().gameSettings.language != null) {
                code = Minecraft.getMinecraft().gameSettings.language.toLowerCase();
            }
        } catch (Throwable ignored) {}
        return msg(code, key, args);
    }

    public static String msg(String langCode, String key, Object... args) {
        Map<String, String> map = ES;
        if (langCode != null) {
            String l = langCode.toLowerCase();
            if (l.startsWith("en")) map = EN;
            else if (l.startsWith("pt")) map = PT;
            else if (l.startsWith("ja")) map = JA;
        }
        String raw = map.containsKey(key) ? map.get(key) : (ES.containsKey(key) ? ES.get(key) : key);
        try {
            return args != null && args.length > 0 ? String.format(raw, args) : raw;
        } catch (Exception e) {
            return raw;
        }
    }
}
