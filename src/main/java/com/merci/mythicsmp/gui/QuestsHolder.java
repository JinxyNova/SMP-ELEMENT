package com.merci.mythicsmp.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.HashMap;
import java.util.Map;

public class QuestsHolder implements InventoryHolder {

    public static final int[] DAILY_SLOTS = {10, 11, 12};
    public static final int[] WEEKLY_SLOTS = {19, 20};
    public static final int STORY_SLOT = 31;

    private Inventory inventory;
    private final Map<Integer, SlotRef> slotRefs = new HashMap<>();

    public enum SlotKind { DAILY, WEEKLY, STORY }

    public record SlotRef(SlotKind kind, String questId) {}

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public void mapSlot(int slot, SlotKind kind, String questId) {
        slotRefs.put(slot, new SlotRef(kind, questId));
    }

    public SlotRef getSlotRef(int slot) {
        return slotRefs.get(slot);
    }

    public void clearMapping() {
        slotRefs.clear();
    }
}
