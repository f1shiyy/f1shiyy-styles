package de.f1shiyy.styles;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Speichert, aus welchem Pack welche Kategorie kommt (config/f1shiyy_styles.properties). */
final class StyleConfig {
    private final Properties props = new Properties();
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("f1shiyy_styles.properties");

    StyleConfig() {
        if (Files.exists(file)) {
            try (InputStream in = Files.newInputStream(file)) { props.load(in); } catch (IOException ignored) { }
        }
    }

    String get(String categoryId) { return props.getProperty("sel." + categoryId); }

    void set(String categoryId, String packId) {
        if (packId == null) props.remove("sel." + categoryId);
        else props.setProperty("sel." + categoryId, packId);
        save();
    }

    void clear() { props.clear(); save(); }

    int count() {
        int n = 0;
        for (Object k : props.keySet()) if (k.toString().startsWith("sel.")) n++;
        return n;
    }

    private void save() {
        try (OutputStream out = Files.newOutputStream(file)) { props.store(out, "f1shiyy styles"); }
        catch (IOException ignored) { }
    }
}
