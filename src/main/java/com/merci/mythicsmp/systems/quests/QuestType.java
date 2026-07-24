package com.merci.mythicsmp.systems.quests;

/** Type de quête journalière, avec la fourchette d'objectif tirée au sort. */
public enum QuestType {
    TUER_MONSTRES("Tuer des monstres", 20, 40),
    MINER("Miner des blocs", 40, 80),
    PECHER("Attraper des poissons", 5, 12),
    VAINCRE_BOSS("Vaincre le Roi Déchu", 1, 1);

    private final String label;
    private final int minTarget;
    private final int maxTarget;

    QuestType(String label, int minTarget, int maxTarget) {
        this.label = label;
        this.minTarget = minTarget;
        this.maxTarget = maxTarget;
    }

    public String getLabel() {
        return label;
    }

    public int getMinTarget() {
        return minTarget;
    }

    public int getMaxTarget() {
        return maxTarget;
    }
}
