package com.seguidorpro.mod.compat;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.FMLCommonHandler;

public class LangHelper {

    public static String getLangCode() {
        try {
            if (FMLCommonHandler.instance().getSide().isClient()) {
                return net.minecraft.client.Minecraft.getMinecraft().getLanguageManager().getCurrentLanguage().getLanguageCode().toLowerCase();
            }
        } catch (Throwable ignored) {}
        return "es_es";
    }

    public static String tr(String key, Object... args) {
        String lang = getLangCode();
        String template = getTemplate(lang, key);
        if (args != null && args.length > 0) {
            try {
                return String.format(template, args);
            } catch (Exception e) {
                return template;
            }
        }
        return template;
    }

    public static void send(EntityPlayer player, String key, Object... args) {
        if (player != null && !player.world.isRemote) {
            player.sendMessage(new TextComponentString(tr(key, args)));
        }
    }

    private static String getTemplate(String lang, String key) {
        boolean isEn = lang.startsWith("en");
        boolean isPt = lang.startsWith("pt");
        boolean isJa = lang.startsWith("ja");

        if (key.equals("private")) {
            if (isEn) return "This follower belongs to another player.";
            if (isPt) return "Este seguidor pertence a outro jogador.";
            if (isJa) return "Kono follower wa hoka no player no mono desu.";
            return "Este seguidor pertenece a otro jugador.";
        }
        if (key.equals("mode_follow")) {
            if (isEn) return "%s: Following you";
            if (isPt) return "%s: Seguindo voce";
            if (isJa) return "%s: Tsuiju mode";
            return "%s: Seguirte";
        }
        if (key.equals("mode_stay")) {
            if (isEn) return "%s: Staying still";
            if (isPt) return "%s: Parado";
            if (isJa) return "%s: Taiki mode";
            return "%s: Quieto";
        }
        if (key.equals("mode_patrol")) {
            if (isEn) return "%s: Patrolling";
            if (isPt) return "%s: Patrulhando";
            if (isJa) return "%s: Junkai mode";
            return "%s: Patrullar";
        }
        if (key.equals("no_pickaxe")) {
            if (isEn) return "%s: I don't have a pickaxe.";
            if (isPt) return "%s: Nao tenho picareta.";
            if (isJa) return "%s: Tsuruhashi wo motte imasen.";
            return "%s: No tengo pico.";
        }
        if (key.equals("no_axe")) {
            if (isEn) return "%s: I don't have an axe.";
            if (isPt) return "%s: Nao tenho machado.";
            if (isJa) return "%s: Ono wo motte imasen.";
            return "%s: No tengo hacha.";
        }
        if (key.equals("mining_start")) {
            if (isEn) return "%s: Scanning nearby ores and within 100x100...";
            if (isPt) return "%s: Escaneando minerios proximos e em 100x100...";
            if (isJa) return "%s: 100x100 hani no koseki wo scan chu...";
            return "%s: Escaneando minerales cercanos y en 100x100...";
        }
        if (key.equals("mining_done")) {
            if (isEn) return "%s: No more ores found within 100x100.";
            if (isPt) return "%s: Nao encontrei mais minerios no alcance 100x100.";
            if (isJa) return "%s: 100x100 hani ni koseki ga mitsukarimasen deshita.";
            return "%s: No encontre mas minerales en el rango 100x100.";
        }
        if (key.equals("chopping_start")) {
            if (isEn) return "%s: Looking for trees to chop from the base...";
            if (isPt) return "%s: Procurando arvores para cortar pela base...";
            if (isJa) return "%s: Nemoto kara bassai suru ki wo sagashite imasu...";
            return "%s: Buscando arboles para talar desde el tronco de abajo...";
        }
        if (key.equals("chopping_done")) {
            if (isEn) return "%s: No more nearby trees found.";
            if (isPt) return "%s: Nao encontrei mais arvores proximas.";
            if (isJa) return "%s: Chikaku ni ki ga mitsukarimasen deshita.";
            return "%s: No encontre mas arboles cercanos.";
        }
        if (key.equals("home_set")) {
            if (isEn) return "%s: Home set at bed (%d, %d, %d).";
            if (isPt) return "%s: Casa definida na cama (%d, %d, %d).";
            if (isJa) return "%s: Bed (%d, %d, %d) wo jitaku ni settei shimashita.";
            return "%s: Hogar asignado en la cama (%d, %d, %d).";
        }
        if (key.equals("home_not_found")) {
            if (isEn) return "%s: I couldn't find any free bed inside a room with a door.";
            if (isPt) return "%s: Nao encontrei nenhuma cama livre dentro de um quarto com porta.";
            if (isJa) return "%s: Door no aru heya ni aiteiru bed ga mitsukarimasen deshita.";
            return "%s: No encontre ninguna cama libre dentro de una habitacion con puerta.";
        }
        if (key.equals("level_up")) {
            if (isEn) return "%s leveled up to level %d.";
            if (isPt) return "%s subiu para o nivel %d.";
            if (isJa) return "%s ga level %d ni agarimashita.";
            return "%s subio al nivel %d.";
        }
        if (key.equals("low_hp")) {
            if (isEn) return "%s reached 1 HP and is regenerating progressively.";
            if (isPt) return "%s chegou a 1 de vida e esta se regenerando progressivamente.";
            if (isJa) return "%s no tairyoku ga 1 ni nari, jojoni kaifuku shite imasu.";
            return "%s llego a 1 de vida y se esta regenerando progresivamente.";
        }
        if (key.equals("full_hp")) {
            if (isEn) return "%s has finished regenerating all health.";
            if (isPt) return "%s terminou de regenerar toda a sua vida.";
            if (isJa) return "%s no tairyoku ga kanzen ni kaifuku shimashita.";
            return "%s ha terminado de regenerar toda su vida.";
        }
        if (key.equals("no_food_sleep")) {
            if (isEn) return "%s: I have no food, going to sleep to heal.";
            if (isPt) return "%s: Nao tenho comida, vou dormir para me curar.";
            if (isJa) return "%s: Shokuryo ga nai tame, nete kaifuku shimasu.";
            return "%s: No tengo comida, me voy a dormir para curarme.";
        }
        if (key.equals("using_backpack")) {
            if (isEn) return "%s: My inventory is full, storing items in a Useful Backpack.";
            if (isPt) return "%s: Meu inventario encheu, guardando itens na mochila.";
            if (isJa) return "%s: Inventory ga ippai no tame, backpack ni shuno shimasu.";
            return "%s: Mi inventario se lleno, guardando cosas en una mochila de Useful Backpacks.";
        }
        if (key.equals("all_full")) {
            if (isEn) return "%s: My inventory and all backpacks are completely full!";
            if (isPt) return "%s: Meu inventario e todas as mochilas estao completamente cheios!";
            if (isJa) return "%s: Inventory to subete no backpack ga ippai desu!";
            return "%s: Mi inventario y todas las mochilas estan completamente llenos!";
        }
        if (key.equals("give_food")) {
            if (isEn) return "%s: You look hungry! Here, take some food.";
            if (isPt) return "%s: Voce esta com fome! Pegue um pouco de comida.";
            if (isJa) return "%s: Onaka ga sukimashita ka? Tabemono wo douzo.";
            return "%s: Tienes hambre! Toma un poco de comida.";
        }
        if (key.equals("bp_contents")) {
            if (isEn) return "Backpack contents:";
            if (isPt) return "Conteudo da mochila:";
            if (isJa) return "Backpack nakami:";
            return "Contenido de la mochila:";
        }
        if (key.equals("bp_empty")) {
            if (isEn) return "Empty backpack";
            if (isPt) return "Mochila vazia";
            if (isJa) return "Kara no backpack";
            return "Mochila vacia";
        }
        return key;
    }
}
