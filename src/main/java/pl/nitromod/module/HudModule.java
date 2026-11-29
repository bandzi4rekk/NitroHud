package pl.nitromod.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import pl.nitromod.config.ConfigManager.ModuleData;

import java.util.List;

public abstract class HudModule extends Module {
    public static final String[] COLOR_NAMES = {"White", "Cyan", "Green", "Yellow", "Orange", "Red", "Pink", "Purple"};
    public static final int[] COLORS = {
            0xFFFFFFFF, 0xFF55FFFF, 0xFF55FF55, 0xFFFFFF55, 0xFFFFAA00, 0xFFFF5555, 0xFFFF55FF, 0xFFAA55FF
    };

    public int x, y;
    private final int defaultX, defaultY;
    public float scale = 1f;
    public int color = 0xFFFFFFFF;
    public boolean background = true;
    protected int width = 60, height = 12;

    protected HudModule(String name, String description, int x, int y, boolean enabledByDefault) {
        super(name, description, enabledByDefault);
        this.x = this.defaultX = x;
        this.y = this.defaultY = y;
    }

    /** Text lines for simple HUDs. Custom HUDs override draw() instead. */
    protected abstract List<String> lines();

    protected void draw(DrawContext c, TextRenderer tr) {
        List<String> lines = lines();
        int w = 0;
        for (String l : lines) w = Math.max(w, tr.getWidth(l));
        width = w + 8;
        height = lines.size() * 10 + 4;
        if (background) c.fill(0, 0, width, height, 0x66000000);
        for (int i = 0; i < lines.size(); i++) {
            c.drawTextWithShadow(tr, lines.get(i), 4, 3 + i * 10, color);
        }
    }

    public final void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(scale, scale, 1f);
        draw(c, mc.textRenderer);
        m.pop();
    }

    public int pixelWidth() { return Math.round(width * scale); }
    public int pixelHeight() { return Math.round(height * scale); }

    public boolean hit(double mx, double my) {
        return mx >= x && mx <= x + pixelWidth() && my >= y && my <= y + pixelHeight();
    }

    public void resetPosition() { x = defaultX; y = defaultY; scale = 1f; }

    public int colorIndex() {
        for (int i = 0; i < COLORS.length; i++) if (COLORS[i] == color) return i;
        return 0;
    }

    public void cycleColor() { color = COLORS[(colorIndex() + 1) % COLORS.length]; }

    @Override
    public void load(ModuleData d) {
        super.load(d);
        x = d.x;
        y = d.y;
        scale = d.scale <= 0 ? 1f : d.scale;
        color = d.color == 0 ? 0xFFFFFFFF : d.color;
        background = d.background;
    }

    @Override
    public ModuleData save() {
        ModuleData d = super.save();
        d.x = x;
        d.y = y;
        d.scale = scale;
        d.color = color;
        d.background = background;
        return d;
    }
}
