package pl.nitromod.module.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import pl.nitromod.module.HudModule;
import pl.nitromod.util.ClickTracker;

import java.util.List;

public class KeystrokesHud extends HudModule {
    public KeystrokesHud() { super("Keystrokes HUD", "WASD, mouse buttons, space", 4, 128, true); }

    @Override
    protected List<String> lines() { return List.of(); }

    @Override
    protected void draw(DrawContext c, TextRenderer tr) {
        GameOptions o = MinecraftClient.getInstance().options;
        width = 64;
        height = 80;
        key(c, tr, 22, 0, 20, 20, "W", o.forwardKey.isPressed());
        key(c, tr, 0, 22, 20, 20, "A", o.leftKey.isPressed());
        key(c, tr, 22, 22, 20, 20, "S", o.backKey.isPressed());
        key(c, tr, 44, 22, 20, 20, "D", o.rightKey.isPressed());
        key(c, tr, 0, 44, 31, 20, "LMB", ClickTracker.isLeftDown());
        key(c, tr, 33, 44, 31, 20, "RMB", ClickTracker.isRightDown());
        key(c, tr, 0, 66, 64, 14, "SPACE", o.jumpKey.isPressed());
    }

    private void key(DrawContext c, TextRenderer tr, int x, int y, int w, int h, String label, boolean down) {
        c.fill(x, y, x + w, y + h, down ? 0xCCFFFFFF : 0x66000000);
        int tx = x + (w - tr.getWidth(label)) / 2;
        int ty = y + (h - 8) / 2;
        c.drawText(tr, label, tx, ty, down ? 0xFF000000 : color, !down);
    }
}
