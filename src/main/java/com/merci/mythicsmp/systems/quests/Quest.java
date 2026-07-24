package com.merci.mythicsmp.systems.quests;

/** Une quête journalière : type, objectif, progression et statut de réclamation. */
public class Quest {

    private final QuestType type;
    private final int target;
    private final double reward;
    private int progress;
    private boolean claimed;

    public Quest(QuestType type, int target, double reward) {
        this.type = type;
        this.target = target;
        this.reward = reward;
    }

    public QuestType getType() {
        return type;
    }

    public int getTarget() {
        return target;
    }

    public double getReward() {
        return reward;
    }

    public int getProgress() {
        return progress;
    }

    public boolean isClaimed() {
        return claimed;
    }

    public boolean isComplete() {
        return progress >= target;
    }

    public void addProgress(int amount) {
        if (isComplete()) return;
        progress = Math.min(target, progress + amount);
    }

    public void markClaimed() {
        claimed = true;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public void setClaimed(boolean claimed) {
        this.claimed = claimed;
    }
}
