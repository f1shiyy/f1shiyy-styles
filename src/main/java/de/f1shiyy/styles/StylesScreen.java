package de.f1shiyy.styles;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Random;

/** Das f1shiyy-styles-Menü: links Kategorien, in der Mitte die Varianten aller Packs. */
final class StylesScreen extends Screen {
    private static final int SIDE = 150, HEAD = 24, FOOT = 30, ROW = 16;
    private static final int CELL = 52, GAP = 8, NAMEH = 12;

    // Farben (Gold-Seitenleiste, dunkelgrünes Panel wie im Video)
    private static final int C_PANEL = 0xFF0A1C17, C_SIDE = 0xFF8A6A2C, C_SIDE_SEL = 0x55FFFFFF;
    private static final int C_CELL = 0xFF14130F, C_GOOD = 0xFF3DDC84, C_TEXT = 0xFFE8E2D0, C_DIM = 0xFF9AA59F;

    private final List<PackInfo> packs;
    private final List<Category> cats;
    private final StyleConfig cfg = new StyleConfig();

    private int selCat = 0;
    private double sideScroll = 0, gridScroll = 0;
    private boolean dirty = false;
    private String status = "";
    private int L, T, R, B;

    // Schneeflocken
    private final float[] fx = new float[45], fy = new float[45], fv = new float[45];
    private long last = System.nanoTime();

    StylesScreen() {
        super(Component.literal("f1shiyy styles"));
        packs = Packs.scan(FabricLoader.getInstance().getGameDir().resolve("resourcepacks"));
        cats = Category.catalog(packs);
        Random r = new Random();
        for (int i = 0; i < fx.length; i++) {
            fx[i] = r.nextFloat(); fy[i] = r.nextFloat(); fv[i] = 0.02f + r.nextFloat() * 0.05f;
        }
    }

    private void layout() { L = 20; T = 20; R = width - 20; B = height - 20; }

    private List<PackInfo> variants() {
        if (cats.isEmpty()) return List.of();
        Category c = cats.get(selCat);
        return packs.stream().filter(p -> c.paths().stream().anyMatch(p::has)).toList();
    }

    private int gx0() { return L + SIDE + 10; }
    private int gy0() { return T + HEAD + 6; }
    private int cols() { return Math.max(1, (R - 10 - gx0() + GAP) / (CELL + GAP)); }

    /** Zelle i (0 = "Standard", danach die Packs) → {x, y} auf dem Bildschirm. */
    private int[] cell(int i) {
        int col = i % cols(), row = i / cols();
        return new int[]{gx0() + col * (CELL + GAP), gy0() + row * (CELL + NAMEH + GAP) - (int) gridScroll};
    }

    private boolean cellVisible(int y) { return y >= gy0() && y + CELL + NAMEH <= B - FOOT; }

    private int maxGridScroll(int cellCount) {
        int rows = (cellCount + cols() - 1) / cols();
        int content = rows * (CELL + NAMEH + GAP);
        return Math.max(0, content - (B - FOOT - gy0()));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
        layout();
        Draw.fill(g, 0, 0, width, height, 0xB0000000);
        Draw.fill(g, L - 1, T - 1, R + 1, B + 1, 0xFF3A2C10);
        Draw.fill(g, L, T, R, B, C_PANEL);
        Draw.fill(g, L, T, L + SIDE, B, C_SIDE);

        Draw.text(g, "f1shiyy styles", L + 8, T + 8, 0xFFFFE9A8);

        if (cats.isEmpty()) {
            Draw.text(g, "Keine Texture Packs im resourcepacks-Ordner gefunden.", L + SIDE + 14, T + 40, C_TEXT);
            drawSnow(g);
            return;
        }

        // Seitenleiste
        int sy0 = T + HEAD;
        int sideVisible = B - sy0;
        sideScroll = Math.max(0, Math.min(sideScroll, Math.max(0, cats.size() * ROW - sideVisible)));
        for (int i = 0; i < cats.size(); i++) {
            int y = sy0 + i * ROW - (int) sideScroll;
            if (y < sy0 || y + ROW > B) continue;
            if (i == selCat) {
                Draw.fill(g, L, y, L + SIDE, y + ROW, C_SIDE_SEL);
                Draw.fill(g, L, y, L + 2, y + ROW, 0xFFFF8A2A);
            }
            String name = cats.get(i).name();
            if (name.length() > 20) name = name.substring(0, 19) + ".";
            boolean active = cfg.get(cats.get(i).id()) != null;
            Draw.text(g, name, L + 10, y + 4, active ? 0xFFFFFFFF : 0xFFE6D6A8);
        }

        // Varianten-Raster
        List<PackInfo> vars = variants();
        int total = vars.size() + 1;
        gridScroll = Math.max(0, Math.min(gridScroll, maxGridScroll(total)));
        Category cat = cats.get(selCat);
        String current = cfg.get(cat.id());
        Draw.text(g, cat.name(), gx0(), T + 8, C_TEXT);

        for (int i = 0; i < total; i++) {
            int[] p = cell(i);
            if (!cellVisible(p[1])) continue;
            PackInfo pack = i == 0 ? null : vars.get(i - 1);
            boolean chosen = i == 0 ? current == null : pack.id.equals(current);
            boolean hover = mx >= p[0] && mx < p[0] + CELL && my >= p[1] && my < p[1] + CELL;
            Draw.box(g, p[0], p[1], CELL, CELL, chosen ? C_GOOD : hover ? 0xFFFFFFFF : 0xFF2A2A22, C_CELL);
            if (pack == null) {
                Draw.text(g, "Standard", p[0] + 6, p[1] + CELL / 2 - 4, C_DIM);
            } else {
                String path = cat.paths().stream().filter(pack::has).findFirst().orElse(null);
                Previews.Preview pv = path == null ? null : Previews.get(pack, path);
                if (pv != null) Draw.image(g, pv, p[0] + 6, p[1] + 6, CELL - 12);
            }
            String label = pack == null ? "Vanilla" : pack.id.replace(".zip", "");
            if (label.length() > 9) label = label.substring(0, 8) + ".";
            Draw.text(g, label, p[0] + 2, p[1] + CELL + 2, chosen ? C_GOOD : C_DIM);
        }

        // Fußleiste
        int fy0 = B - FOOT;
        Draw.fill(g, L + SIDE, fy0, R, fy0 + 1, 0xFF1E3A30);
        Draw.text(g, cfg.count() + " aktiv", gx0(), fy0 + 11, C_TEXT);
        if (!status.isEmpty()) Draw.text(g, status, gx0() + 70, fy0 + 11, C_DIM);
        int[] ap = applyBtn(), rs = resetBtn();
        Draw.box(g, rs[0], rs[1], rs[2], rs[3], 0xFFB04040, C_PANEL);
        Draw.text(g, "Alles zurücksetzen", rs[0] + 8, rs[1] + 5, 0xFFFF9A9A);
        Draw.box(g, ap[0], ap[1], ap[2], ap[3], C_GOOD, C_PANEL);
        Draw.text(g, dirty ? "Anwenden" : "Angewendet ✓", ap[0] + 12, ap[1] + 5, C_GOOD);

        drawSnow(g);
    }

    private int[] applyBtn() { return new int[]{R - 10 - 100, B - FOOT + 6, 100, 18}; }
    private int[] resetBtn() { return new int[]{R - 10 - 100 - 8 - 130, B - FOOT + 6, 130, 18}; }

    private void drawSnow(GuiGraphicsExtractor g) {
        long now = System.nanoTime();
        float dt = (now - last) / 1_000_000_000f;
        last = now;
        for (int i = 0; i < fx.length; i++) {
            fy[i] += fv[i] * dt;
            if (fy[i] > 1f) { fy[i] = 0f; }
            int x = L + (int) (fx[i] * (R - L)), y = T + (int) (fy[i] * (B - T));
            Draw.fill(g, x, y, x + 2, y + 2, 0xCCFFFFFF);
        }
    }

    private static boolean in(double x, double y, int[] r) {
        return x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3];
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        double x = e.x(), y = e.y();
        if (e.button() != 0 || cats.isEmpty()) return super.mouseClicked(e, doubleClick);

        // Kategorie
        int sy0 = T + HEAD;
        if (x >= L && x < L + SIDE && y >= sy0 && y < B) {
            int i = (int) ((y - sy0 + sideScroll) / ROW);
            if (i >= 0 && i < cats.size()) { selCat = i; gridScroll = 0; }
            return true;
        }
        // Buttons
        if (in(x, y, resetBtn())) { cfg.clear(); dirty = true; status = ""; return true; }
        if (in(x, y, applyBtn())) { apply(); return true; }
        // Varianten
        List<PackInfo> vars = variants();
        for (int i = 0; i <= vars.size(); i++) {
            int[] p = cell(i);
            if (!cellVisible(p[1])) continue;
            if (x >= p[0] && x < p[0] + CELL && y >= p[1] && y < p[1] + CELL) {
                cfg.set(cats.get(selCat).id(), i == 0 ? null : vars.get(i - 1).id);
                dirty = true;
                return true;
            }
        }
        return super.mouseClicked(e, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        if (x < L + SIDE) sideScroll -= sy * ROW * 2;
        else gridScroll -= sy * 30;
        return true;
    }

    private void apply() {
        try {
            int n = PackBuilder.build(packs, cats, cfg);
            PackBuilder.activate();
            dirty = false;
            status = n + " Texturen übernommen";
        } catch (Exception ex) {
            status = "Fehler: " + ex.getMessage();
        }
    }

    @Override
    public void onClose() {
        Previews.clear();
        super.onClose();
    }
}
