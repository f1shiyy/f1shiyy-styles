package de.f1shiyy.styles;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;

/** Eine Gruppe von Texturen, die zusammen von einem Pack kommen (z. B. "Crystals"). */
record Category(String id, String name, List<String> paths) {

    private static Category c(String id, String name, String... p) {
        return new Category(id, name, List.of(p));
    }

    static final List<Category> PRESETS = List.of(
        c("crystals", "Crystals", "item/end_crystal.png", "entity/end_crystal/end_crystal.png",
            "entity/end_crystal/end_crystal_beam.png"),
        c("pearls", "Pearls", "item/ender_pearl.png"),
        c("totems", "Totems", "item/totem_of_undying.png"),
        c("gapples", "Gapples", "item/golden_apple.png", "item/enchanted_golden_apple.png"),
        c("xp", "XP-Flaschen", "item/experience_bottle.png"),
        c("obsidian", "Obsidian", "block/obsidian.png"),
        c("anchors", "Anchors", "block/respawn_anchor_top.png", "block/respawn_anchor_top_off.png",
            "block/respawn_anchor_bottom.png", "block/respawn_anchor_side0.png", "block/respawn_anchor_side1.png",
            "block/respawn_anchor_side2.png", "block/respawn_anchor_side3.png", "block/respawn_anchor_side4.png"),
        c("glowstone", "Glowstone", "block/glowstone.png"),
        c("cobwebs", "Cobwebs", "block/cobweb.png"),
        c("n_sword", "Netherite-Schwert", "item/netherite_sword.png"),
        c("d_sword", "Diamant-Schwert", "item/diamond_sword.png"),
        c("n_axe", "Netherite-Axt", "item/netherite_axe.png"),
        c("d_axe", "Diamant-Axt", "item/diamond_axe.png"),
        c("n_pick", "Netherite-Spitzhacke", "item/netherite_pickaxe.png"),
        c("d_pick", "Diamant-Spitzhacke", "item/diamond_pickaxe.png"),
        c("maces", "Maces", "item/mace.png"),
        c("wind", "Wind Charges", "item/wind_charge.png"),
        c("shields", "Schilde", "entity/shield/shield_base.png", "entity/shield/shield_base_nopattern.png"),
        c("elytra", "Elytren", "item/elytra.png", "entity/equipment/wings/elytra.png"),
        c("n_armor", "Netherite-Rüstung", "item/netherite_chestplate.png", "item/netherite_helmet.png",
            "item/netherite_leggings.png", "item/netherite_boots.png",
            "entity/equipment/humanoid/netherite.png", "entity/equipment/humanoid_leggings/netherite.png"),
        c("d_armor", "Diamant-Rüstung", "item/diamond_chestplate.png", "item/diamond_helmet.png",
            "item/diamond_leggings.png", "item/diamond_boots.png",
            "entity/equipment/humanoid/diamond.png", "entity/equipment/humanoid_leggings/diamond.png")
    );

    /** Presets (nur wenn mind. ein Pack sie hat) + jede weitere item/- und block/-Textur einzeln. */
    static List<Category> catalog(List<PackInfo> packs) {
        List<Category> out = new ArrayList<>();
        Set<String> covered = new java.util.HashSet<>();
        for (Category c : PRESETS) {
            covered.addAll(c.paths());
            if (packs.stream().anyMatch(p -> c.paths().stream().anyMatch(p::has))) out.add(c);
        }
        TreeMap<String, Category> auto = new TreeMap<>();
        for (PackInfo p : packs) {
            for (String f : p.files) {
                boolean item = f.startsWith("item/"), block = f.startsWith("block/");
                if ((!item && !block) || !f.endsWith(".png") || covered.contains(f)) continue;
                if (f.indexOf('/', f.indexOf('/') + 1) >= 0) continue; // keine Unterordner
                String base = f.substring(f.indexOf('/') + 1, f.length() - 4).replace('_', ' ');
                String name = (block ? "Block: " : "") + Character.toUpperCase(base.charAt(0)) + base.substring(1);
                auto.putIfAbsent(name.toLowerCase(), new Category("auto:" + f, name, List.of(f)));
            }
        }
        out.addAll(auto.values());
        return out;
    }
}
