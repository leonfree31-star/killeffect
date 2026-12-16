package com.example.killeffect;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class KillEffectConfigScreen extends Screen {
    private final Screen parent;
    private int rowTextY, rowIconY, rowColorY;

    public KillEffectConfigScreen(Screen parent) {
        super(Component.literal("Kill Effect"));
        this.parent = parent;
    }

    private static Component effectLabel() {
        return Component.literal("Kill Effect: " + (KillEffectConfig.get().enabled ? "AN" : "AUS"));
    }

    private static Component lightningLabel() {
        return Component.literal("Blitz + Donner: " + (KillEffectConfig.get().lightning ? "AN" : "AUS"));
    }

    @Override
    protected void init() {
        KillEffectConfig cfg = KillEffectConfig.get();
        int cx = this.width / 2;
        int y = 75;

        this.addRenderableWidget(Button.builder(effectLabel(), b -> {
            cfg.enabled = !cfg.enabled;
            b.setMessage(effectLabel());
        }).bounds(cx - 100, y, 200, 20).build());
        y += 24;

        this.addRenderableWidget(Button.builder(lightningLabel(), b -> {
            cfg.lightning = !cfg.lightning;
            b.setMessage(lightningLabel());
        }).bounds(cx - 100, y, 200, 20).build());
        y += 24;

        this.addRenderableWidget(new SizeSlider(cx - 100, y, 200, 20));
        y += 24;

        rowTextY = y;
        EditBox textBox = new EditBox(this.font, cx - 30, y, 130, 20, Component.literal("Text"));
        textBox.setMaxLength(16);
        textBox.setValue(cfg.text);
        textBox.setResponder(s -> cfg.text = s);
        this.addRenderableWidget(textBox);
        y += 24;

        rowIconY = y;
        EditBox iconBox = new EditBox(this.font, cx - 30, y, 130, 20, Component.literal("Emoji"));
        iconBox.setMaxLength(4);
        iconBox.setValue(cfg.icon);
        iconBox.setResponder(s -> cfg.icon = s);
        this.addRenderableWidget(iconBox);
        y += 24;

        rowColorY = y;
        EditBox colorBox = new EditBox(this.font, cx - 30, y, 130, 20, Component.literal("Farbe"));
        colorBox.setMaxLength(7);
        colorBox.setValue(cfg.color);
        colorBox.setResponder(s -> cfg.color = s);
        this.addRenderableWidget(colorBox);
        y += 30;

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
                .bounds(cx - 100, y, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int cx = this.width / 2;
        g.drawCenteredString(this.font, this.title, cx, 12, 0xFFFFFFFF);

        g.drawString(this.font, "Text:", cx - 100, rowTextY + 6, 0xFFFFFFFF, true);
        g.drawString(this.font, "Emoji:", cx - 100, rowIconY + 6, 0xFFFFFFFF, true);
        g.drawString(this.font, "Farbe (Hex):", cx - 100, rowColorY + 6, 0xFFFFFFFF, true);

        KillEffectConfig cfg = KillEffectConfig.get();
        Component preview = cfg.buildText();
        float s = Math.min(cfg.scale, 3.0f);
        int w = this.font.width(preview);
        g.pose().pushMatrix();
        g.pose().translate(cx, 32);
        g.pose().scale(s, s);
        g.drawString(this.font, preview, -w / 2, 0, 0xFF000000 | cfg.colorInt(), true);
        g.pose().popMatrix();
    }

    @Override
    public void onClose() {
        KillEffectConfig.save();
        this.minecraft.setScreen(parent);
    }

    private static class SizeSlider extends AbstractSliderButton {
        SizeSlider(int x, int y, int w, int h) {
            super(x, y, w, h, Component.empty(), (KillEffectConfig.get().scale - 1.0) / 9.0);
            this.updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.literal("Größe: " + KillEffectConfig.get().scale));
        }

        @Override
        protected void applyValue() {
            float s = 1.0f + (float) this.value * 9.0f;
            KillEffectConfig.get().scale = Math.round(s * 2f) / 2f;
            this.updateMessage();
        }
    }
}
