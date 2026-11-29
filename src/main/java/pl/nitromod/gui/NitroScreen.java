package pl.nitromod.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import pl.nitromod.NitroMod;
import pl.nitromod.module.Module;

import java.util.List;

public class NitroScreen extends Screen {
    public NitroScreen() { super(Text.literal("NitroMod")); }

    private static Text label(Module m) {
        return Text.literal(m.getName() + ": " + (m.isEnabled() ? "ON" : "OFF"));
    }

    @Override
    protected void init() {
        List<Module> mods = NitroMod.modules().getModules();
        int btnW = 144, gear = 20, gap = 4, colW = btnW + gap + gear, colGap = 10, rowH = 22;
        int startX = width / 2 - (2 * colW + colGap) / 2;
        int startY = 34;
        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            int x = startX + (i % 2) * (colW + colGap);
            int y = startY + (i / 2) * rowH;
            addDrawableChild(ButtonWidget.builder(label(m), b -> {
                m.toggle();
                b.setMessage(label(m));
            }).dimensions(x, y, btnW, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("\u2699"),
                    b -> client.setScreen(new ModuleSettingsScreen(this, m)))
                    .dimensions(x + btnW + gap, y, gear, 20).build());
        }
        int by = height - 28;
        addDrawableChild(ButtonWidget.builder(Text.literal("Edit HUD positions"),
                b -> client.setScreen(new HudEditorScreen(this)))
                .dimensions(width / 2 - 154, by, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width / 2 + 4, by, 150, 20).build());
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal("NitroMod"), width / 2, 14, 0xFF55FFFF);
    }

    @Override
    public void removed() { NitroMod.modules().saveConfig(); }

    @Override
    public boolean shouldPause() { return false; }
}
