package com.bocrc.ripples_balls;

import com.bocrc.ripples_balls.network.toClient.*;
import com.bocrc.ripples_balls.network.toClient.BombSyncPacket;
import com.bocrc.ripples_balls.network.toClient.BodyPartsSyncPacket;
import com.bocrc.ripples_balls.network.toClient.HorseClothesSyncPacket;
import com.bocrc.ripples_balls.network.toClient.MandomResetDeathTimePacket;
import com.bocrc.ripples_balls.network.toClient.MandomRewindEffectPacket;
import com.bocrc.ripples_balls.network.toClient.StandSoundPacket;
import com.bocrc.ripples_balls.network.toClient.SyncGuiltPacket;
import com.bocrc.ripples_balls.network.toClient.SyncCorpseDataPacket;
import com.bocrc.ripples_balls.network.toServer.BNRWKParticleAimPacket;
import com.bocrc.ripples_balls.network.toServer.BNRWKParticleBombMovePacket;
import com.bocrc.ripples_balls.network.toServer.BodyPartsModelTypesPacket;
import com.bocrc.ripples_balls.network.toClient.UpdateAmountPacket;
import com.bocrc.ripples_balls.network.toServer.CorpseScreenOpenPacket;
import com.bocrc.ripples_balls.network.toServer.DeleteNonHumanoidModels;
import com.bocrc.ripples_balls.network.toServer.GunFirePacket;
import com.bocrc.ripples_balls.network.toServer.ScaryMonstersHitboxSyncPacket;
import com.bocrc.ripples_balls.network.toServer.ScaryMonstersMenuPacket;
import com.bocrc.ripples_balls.network.toServer.SelectActPacket;
import com.bocrc.ripples_balls.network.toServer.SelectOwnSoundScreenPacket;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Register custom packets here.
 * You can see examples in {@link com.github.standobyte.jojo.PacketsRegister} from the base mod.
 */
public class PacketsAddonRegister {
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToClient, new SyncCorpseDataPacket.Handler(RipplesAddon.resLoc("corpse_data")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToClient, new SyncGuiltPacket.Handler(RipplesAddon.resLoc("sync_guilt")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToClient, new MandomResetDeathTimePacket.Handler(RipplesAddon.resLoc("mandom_reset")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToClient, new MandomRewindEffectPacket.Handler(RipplesAddon.resLoc("mandom_rewind_effect")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToClient, new StandSoundPacket.Handler(RipplesAddon.resLoc("stand_sound")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToClient, new HorseClothesSyncPacket.Handler(RipplesAddon.resLoc("horse_clothes")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToClient, new BodyPartsSyncPacket.Handler(RipplesAddon.resLoc("body_parts")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToClient, new UpdateAmountPacket.Handler(RipplesAddon.resLoc("sound_storage")));


        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToServer, new CorpseScreenOpenPacket.Handler(RipplesAddon.resLoc("corpse_menu")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToServer, new DeleteNonHumanoidModels.Handler(RipplesAddon.resLoc("remove_mob_mask")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToServer, new BodyPartsModelTypesPacket.Handler(RipplesAddon.resLoc("body_parts_models")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToServer, new GunFirePacket.Handler(RipplesAddon.resLoc("gun_fire")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToServer, new ScaryMonstersMenuPacket.Handler(RipplesAddon.resLoc("scary_monsters_menu")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToServer, new ScaryMonstersHitboxSyncPacket.Handler(RipplesAddon.resLoc("scary_monsters_hitbox_sync")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToServer, new SelectActPacket.Handler(RipplesAddon.resLoc("select_act")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToServer, new BNRWKParticleAimPacket.Handler(RipplesAddon.resLoc("bnrwk_particle_aim")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToServer, new BNRWKParticleBombMovePacket.Handler(RipplesAddon.resLoc("bnrwk_particle_bomb_move")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToServer, new SelectOwnSoundScreenPacket.Handler(RipplesAddon.resLoc("sound_screen")));

        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToClient, new BombSyncPacket.Handler(RipplesAddon.resLoc("bomb_ticks")));

        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToClient, new BlockTransparencySyncPacket.Handler(RipplesAddon.resLoc("block_transparency")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToClient, new SteelBallProjectileSyncPacket.Handler(RipplesAddon.resLoc("steel_ball")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToClient, new HolsterBallsSyncPacket.Handler(RipplesAddon.resLoc("holster_balls")));
        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToClient, new AnimIDPacket.Handler(RipplesAddon.resLoc("anim_id")));

        PacketsAddonRegister.registerPacket(registrar, PayloadRegistrar::playToClient, new SpinMasterInteractionPacket.Handler(RipplesAddon.resLoc("spin_master_interaction")));

    }

    public static interface PacketHandler<T extends CustomPacketPayload> {
        CustomPacketPayload.Type<T> type();
        void handle(T payload, IPayloadContext context);
    }

    public static interface PacketOGHandler<T extends CustomPacketPayload> extends PacketsAddonRegister.PacketHandler<T> {
        void encode(T packet, RegistryFriendlyByteBuf buf);
        T decode(RegistryFriendlyByteBuf buf);
    }

    public static interface PacketCodecHandler<T extends CustomPacketPayload> extends PacketsAddonRegister.PacketHandler<T> {
        StreamCodec<? super RegistryFriendlyByteBuf, T> reader();
    }

    private static <T extends CustomPacketPayload> void registerPacket(PayloadRegistrar registrar, PacketType packetType, PacketOGHandler<T> handler) {
        packetType.register(registrar, handler.type(), StreamCodec.ofMember(handler::encode, handler::decode), handler::handle);
    }

    private static <T extends CustomPacketPayload> void registerPacket(PayloadRegistrar registrar, PacketType packetType, PacketCodecHandler<T> handler) {
        packetType.register(registrar, handler.type(), handler.reader(), handler::handle);
    }

    @FunctionalInterface
    private static interface PacketType {
        <T extends CustomPacketPayload> void register(PayloadRegistrar registrar,
              CustomPacketPayload.Type<T> type,
              StreamCodec<? super RegistryFriendlyByteBuf, T> reader,
              IPayloadHandler<T> handler);
    }
}
