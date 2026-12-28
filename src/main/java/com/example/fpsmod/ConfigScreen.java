package com.example.fpsmod;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.translatable("fpsmod.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 50;

        addRenderableWidget(Button.builder(label("fpsmod.enabled", FpsMod.config.enabled), button -> {
            FpsMod.config.enabled = !FpsMod.config.enabled;
            button.setMessage(label("fpsmod.enabled", FpsMod.config.enabled));
        }).bounds(x, y, 200, 20).build());

        addRenderableWidget(Button.builder(label("fpsmod.background", FpsMod.config.background), button -> {
            FpsMod.config.background = !FpsMod.config.background;
            button.setMessage(label("fpsmod.background", FpsMod.config.background));
        }).bounds(x, y + 24, 200, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("fpsmod.reset"), button -> {
            FpsMod.config.x = 0.01;
            FpsMod.config.y = 0.01;
        }).bounds(x, y + 48, 200, 20).build());

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(x, y + 84, 200, 20).build());
    }

    private static Component label(String key, boolean value) {
        return Component.translatable(key, value ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, title, width / 2, height / 2 - 80, 0xFFFFFFFF);
        graphics.centeredText(font, Component.translatable("fpsmod.hint"), width / 2, height / 2 - 66, 0xFFAAAAAA);
    }

    @Override
    public void onClose() {
        FpsMod.config.save();
        minecraft.gui.setScreen(parent);
    }
}
