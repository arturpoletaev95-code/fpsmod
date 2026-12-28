package com.example.fpsmod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("fpsmod.json");

    public boolean enabled = true;
    public boolean background = true;
    // Позиция в долях свободного места (0..1), чтобы не уезжала при смене размера окна
    public double x = 0.01;
    public double y = 0.01;

    public static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config config = GSON.fromJson(Files.readString(FILE), Config.class);
                if (config != null) return config;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[fpsmod] Не удалось прочитать настройки: " + e);
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("[fpsmod] Не удалось сохранить настройки: " + e);
        }
    }
}
