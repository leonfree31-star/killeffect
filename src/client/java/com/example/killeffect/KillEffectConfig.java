package com.example.killeffect;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class KillEffectConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("killeffect.json");

    public boolean enabled = true;
    public float scale = 4.0f;

    private static KillEffectConfig instance = new KillEffectConfig();

    public static KillEffectConfig get() {
        return instance;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                KillEffectConfig c = GSON.fromJson(Files.readString(FILE), KillEffectConfig.class);
                if (c != null) {
                    c.scale = Math.max(1.0f, Math.min(10.0f, c.scale));
                    instance = c;
                }
            } else {
                save();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
