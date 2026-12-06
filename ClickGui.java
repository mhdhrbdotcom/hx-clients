package dev.hx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.Locale;

public final class ClickGui extends Screen {
    private static final int W = 500, H = 300, SIDE = 94, ROW = 20, COL_W = 120, TOP = 34;

    private final Minecraft mc = Minecraft.getInstance();
    private int tab;
    private Module selected;
    private boolean prevLeft, prevRight;
    private Setting.Num dragging;

    public ClickGui() { super(Component.literal("HX Client")); }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void removed() { Config.save(HxClient.MODULES); }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void rect(GuiGraphics g, int x, int y, int w, int h, int color) { g.fill(x, y, x + w, y + h, color); }

    private void text(GuiGraphics g, String s, int x, int y, int color) { g.drawString(mc.font, s, x, y, color); }

    @Override
    public void render(GuiGraphics g, int mouseXRaw, int mouseYRaw, float delta) {
        super.render(g, mouseXRaw, mouseYRaw, delta);

        boolean left = mc.mouseHandler.isLeftPressed();
        boolean right = mc.mouseHandler.isRightPressed();
        boolean clickL = left && !prevLeft;
        boolean clickR = right && !prevRight;
        prevLeft = left;
        prevRight = right;
        if (!left) dragging = null;
        if (dragging != Config.SCALE) Config.applied = Config.SCALE.get();

        Theme th = Theme.byName(Config.theme);
        double s = Config.applied;
        int lw = (int) (this.width / s), lh = (int) (this.height / s);
        int mx = (int) (mouseXRaw / s), my = (int) (mouseYRaw / s);
        int x0 = Math.max(0, (lw - W) / 2), y0 = Math.max(0, (lh - H) / 2);

        g.pose().pushMatrix();
        g.pose().scale((float) s, (float) s);

        rect(g, x0, y0, W, H, th.bg());
        int stripeH = 2;
        for (int i = 0; i < th.flag().length; i++) rect(g, x0, y0 + i * stripeH, W, stripeH, th.flag()[i]);
        int headY = y0 + th.flag().length * stripeH + 6;
        text(g, "HX Client", x0 + 10, headY, th.accent());
        text(g, "50+ modułów", x0 + 70, headY, th.dim());

        Category[] cats = Category.values();
        int n = cats.length;

        int sy = y0 + TOP;
        for (int i = 0; i <= n; i++) {
            String label = i < n ? cats[i].label : "Ustawienia";
            boolean hov = inside(mx, my, x0 + 6, sy, SIDE - 10, 20);
            boolean act = tab == i;
            rect(g, x0 + 6, sy, SIDE - 10, 20, act || hov ? th.panelHi() : th.panel());
            if (act) rect(g, x0 + 6, sy, 2, 20, th.accent());
            text(g, label, x0 + 14, sy + 6, act ? th.accent() : th.text());
            if (clickL && hov) { tab = i; selected = null; }
            sy += 24;
        }

        int cx = x0 + SIDE + 6;
        if (tab < n) {
            drawModules(g, th, cats[tab], cx, y0 + TOP, mx, my, clickL, clickR);
            drawSettingsPanel(g, th, cx + 2 * (COL_W + 4) + 4, y0 + TOP, W - (SIDE + 6 + 2 * (COL_W + 4) + 4) - 6, mx, my, left, clickL);
        } else {
            drawGlobal(g, th, cx, y0 + TOP, mx, my, left, clickL);
        }

        int active = 0;
        for (Module m : HxClient.MODULES.all()) if (m.enabled()) active++;
        text(g, "Aktywne: " + active + "/" + HxClient.MODULES.all().size() + "   PPM na module = ustawienia   /hx gui", x0 + 10, y0 + H - 12, th.dim());

        g.pose().popMatrix();
    }

    private void drawModules(GuiGraphics g, Theme th, Category cat, int cx, int cy, int mx, int my, boolean clickL, boolean clickR) {
        List<Module> list = HxClient.MODULES.byCategory(cat);
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = cx + (i % 2) * (COL_W + 4);
            int y = cy + (i / 2) * (ROW + 2);
            boolean hov = inside(mx, my, x, y, COL_W, ROW);
            boolean sel = m == selected;
            rect(g, x, y, COL_W, ROW, hov || sel ? th.panelHi() : th.panel());
            if (m.enabled()) rect(g, x, y, 3, ROW, th.accent());
            text(g, m.name(), x + 9, y + 6, m.enabled() ? th.accent() : th.text());
            if (hov && clickL) m.toggle();
            if (hov && clickR) selected = m;
        }
    }

    private void drawSettingsPanel(GuiGraphics g, Theme th, int px, int py, int pw, int mx, int my, boolean left, boolean clickL) {
        int ph = H - TOP - 20;
        rect(g, px, py, pw, ph, th.panel());
        if (selected == null) {
            text(g, "Prawy klik na module", px + 6, py + 8, th.dim());
            text(g, "pokaże jego ustawienia.", px + 6, py + 20, th.dim());
            return;
        }
        int y = py + 6;
        text(g, selected.name(), px + 6, y, th.accent());
        y += 12;
        String d = selected.description();
        String l1 = mc.font.plainSubstrByWidth(d, pw - 12);
        text(g, l1, px + 6, y, th.dim());
        y += 10;
        if (l1.length() < d.length()) {
            text(g, mc.font.plainSubstrByWidth(d.substring(l1.length()).trim(), pw - 12), px + 6, y, th.dim());
            y += 10;
        }
        y += 6;
        if (selected.settings().isEmpty()) {
            text(g, "Brak ustawień.", px + 6, y, th.dim());
            return;
        }
        for (Setting st : selected.settings()) {
            if (st instanceof Setting.Bool b) {
                text(g, st.name, px + 6, y + 2, th.text());
                int bx = px + pw - 28, by = y;
                rect(g, bx, by, 22, 11, b.get() ? th.accent() : th.panelHi());
                rect(g, b.get() ? bx + 12 : bx + 2, by + 2, 8, 7, th.text());
                if (clickL && inside(mx, my, px + 4, y - 1, pw - 8, 14)) b.toggle();
                y += 17;
            } else if (st instanceof Setting.Num num) {
                text(g, st.name, px + 6, y, th.text());
                String v = String.format(Locale.ROOT, num.step < 1.0 ? "%.2f" : "%.0f", num.get());
                text(g, v, px + pw - 6 - mc.font.width(v), y, th.accent());
                slider(g, th, num, px + 6, y + 14, pw - 12, mx, my, left, clickL);
                y += 28;
            }
        }
    }

    private void drawGlobal(GuiGraphics g, Theme th, int cx, int cy, int mx, int my, boolean left, boolean clickL) {
        text(g, "Motyw", cx, cy, th.accent());
        int y0 = cy + 14;
        List<Theme> all = Theme.ALL;
        for (int i = 0; i < all.size(); i++) {
            Theme t = all.get(i);
            int x = cx + (i % 3) * 132;
            int y = y0 + (i / 3) * 24;
            boolean hov = inside(mx, my, x, y, 128, 20);
            boolean sel = t.name().equals(Config.theme);
            rect(g, x, y, 128, 20, hov || sel ? th.panelHi() : th.panel());
            int stripe = Math.max(1, 12 / t.flag().length);
            for (int k = 0; k < t.flag().length; k++) rect(g, x + 4, y + 4 + k * stripe, 14, stripe, t.flag()[k]);
            text(g, t.name(), x + 24, y + 6, sel ? th.accent() : th.text());
            if (hov && clickL) Config.theme = t.name();
        }
        int sy = y0 + ((all.size() + 2) / 3) * 24 + 14;
        text(g, "Skala GUI", cx, sy, th.accent());
        String v = String.format(Locale.ROOT, "%.2f", Config.SCALE.get());
        text(g, v, cx + 200 - mc.font.width(v), sy, th.accent());
        slider(g, th, Config.SCALE, cx, sy + 14, 200, mx, my, left, clickL);
        text(g, "Skala zmienia się po puszczeniu suwaka.", cx, sy + 30, th.dim());
        text(g, "Ustawienia zapisują się przy zamknięciu okna (plik config/hxclient.properties).", cx, sy + 44, th.dim());
    }

    private void slider(GuiGraphics g, Theme th, Setting.Num n, int tx, int ty, int tw, int mx, int my, boolean left, boolean clickL) {
        rect(g, tx, ty, tw, 4, th.panelHi());
        rect(g, tx, ty, (int) (tw * n.fraction()), 4, th.accent());
        int knob = tx + (int) (tw * n.fraction());
        rect(g, knob - 2, ty - 2, 4, 8, th.text());
        if (clickL && mx >= tx - 3 && mx <= tx + tw + 3 && my >= ty - 5 && my <= ty + 9) dragging = n;
        if (dragging == n && left) {
            double f = Mth.clamp((mx - tx) / (double) tw, 0.0, 1.0);
            n.set(n.min + f * (n.max - n.min));
        }
    }
}
