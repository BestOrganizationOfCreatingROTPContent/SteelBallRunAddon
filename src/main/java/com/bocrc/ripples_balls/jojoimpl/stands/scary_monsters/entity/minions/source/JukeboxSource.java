package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JukeboxBlock;

public class JukeboxSource extends MinionSource {
    private static final String DISC_TAG = "RecordItem";

    @Override
    public InteractionResult use(ScaryMonstersMinion minion, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean isDisc = stack.has(DataComponents.JUKEBOX_PLAYABLE);
        if (!isDisc && !stack.isEmpty()) return InteractionResult.PASS;
        if (minion.level().isClientSide()) return InteractionResult.SUCCESS;

        ItemStack curDisc = getDisc(minion);
        if (!curDisc.isEmpty()) {
            stopSong(minion, curDisc);
            minion.spawnAtLocation(curDisc);
            setDisc(minion, ItemStack.EMPTY);
        } else if (isDisc) {
            ItemStack disc = stack.copyWithCount(1);
            stack.consume(1, player);
            setDisc(minion, disc);
            JukeboxSong.fromStack(minion.registryAccess(), disc).ifPresent(song -> minion.level().playSeededSound(null, minion, song.value().soundEvent(),
                    SoundSource.RECORDS, 4, 1, minion.getRandom().nextLong()));
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void dropContents(ScaryMonstersMinion minion) {
        ItemStack disc = getDisc(minion);
        if (disc.isEmpty()) return;

        minion.spawnAtLocation(disc);
        setDisc(minion, ItemStack.EMPTY);
    }

    private ItemStack getDisc(ScaryMonstersMinion minion) {
        if (minion.sourceBlockEntity == null) return ItemStack.EMPTY;
        return ItemStack.parseOptional(minion.registryAccess(), minion.sourceBlockEntity.getCompound(DISC_TAG));
    }

    private void setDisc(ScaryMonstersMinion minion, ItemStack disc) {
        minion.becomeBlock(minion.sourceBlockOr(Blocks.JUKEBOX).setValue(JukeboxBlock.HAS_RECORD, !disc.isEmpty()));
        if (minion.sourceBlockEntity == null) minion.sourceBlockEntity = new CompoundTag();
        if (disc.isEmpty()) {
            minion.sourceBlockEntity.remove(DISC_TAG);
        } else {
            minion.sourceBlockEntity.put(DISC_TAG, disc.save(minion.registryAccess()));
        }
    }

    private void stopSong(ScaryMonstersMinion minion, ItemStack disc) {
        JukeboxSong.fromStack(minion.registryAccess(), disc).ifPresent(song -> {
            ClientboundStopSoundPacket packet = new ClientboundStopSoundPacket(song.value().soundEvent().value().getLocation(), SoundSource.RECORDS);
            for (ServerPlayer player : ((ServerLevel) minion.level()).players()) {
                if (player.distanceToSqr(minion) < 128 * 128) player.connection.send(packet);
            }
        });
    }
}
