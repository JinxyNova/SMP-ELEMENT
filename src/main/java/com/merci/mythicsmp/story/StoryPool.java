package com.merci.mythicsmp.story;

import com.merci.mythicsmp.items.mythic.ElementalGemItem;
import com.merci.mythicsmp.items.mythic.PhoenixHeartItem;
import com.merci.mythicsmp.quests.QuestType;

import java.util.List;

/**
 * "L'Héritage du Gardien Écarlate" : le royaume qui a créé les gemmes, les
 * épées élémentaires et la forge est tombé lors d'un Cataclysme ; le
 * Gardien Écarlate en est le dernier protecteur, corrompu. Chaque chapitre
 * fait rejouer un système déjà existant du plugin plutôt que d'inventer de
 * nouvelles mécaniques.
 */
public final class StoryPool {

    private StoryPool() {}

    public static final List<StoryChapter> CHAPTERS = List.of(
            new StoryChapter(1, "chapitre_1_cataclysme",
                    "Les Cendres du Cataclysme",
                    "Les monstres nés du Cataclysme rôdent partout. Élimine 10 créatures.",
                    QuestType.TUER_MOBS, 10, null, false),

            new StoryChapter(2, "chapitre_2_flamme",
                    "L'Étincelle Retrouvée",
                    "Achève un ennemi avec une arme mythique pour raviver une étincelle du royaume déchu.",
                    QuestType.ACHEVER_ARME_MYTHIQUE, 1, ElementalGemItem.ID_FEU, false),

            new StoryChapter(3, "chapitre_3_forge",
                    "La Forge Muette",
                    "Réveille la Forge Mythique en y réussissant une amélioration.",
                    QuestType.AMELIORER_A_LA_FORGE, 1, null, false),

            new StoryChapter(4, "chapitre_4_fusion",
                    "Le Savoir des Artisans",
                    "Retrouve l'art perdu de la fusion en combinant une gemme élémentaire à une épée.",
                    QuestType.FUSIONNER_GEMME, 1, null, false),

            new StoryChapter(5, "chapitre_5_marche",
                    "Les Routes Marchandes",
                    "Fais revivre le commerce du royaume en vendant un objet au Marché Mythique.",
                    QuestType.VENDRE_AU_MARCHE, 1, null, false),

            new StoryChapter(6, "chapitre_6_gardien",
                    "Le Dernier Protecteur",
                    "Affronte et vaincs Le Gardien Écarlate pour libérer son âme corrompue.",
                    QuestType.VAINCRE_GARDIEN_ECARLATE, 1, PhoenixHeartItem.ID, true)
    );
}
