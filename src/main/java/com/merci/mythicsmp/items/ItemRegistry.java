package com.merci.mythicsmp.items;

import org.bukkit.Material;
import org.bukkit.plugin.Plugin;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Point d'entrée unique pour retrouver un objet mythique par son id.
 *
 * Version simplifiée : tous les objets utilisent GenericMythicItem (nom +
 * lore + rareté + PersistentDataContainer). Les comportements spécifiques
 * (effets au clic, au combat, etc.) se branchent séparément via des
 * Listener qui vérifient l'id de l'objet avec ItemIdentifier — voir par
 * exemple systems/boss/BossSummonListener pour le totem d'invocation.
 */
public class ItemRegistry {

    private final Plugin plugin;
    private final Map<String, MythicItem> items = new LinkedHashMap<>();

    public ItemRegistry(Plugin plugin) {
        this.plugin = plugin;

        // --- Combat corps-à-corps ---
        register(generic(Ids.MARTEAU_GUERRE, "Marteau de Guerre", ItemRarity.RARE, Material.MACE,
                List.of("Une arme lourde et brutale.")));
        register(generic(Ids.FAUX_MOISSON, "Faux de la Moisson", ItemRarity.RARE, Material.DIAMOND_HOE,
                List.of("Récolte les âmes autant que le blé.")));
        register(generic(Ids.HACHE_TONNERRE, "Hache Tonnerre", ItemRarity.EPIQUE, Material.NETHERITE_AXE,
                List.of("Gronde avant chaque coup.")));
        register(generic(Ids.DAGUE_POISON, "Dague du Poison", ItemRarity.RARE, Material.IRON_SWORD,
                List.of("Une lame trempée dans le venin.")));
        register(generic(Ids.BOUCLIER_MIROIR, "Bouclier Miroir", ItemRarity.EPIQUE, Material.SHIELD,
                List.of("Renvoie les coups à l'envoyeur.")));

        // --- Distance ---
        register(generic(Ids.ARC_VENT, "Arc du Vent", ItemRarity.EPIQUE, Material.BOW,
                List.of("Chaque flèche porte une bourrasque.")));

        // --- Utilitaires ---
        register(generic(Ids.ANCRE_TELEPORTATION, "Ancre de Téléportation", ItemRarity.RARE, Material.LODESTONE,
                List.of("Un point d'ancrage entre les mondes.")));
        register(generic(Ids.BOUSSOLE_TRESOR, "Boussole du Trésor", ItemRarity.RARE, Material.COMPASS,
                List.of("Elle frémit près des trésors.")));
        register(generic(Ids.GRAPPIN, "Grappin", ItemRarity.RARE, Material.FISHING_ROD,
                List.of("Accroche-toi où bon te semble.")));
        register(generic(Ids.FRAGMENT_ETOILE, "Fragment d'Étoile", ItemRarity.MYTHIQUE, Material.NETHER_STAR,
                List.of("Une esquille tombée du ciel.")));

        // --- Passifs / portés ---
        register(generic(Ids.COURONNE_ROI, "Couronne du Roi", ItemRarity.MYTHIQUE, Material.GOLDEN_HELMET,
                List.of("Portée jadis par le Roi Déchu.")));
        register(generic(Ids.ELYTRES_VENT, "Élytres du Vent", ItemRarity.LEGENDAIRE, Material.ELYTRA,
                List.of("Le vent ne leur refuse rien.")));

        // --- Objet clé du système Boss (voir systems/boss) ---
        register(generic(Ids.TOTEM_INVOCATION_ROI, "Totem du Roi Déchu", ItemRarity.MYTHIQUE, Material.WITHER_SKELETON_SKULL,
                List.of("Clic droit au sol : invoque le", "Roi Déchu à cet endroit.", "Se consume à l'usage.")));
    }

    private GenericMythicItem generic(String id, String name, ItemRarity rarity, Material material, List<String> lore) {
        return new GenericMythicItem(plugin, id, name, rarity, material, lore, true);
    }

    private void register(MythicItem item) {
        items.put(item.getId(), item);
    }

    public MythicItem get(String id) {
        return items.get(id);
    }

    public Map<String, MythicItem> all() {
        return items;
    }
}
