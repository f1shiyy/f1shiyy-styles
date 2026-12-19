package de.f1shiyy.styles;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Liest den resourcepacks-Ordner aus. */
final class Packs {
    static final String OUTPUT = "f1shiyy_styles";

    static List<PackInfo> scan(Path dir) {
        List<PackInfo> out = new ArrayList<>();
        if (!Files.isDirectory(dir)) return out;
        try (Stream<Path> s = Files.list(dir)) {
            for (Path p : (Iterable<Path>) s::iterator) {
                String name = p.getFileName().toString();
                if (name.equals(OUTPUT)) continue; // unsere eigene Fusion nicht als Quelle
                try {
                    if (Files.isDirectory(p)) {
                        Path root = p.resolve(PackInfo.ROOT);
                        if (!Files.isDirectory(root)) continue;
                        PackInfo info = new PackInfo(name, p, false);
                        try (Stream<Path> w = Files.walk(root)) {
                            w.filter(Files::isRegularFile).forEach(f ->
                                    info.files.add(root.relativize(f).toString().replace('\\', '/')));
                        }
                        out.add(info);
                    } else if (name.toLowerCase().endsWith(".zip")) {
                        PackInfo info = new PackInfo(name, p, true);
                        try (ZipFile z = new ZipFile(p.toFile())) {
                            Enumeration<? extends ZipEntry> en = z.entries();
                            while (en.hasMoreElements()) {
                                ZipEntry e = en.nextElement();
                                String n = e.getName();
                                if (!e.isDirectory() && n.startsWith(PackInfo.ROOT))
                                    info.files.add(n.substring(PackInfo.ROOT.length()));
                            }
                        }
                        if (!info.files.isEmpty()) out.add(info);
                    }
                } catch (IOException ignored) { /* kaputtes Pack überspringen */ }
            }
        } catch (IOException ignored) { }
        out.sort(Comparator.comparing(i -> i.id.toLowerCase()));
        return out;
    }
}
