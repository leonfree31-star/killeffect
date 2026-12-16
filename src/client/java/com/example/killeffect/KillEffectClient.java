package com.example.killeffect;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class KillEffectClient implements ClientModInitializer {

    // ===== Einstellungen =====
    private static final int   KILL_COLOR       = 0xFF2020;
    private static final long  KILL_TEXT_MS     = 1500;
    private static final float THUNDER_VOLUME   = 3.0f;
    private static final long  KILL_COOLDOWN_MS = 1000;
    private static final long  MELEE_WINDOW_MS  = 4000;
    private static final long  CRYSTAL_WINDOW_MS = 3000;
    private static final double CRYSTAL_RADIUS  = 12.0;

    private static long killTime = -100000;

    private static UUID lastTargetId;
    private static long lastHitTime;

    private static Vec3 lastCrystalPos;
    private static long lastCrystalTime;

    private static final Set<UUID> deadCounted = new HashSet<>();

    @Override
    public void onInitializeClient() {
        KillEffectConfig.load();

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            Minecraft mc = Minecraft.getInstance();
            if (world.isClientSide() && player == mc.player) {
                long now = System.currentTimeMillis();
                if (entity instanceof Player p) {
                    lastTargetId = p.getUUID();
                    lastHitTime = now;
                } else if (entity instanceof EndCrystal) {
                    lastCrystalPos = entity.position();
                    lastCrystalTime = now;
                }
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            ClientLevel level = mc.level;
            if (level == null || mc.player == null) {
                deadCounted.clear();
                return;
            }
            long now = System.currentTimeMillis();

            for (AbstractClientPlayer p : level.players()) {
                if (p == mc.player) continue;

                if (p.isDeadOrDying()) {
                    if (deadCounted.add(p.getUUID())) {
                        boolean melee = p.getUUID().equals(lastTargetId)
                                && now - lastHitTime < MELEE_WINDOW_MS;
                        boolean crystal = lastCrystalPos != null
                                && now - lastCrystalTime < CRYSTAL_WINDOW_MS
                                && p.position().distanceTo(lastCrystalPos) < CRYSTAL_RADIUS;

                        if (melee || crystal) {
                            onKill(level, p);
                        }
                    }
                } else {
                    deadCounted.remove(p.getUUID());
                }
            }
        });

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (overlay) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) return;

            String text = message.getString();
            String myName = mc.player.getGameProfile().name();
            if (!text.contains(myName)) return;

            for (AbstractClientPlayer p : mc.level.players()) {
                if (p == mc.player) continue;
                String other = p.getGameProfile().name();
                if (text.contains(other) && text.indexOf(other) != text.indexOf(myName)) {
                    onKill(mc.level, p);
                    return;
                }
            }
        });

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("killeffect", "kill_text"),
                (graphics, tickCounter) -> {
                    long elapsed = System.currentTimeMillis() - killTime;
                    if (elapsed < 0 || elapsed > KILL_TEXT_MS) return;

                    float fade = elapsed > KILL_TEXT_MS - 400
                            ? (KILL_TEXT_MS - elapsed) / 400f : 1f;
                    int alpha = Math.max(4, (int) (255 * fade));
                    int color = (alpha << 24) | KillEffectConfig.get().colorInt();

                    Minecraft mc = Minecraft.getInstance();
                    Component text = KillEffectConfig.get().buildText();

                    int w = mc.font.width(text);
                    float x = graphics.guiWidth() / 2f;
                    float y = graphics.guiHeight() / 2f + 20;

                    graphics.pose().pushMatrix();
                    graphics.pose().translate(x, y);
                    graphics.pose().scale(KillEffectConfig.get().scale, KillEffectConfig.get().scale);
                    graphics.drawString(mc.font, text, -w / 2, 0, color, true);
                    graphics.pose().popMatrix();
                });
    }

    private static void onKill(ClientLevel level, Player victim) {
        if (!KillEffectConfig.get().enabled) return;
        long now = System.currentTimeMillis();
        if (now - killTime < KILL_COOLDOWN_MS) return;
        killTime = now;

        if (!KillEffectConfig.get().lightning) return;

        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.EVENT);
        if (bolt != null) {
            bolt.setPos(victim.getX(), victim.getY(), victim.getZ());
            bolt.setVisualOnly(true);
            level.addEntity(bolt);
        }

        level.playLocalSound(victim.getX(), victim.getY(), victim.getZ(),
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER,
                THUNDER_VOLUME, 1.0f, false);
    }
}
