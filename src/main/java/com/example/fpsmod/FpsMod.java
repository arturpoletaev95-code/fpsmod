package com.example.fpsmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;

public class FpsMod implements ClientModInitializer {
    public static Config config;

    private static int frames;
    private static int fps;
    private static long lastUpdate = System.nanoTime();

    private static boolean dragging;
    private static double grabX, grabY;
    // Границы счётчика на экране в последнем кадре
    private static int boxX, boxY, boxW, boxH;

    @Override
    public void onInitializeClient() {
        config = Config.load();

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("fpsmod", "fps"),
                (graphics, delta) -> render(graphics));

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof ChatScreen)) return;

            ScreenMouseEvents.allowMouseClick(screen).register((s, event) -> {
                if (!config.enabled || event.button() != InputConstants.MOUSE_BUTTON_LEFT) return true;
                if (event.x() < boxX || event.x() >= boxX + boxW
                        || event.y() < boxY || event.y() >= boxY + boxH) return true;
                dragging = true;
                grabX = event.x() - boxX;
                grabY = event.y() - boxY;
                return false; // чат этот клик не получает
            });

            ScreenMouseEvents.allowMouseDrag(screen).register((s, event, dx, dy) -> {
                if (!dragging) return true;
                int freeW = Math.max(1, s.width - boxW);
                int freeH = Math.max(1, s.height - boxH);
                config.x = Math.clamp((event.x() - grabX) / freeW, 0.0, 1.0);
                config.y = Math.clamp((event.y() - grabY) / freeH, 0.0, 1.0);
                return false;
            });

            ScreenMouseEvents.allowMouseRelease(screen).register((s, event) -> {
                if (!dragging) return true;
                stopDragging();
                return false;
            });

            // Чат могли закрыть, не отпустив кнопку мыши
            ScreenEvents.remove(screen).register(s -> stopDragging());

            // Рамка-подсказка: счётчик можно взять мышью
            ScreenEvents.afterExtract(screen).register((s, graphics, mouseX, mouseY, tick) -> {
                if (!config.enabled) return;
                int color = 0xAAFFFFFF;
                graphics.fill(boxX - 1, boxY - 1, boxX + boxW + 1, boxY, color);
                graphics.fill(boxX - 1, boxY + boxH, boxX + boxW + 1, boxY + boxH + 1, color);
                graphics.fill(boxX - 1, boxY, boxX, boxY + boxH, color);
                graphics.fill(boxX + boxW, boxY, boxX + boxW + 1, boxY + boxH, color);
            });
        });
    }

    private static void stopDragging() {
        if (!dragging) return;
        dragging = false;
        config.save();
    }

    private static void render(GuiGraphicsExtractor graphics) {
        // Считаем кадры сами, значение обновляется 4 раза в секунду
        frames++;
        long now = System.nanoTime();
        long elapsed = now - lastUpdate;
        if (elapsed >= 250_000_000L) {
            fps = (int) Math.round(frames * 1_000_000_000.0 / elapsed);
            frames = 0;
            lastUpdate = now;
        }
        if (!config.enabled) return;

        var font = Minecraft.getInstance().font;
        String text = "FPS: " + fps;
        boxW = font.width(text) + 6;
        boxH = font.lineHeight + 4;
        boxX = (int) Math.round(config.x * Math.max(0, graphics.guiWidth() - boxW));
        boxY = (int) Math.round(config.y * Math.max(0, graphics.guiHeight() - boxH));

        if (config.background) graphics.fill(boxX, boxY, boxX + boxW, boxY + boxH, 0x90000000);
        graphics.text(font, text, boxX + 3, boxY + 3, 0xFFFFFFFF, true);
    }
}
