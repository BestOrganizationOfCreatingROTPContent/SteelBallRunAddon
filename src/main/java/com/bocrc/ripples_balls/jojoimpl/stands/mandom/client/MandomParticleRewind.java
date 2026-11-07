package com.bocrc.ripples_balls.jojoimpl.stands.mandom.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.mixin.client.accessor.ParticleAccessor;
import com.bocrc.ripples_balls.mixin.client.accessor.ParticleEngineAccessor;
import com.bocrc.ripples_balls.mixin.client.accessor.TextureSheetParticleAccessor;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.google.common.collect.EvictingQueue;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ItemPickupParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public final class MandomParticleRewind {
    private static final int HISTORY_TICKS = 120;
    private static final int MAX_TRACKS = 8000;

    private static final Map<Particle, Track> _tracks = new IdentityHashMap<>();
    private static ClientLevel _level;
    private static int _tick;
    private static int _recordingSince = -1;
    private static long _playStartMillis = -1L;
    private static int _playFromTick;
    private static int _playToTick;

    private MandomParticleRewind() {
    }

    public static boolean isPlaying() {
        return _playStartMillis >= 0L;
    }

    public static void start() {
        if (isPlaying() || _tracks.isEmpty()) return;
        ParticleEngine engine = Minecraft.getInstance().particleEngine;
        Map<?, Queue<Particle>> particles = ((ParticleEngineAccessor) engine).ripples_balls$particles();

        Set<Particle> inEngine = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Queue<Particle> queue : particles.values()) {
            inEngine.addAll(queue);
        }
        for (Particle particle : _tracks.keySet()) {
            if (inEngine.contains(particle)) continue;
            ((ParticleAccessor) particle).ripples_balls$setRemoved(false);
            ((ParticleEngineAccessor) engine).ripples_balls$particles()
                    .computeIfAbsent(particle.getRenderType(), type -> EvictingQueue.create(16384))
                    .add(particle);
        }

        _playFromTick = _tick;
        _playToTick = Math.max(_tick - HISTORY_TICKS, _recordingSince);
        _playStartMillis = Util.getMillis();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != _level) {
            _level = mc.level;
            stop();
        }
        if (mc.level == null || isPlaying() || mc.isPaused()) return;
        if (!isMandomSummoned(mc.level)) {
            _tracks.clear();
            _recordingSince = -1;
            return;
        }

        _tick++;
        if (_recordingSince < 0) {
            _recordingSince = _tick;
        }
        for (Queue<Particle> queue : ((ParticleEngineAccessor) mc.particleEngine).ripples_balls$particles().values()) {
            for (Particle particle : queue) {
                if (particle instanceof ItemPickupParticle || !particle.isAlive()) continue;
                Track track = _tracks.get(particle);
                if (track == null) {
                    if (_tracks.size() >= MAX_TRACKS) continue;
                    track = new Track(_tick);
                    _tracks.put(particle, track);
                }
                track.record(_tick, particle);
            }
        }
        _tracks.values().removeIf(track -> track.lastTick < _tick - HISTORY_TICKS);
    }

    private static boolean isMandomSummoned(ClientLevel level) {
        for (Player player : level.players()) {
            StandPower power = StandPower.get(player);
            if (power != null && power.getPowerType() == AddonStands.MANDOM.get() && power.isSummoned()) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void onRenderFrame(RenderFrameEvent.Pre event) {
        if (!isPlaying()) return;

        float progress = (Util.getMillis() - _playStartMillis) / (float) PLAYBACK_MILLIS;
        if (progress >= 1.0F) {
            finish();
            return;
        }

        float tick = _playFromTick - progress * (_playFromTick - _playToTick);
        for (Map.Entry<Particle, Track> entry : _tracks.entrySet()) {
            entry.getValue().apply(entry.getKey(), tick);
        }
    }

    private static final long PLAYBACK_MILLIS = 1500L;

    private static void finish() {
        for (Map.Entry<Particle, Track> entry : _tracks.entrySet()) {
            Track track = entry.getValue();
            if (_playToTick >= track.firstTick && _playToTick <= track.lastTick) {
                track.apply(entry.getKey(), _playToTick);
            }
            else {
                entry.getKey().remove();
            }
        }
        _tracks.clear();
        _recordingSince = -1;
        _playStartMillis = -1L;
    }

    private static void stop() {
        _tracks.clear();
        _recordingSince = -1;
        _playStartMillis = -1L;
    }

    private static final class Track {
        private static final int LENGTH = HISTORY_TICKS + 1;
        private final double[] _pos = new double[LENGTH * 3];
        private final float[] _alpha = new float[LENGTH];
        private final int[] _age = new int[LENGTH];
        private final TextureAtlasSprite[] _sprite = new TextureAtlasSprite[LENGTH];
        private int firstTick;
        private int lastTick;

        private Track(int tick) {
            firstTick = tick;
            lastTick = tick - 1;
        }

        private void record(int tick, Particle particle) {
            ParticleAccessor accessor = (ParticleAccessor) particle;
            lastTick = tick;
            firstTick = Math.max(firstTick, tick - HISTORY_TICKS);
            int i = Math.floorMod(tick, LENGTH);
            _pos[i * 3] = accessor.ripples_balls$x();
            _pos[i * 3 + 1] = accessor.ripples_balls$y();
            _pos[i * 3 + 2] = accessor.ripples_balls$z();
            _alpha[i] = accessor.ripples_balls$alpha();
            _age[i] = accessor.ripples_balls$age();
            if (particle instanceof TextureSheetParticle sheet) {
                _sprite[i] = ((TextureSheetParticleAccessor) sheet).ripples_balls$sprite();
            }
        }

        private void apply(Particle particle, float tick) {
            ParticleAccessor accessor = (ParticleAccessor) particle;
            if (tick < firstTick || tick > lastTick) {
                particle.setPos(0.0, -100000.0, 0.0);
                accessor.ripples_balls$setXo(0.0);
                accessor.ripples_balls$setYo(-100000.0);
                accessor.ripples_balls$setZo(0.0);
                return;
            }

            int a = (int) Math.floor(tick);
            int b = Math.min(a + 1, lastTick);
            float f = tick - a;
            int i = Math.floorMod(a, LENGTH);
            int j = Math.floorMod(b, LENGTH);
            double x = _pos[i * 3] + (_pos[j * 3] - _pos[i * 3]) * f;
            double y = _pos[i * 3 + 1] + (_pos[j * 3 + 1] - _pos[i * 3 + 1]) * f;
            double z = _pos[i * 3 + 2] + (_pos[j * 3 + 2] - _pos[i * 3 + 2]) * f;
            particle.setPos(x, y, z);
            accessor.ripples_balls$setXo(x);
            accessor.ripples_balls$setYo(y);
            accessor.ripples_balls$setZo(z);
            accessor.ripples_balls$setAlpha(_alpha[i]);
            accessor.ripples_balls$setAge(_age[i]);
            if (particle instanceof TextureSheetParticle sheet && _sprite[i] != null) {
                ((TextureSheetParticleAccessor) sheet).ripples_balls$setSprite(_sprite[i]);
            }
        }
    }
}
