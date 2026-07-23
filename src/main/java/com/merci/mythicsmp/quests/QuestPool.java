package com.merci.mythicsmp.quests;

import org.bukkit.Material;

import java.util.List;

/**
 * Deux réserves séparées : QuestManager (via QuestTrack) tire 3 quêtes du
 * pool journalier chaque jour, et 2 du pool hebdomadaire chaque semaine.
 * Pour ajouter une quête : une ligne de plus dans la bonne liste.
 */
public final class QuestPool {

    private QuestPool() {}

    public static final List<QuestDefinition> DAILY = List.of(
            new QuestDefinition("j_tuer_10_mobs", QuestType.TUER_MOBS,
                    "Éliminer 10 monstres", 10, 40.0, null),
            new QuestDefinition("j_miner_15_fer", QuestType.MINER_BLOC,
                    "Miner 15 minerais de fer", 15, 30.0, Material.IRON_ORE),
            new QuestDefinition("j_degats_arme_mythique", QuestType.DEGATS_ARME_MYTHIQUE,
                    "Infliger 80 points de dégâts avec une arme mythique", 80, 45.0, null),
            new QuestDefinition("j_vendre_1_marche", QuestType.VENDRE_AU_MARCHE,
                    "Vendre 1 objet au Marché Mythique", 1, 25.0, null),
            new QuestDefinition("j_fusionner_1_gemme", QuestType.FUSIONNER_GEMME,
                    "Fusionner 1 gemme élémentaire", 1, 35.0, null)
    );

    public static final List<QuestDefinition> WEEKLY = List.of(
            new QuestDefinition("h_tuer_60_mobs", QuestType.TUER_MOBS,
                    "Éliminer 60 monstres", 60, 200.0, null),
            new QuestDefinition("h_miner_40_diamant", QuestType.MINER_BLOC,
                    "Miner 40 minerais de diamant", 40, 300.0, Material.DIAMOND_ORE),
            new QuestDefinition("h_degats_arme_mythique", QuestType.DEGATS_ARME_MYTHIQUE,
                    "Infliger 500 points de dégâts avec une arme mythique", 500, 250.0, null),
            new QuestDefinition("h_ameliorer_3_forge", QuestType.AMELIORER_A_LA_FORGE,
                    "Réussir 3 améliorations à la Forge Mythique", 3, 280.0, null),
            new QuestDefinition("h_vendre_5_marche", QuestType.VENDRE_AU_MARCHE,
                    "Vendre 5 objets au Marché Mythique", 5, 220.0, null)
    );
}
