package com.merci.mythicsmp.story;

import com.merci.mythicsmp.quests.QuestType;

/**
 * @param rewardItemId id d'objet mythique offert à la réclamation (null si pas de récompense objet)
 * @param finalChapter vrai uniquement pour le tout dernier chapitre, pour le message de fin d'histoire
 */
public record StoryChapter(int order, String id, String title, String description,
                            QuestType type, int targetAmount, String rewardItemId, boolean finalChapter) {
}
