package de.f1shiyy.styles;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Erzeugt das Fusion-Pack "f1shiyy styles" als Ordner-Pack und aktiviert es. */
final class PackBuilder {
    // Falls Minecraft das Pack als "inkompatibel" markiert: hier die Format-Werte anpassen.
    static final int MIN_FORMAT = 82;
    static final int MAX_FORMAT = 999;
    static final String PACK_ID = "file/" + Packs.OUTPUT;

    static Path outDir() {
        return FabricLoader.getInstance().getGameDir().resolve("resourcepacks").resolve(Packs.OUTPUT);
    }

    static int build(List<PackInfo> packs, List<Category> cats, StyleConfig cfg) throws IOException {
        Path out = outDir();
        if (Files.exists(out)) {
            try (Stream<Path> w = Files.walk(out)) {
                for (Path p : (Iterable<Path>) w.sorted(Comparator.reverseOrder())::iterator) Files.delete(p);
            }
        }
        Files.createDirectories(out);
        Files.writeString(out.resolve("pack.mcmeta"),
            "{\"pack\":{\"description\":\"f1shiyy styles\",\"min_format\":" + MIN_FORMAT
                + ",\"max_format\":" + MAX_FORMAT + "}}", StandardCharsets.UTF_8);

        int written = 0;
        for (Category c : cats) {
            String packId = cfg.get(c.id());
            if (packId == null) continue;
            PackInfo src = packs.stream().filter(p -> p.id.equals(packId)).findFirst().orElse(null);
            if (src == null) continue;
            for (String path : c.paths()) {
                for (String f : List.of(path, path + ".mcmeta")) {
                    if (!src.has(f)) continue;
                    Path target = out.resolve(PackInfo.ROOT + f);
                    Files.createDirectories(target.getParent());
                    Files.write(target, src.read(f));
                    written++;
                }
            }
        }
        return written;
    }

    /** Pack-Liste neu laden, Fusion ganz oben aktivieren, Ressourcen neu laden. */
    static void activate() {
        Minecraft mc = Minecraft.getInstance();
        var repo = mc.getResourcePackRepository();
        repo.reload();
        List<String> sel = new ArrayList<>(repo.getSelectedIds());
        sel.remove(PACK_ID);
        sel.add(PACK_ID); // letzter Eintrag = höchste Priorität
        repo.setSelected(sel);
        mc.options.updateResourcePacks(repo);
        mc.reloadResourcePacks();
    }
}
