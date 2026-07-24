package com.merci.mythicsmp.systems.boss;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityDeathEvent;

import java.util.List;

/** Émis quand le Roi Déchu est vaincu, avec la liste des joueurs ayant participé au combat. */
public class BossDefeatedEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final List<Player> participants;
    private final EntityDeathEvent source;

    public BossDefeatedEvent(List<Player> participants, EntityDeathEvent source) {
        this.participants = participants;
        this.source = source;
    }

    public List<Player> getParticipants() {
        return participants;
    }

    public EntityDeathEvent getSource() {
        return source;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
