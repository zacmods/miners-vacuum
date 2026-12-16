package com.zacmods.minersvacuum;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

/**
 * How you get a Miner's Vacuum: sneak and right-click an allay while holding a chest.
 * The allay moves into the chest, one chest is used up, and you get a Miner's Vacuum.
 *
 * Sneaking is required so that handing an allay a chest normally (to make it collect chests)
 * still works as in vanilla.
 */
public final class AllayCapture {
	private AllayCapture() {
	}

	public static InteractionResult onUseEntity(Player player, Level level, InteractionHand hand, Entity entity, EntityHitResult hitResult) {
		if (!(entity instanceof Allay allay) || !player.isShiftKeyDown()) {
			return InteractionResult.PASS;
		}

		ItemStack held = player.getItemInHand(hand);

		if (!held.is(Items.CHEST)) {
			return InteractionResult.PASS;
		}

		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		// Give back whatever the allay was carrying so nothing is lost.
		ItemStack allayItem = allay.getMainHandItem();

		if (!allayItem.isEmpty()) {
			Containers.dropItemStack(level, allay.getX(), allay.getY(), allay.getZ(), allayItem.copy());
		}

		double x = allay.getX();
		double y = allay.getY() + 0.4;
		double z = allay.getZ();

		allay.discard();

		if (!player.isCreative()) {
			held.shrink(1);
		}

		ItemStack box = new ItemStack(ModContent.MINERS_VACUUM_ITEM);

		if (!player.getInventory().add(box)) {
			Containers.dropItemStack(level, player.getX(), player.getY(), player.getZ(), box);
		}

		level.playSound(null, x, y, z, SoundEvents.ALLAY_ITEM_GIVEN, SoundSource.PLAYERS, 1.0F, 1.0F);

		if (level instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 12, 0.3, 0.3, 0.3, 0.0);
		}

		return InteractionResult.SUCCESS;
	}
}
