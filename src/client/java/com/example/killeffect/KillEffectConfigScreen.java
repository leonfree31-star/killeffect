package com.example.killeffect;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class KillEffectConfigScreen extends Screen {
    private final Screen parent;

    public KillEffectConfigScreen(Screen parent) {
        super(Component.literal("Kill Effect"));
        this.parent = parent;
    }

    private static Component toggleLabel() {
        return Component.literal("Kill Effect: " + (KillEffectConfig.get().enabled ? "AN" : "AUS"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 4;

        this.addRenderableWidget(Button.builder(toggleLabel(), b -> {
            KillEffectConfig.get().enabled = !KillEffectConfig.get().enabled;
            b.setMessage(toggleLabel());
        }).bounds(cx - 100, y, 200, 20).build());

        this.addRenderableWidget(new SizeSlider(cx - 100, y + 30, 200, 20));

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
                .bounds(cx - 100, y + 60, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFFFF);

        // Vorschau
        Component text = Component.literal("KILL").withStyle(net.minecraft.ChatFormatting.BOLD);
        float scale = KillEffectConfig.get().scale;
        int w = this.font.width(text);
        g.pose().pushMatrix();
        g.pose().translate(this.width / 2f, this.height / 4f + 100);
        g.pose().scale(scale, scale);
        g.drawString(this.font, text, -w / 2, 0, 0xFFFF2020, true);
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
