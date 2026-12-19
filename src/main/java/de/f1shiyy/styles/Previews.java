package de.f1shiyy.styles;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.Map;

/** Lädt Textur-Vorschauen aus den Packs als GUI-Texturen. */
final class Previews {
    record Preview(Identifier id, int w, int h) { }

    private static final Map<String, Preview> CACHE = new HashMap<>();
    private static int counter = 0;

    static Preview get(PackInfo pack, String path) {
        String key = pack.id + "|" + path;
        if (CACHE.containsKey(key)) return CACHE.get(key);
        Preview result = null;
        try (ByteArrayInputStream in = new ByteArrayInputStream(pack.read(path))) {
            NativeImage img = NativeImage.read(in);
            Identifier id = Identifier.fromNamespaceAndPath(F1shiyyStylesClient.MOD_ID, "preview/" + (counter++));
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "f1shiyy preview", img));
            result = new Preview(id, img.getWidth(), img.getHeight());
        } catch (Exception ignored) { }
        CACHE.put(key, result);
        return result;
    }

    static void clear() {
        for (Preview p : CACHE.values())
            if (p != null) Minecraft.getInstance().getTextureManager().release(p.id());
        CACHE.clear();
    }
}
