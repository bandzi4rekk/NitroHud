package pl.nitromod.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import pl.nitromod.NitroMod;
import pl.nitromod.module.HudModule;

import java.util.List;

/** Drag HUD elements with the mouse. ESC saves and goes back. */
public class HudEditorScreen extends Screen {
    private final Screen parent;
    private HudModule dragging;
    private double offX, offY;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD editor"));
        this.parent = parent;
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0x66000000);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        for (HudModule h : NitroMod.modules().getHuds()) {
            if (!h.isEnabled()) continue;
            h.render(c);
            int col = h == dragging ? 0xFF55FF55 : (h.hit(mouseX, mouseY) ? 0xFFFFFF55 : 0xAA55FFFF);
            c.drawBorder(h.x - 1, h.y - 1, h.pixelWidth() + 2, h.pixelHeight() + 2, col);
        }
        c.drawCenteredTextWithShadow(textRenderer, Text.literal("Drag HUD elements - ESC to save"), width / 2, height - 20, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        List<HudModule> huds = NitroMod.modules().getHuds();
        for (int i = huds.size() - 1; i >= 0; i--) {
            HudModule h = huds.get(i);
            if (h.isEnabled() && h.hit(mx, my)) {
                dragging = h;
                offX = mx - h.x;
                offY = my - h.y;
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) {
            dragging.x = MathHelper.clamp((int) (mx - offX), 0, Math.max(0, width - dragging.pixelWidth()));
            dragging.y = MathHelper.clamp((int) (my - offY), 0, Math.max(0, height - dragging.pixelHeight()));
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public void removed() { NitroMod.modules().saveConfig(); }

    @Override
    public boolean shouldPause() { return false; }
}
