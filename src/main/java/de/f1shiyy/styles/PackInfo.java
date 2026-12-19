package de.f1shiyy.styles;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Ein installiertes Texture Pack (Ordner oder .zip) und seine Dateien unter assets/minecraft/textures/. */
final class PackInfo {
    static final String ROOT = "assets/minecraft/textures/";

    final String id;
    final Path path;
    final boolean zip;
    final Set<String> files = new HashSet<>();

    PackInfo(String id, Path path, boolean zip) {
        this.id = id;
        this.path = path;
        this.zip = zip;
    }

    boolean has(String tex) { return files.contains(tex); }

    byte[] read(String tex) throws IOException {
        String full = ROOT + tex;
        if (zip) {
            try (ZipFile z = new ZipFile(path.toFile())) {
                ZipEntry e = z.getEntry(full);
                if (e == null) throw new IOException("fehlt: " + full);
                try (InputStream in = z.getInputStream(e)) { return in.readAllBytes(); }
            }
        }
        return Files.readAllBytes(path.resolve(full));
    }
}
