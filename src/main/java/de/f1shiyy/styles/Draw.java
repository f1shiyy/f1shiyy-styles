package de.f1shiyy.styles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;

/**
 * Alle Zeichen-Aufrufe der Mod an EINER Stelle.
 * Falls 26.2 die GUI-API nochmal umbenennt, muss nur diese Datei angepasst werden.
 */
final class Draw {
    static void fill(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int color) {
        g.fill(x1, y1, x2, y2, color);
    }

    static void box(GuiGraphicsExtractor g, int x, int y, int w, int h, int border, int bg) {
        g.fill(x, y, x + w, y + h, border);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, bg);
    }

    static void text(GuiGraphicsExtractor g, String s, int x, int y, int color) {
        g.text(Minecraft.getInstance().font, s, x, y, color);
    }

    static int width(String s) { return Minecraft.getInstance().font.width(s); }

    static void image(GuiGraphicsExtractor g, Previews.Preview p, int x, int y, int size) {
        int side = Math.min(p.w(), p.h()); // bei Animationen nur das erste Bild
        g.blit(RenderPipelines.GUI_TEXTURED, p.id(), x, y, 0f, 0f, size, size, side, side, p.w(), p.h());
    }
}
