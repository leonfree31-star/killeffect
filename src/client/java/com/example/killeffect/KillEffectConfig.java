package com.example.killeffect;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.nio.file.Files;
import java.nio.file.Path;

public class KillEffectConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("killeffect.json");

    public boolean enabled = true;
    public boolean lightning = true;
    public float scale = 4.0f;
    public String text = "KILL";
    public String icon = "\u2694"; // Schwert-Symbol
    public String color = "FF2020"; // Hex ohne #

    private static KillEffectConfig instance = new KillEffectConfig();

    public static KillEffectConfig get() {
        return instance;
    }

    /** Text mit Icon davor, z. B. "⚔ KILL" */
    public Component buildText() {
        String ic = icon == null ? "" : icon.trim();
        String tx = text == null ? "" : text;
        MutableComponent out = Component.literal(ic.isEmpty() ? "" : ic + " ");
        out.append(Component.literal(tx).withStyle(ChatFormatting.BOLD));
        return out;
    }

    /** Farbe als RGB-Zahl, bei ungültigem Hex Standard-Rot */
    public int colorInt() {
        return parseColor(color, 0xFF2020);
    }

    public static int parseColor(String hex, int fallback) {
        if (hex == null) return fallback;
        String h = hex.trim();
        if (h.startsWith("#")) h = h.substring(1);
        if (h.length() != 6) return fallback;
        try {
            return Integer.parseInt(h, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                KillEffectConfig c = GSON.fromJson(Files.readString(FILE), KillEffectConfig.class);
                if (c != null) {
                    c.scale = Math.max(1.0f, Math.min(10.0f, c.scale));
                    if (c.text == null) c.text = "KILL";
                    if (c.icon == null) c.icon = "\u2694";
                    if (c.color == null) c.color = "FF2020";
                    instance = c;
                }
            }
            save();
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
