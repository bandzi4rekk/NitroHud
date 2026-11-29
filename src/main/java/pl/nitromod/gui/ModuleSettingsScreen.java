package pl.nitromod.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import pl.nitromod.NitroMod;
import pl.nitromod.module.HudModule;
import pl.nitromod.module.Module;
import pl.nitromod.module.ModuleOption;

import java.util.Locale;

public class ModuleSettingsScreen extends Screen {
    private final Screen parent;
    private final Module module;

    public ModuleSettingsScreen(Screen parent, Module module) {
        super(Text.literal(module.getName()));
        this.parent = parent;
        this.module = module;
    }

    @Override
    protected void init() {
        int w = 200, x = width / 2 - w / 2, y = 44;

        addDrawableChild(ButtonWidget.builder(Text.literal(module.getName() + ": " + (module.isEnabled() ? "ON" : "OFF")), b -> {
            module.toggle();
            b.setMessage(Text.literal(module.getName() + ": " + (module.isEnabled() ? "ON" : "OFF")));
        }).dimensions(x, y, w, 20).build());
        y += 24;

        if (module instanceof HudModule h) {
            addDrawableChild(ButtonWidget.builder(colorText(h), b -> {
                h.cycleColor();
                b.setMessage(colorText(h));
            }).dimensions(x, y, w, 20).build());
            y += 24;

            addDrawableChild(ButtonWidget.builder(scaleText(h), b -> {
                float s = h.scale + 0.25f;
                h.scale = s > 3.01f ? 0.5f : s;
                b.setMessage(scaleText(h));
            }).dimensions(x, y, w, 20).build());
            y += 24;

            addDrawableChild(ButtonWidget.builder(bgText(h), b -> {
                h.background = !h.background;
                b.setMessage(bgText(h));
            }).dimensions(x, y, w, 20).build());
            y += 24;

            addDrawableChild(ButtonWidget.builder(Text.literal("Reset position & scale"), b -> h.resetPosition())
                    .dimensions(x, y, w, 20).build());
            y += 24;
        }

        for (ModuleOption o : module.getOptions()) {
            addDrawableChild(ButtonWidget.builder(optText(o), b -> {
                o.cycle();
                module.optionChanged();
                b.setMessage(optText(o));
            }).dimensions(x, y, w, 20).build());
            y += 24;
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(x, height - 28, w, 20).build());
    }

    private static Text colorText(HudModule h) { return Text.literal("Color: " + HudModule.COLOR_NAMES[h.colorIndex()]); }
    private static Text scaleText(HudModule h) { return Text.literal(String.format(Locale.ROOT, "Scale: %.2fx", h.scale)); }
    private static Text bgText(HudModule h) { return Text.literal("Background: " + (h.background ? "ON" : "OFF")); }
    private static Text optText(ModuleOption o) { return Text.literal(o.name + ": " + o.current()); }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal(module.getName()), width / 2, 14, 0xFF55FFFF);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal(module.getDescription()), width / 2, 28, 0xFFAAAAAA);
    }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public void removed() { NitroMod.modules().saveConfig(); }

    @Override
    public boolean shouldPause() { return false; }
}
