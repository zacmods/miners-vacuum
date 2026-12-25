package com.zacmods.minersvacuum;

import java.util.List;

import com.mojang.serialization.MapCodec;

import net.minecraft.ChatFormatting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class MinersVacuumBlock extends BaseEntityBlock {
	public static final MapCodec<MinersVacuumBlock> CODEC = simpleCodec(MinersVacuumBlock::new);

	public MinersVacuumBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new MinersVacuumBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide() ? null : createTickerHelper(type, ModContent.MINERS_VACUUM_BLOCK_ENTITY.get(), MinersVacuumBlockEntity::serverTick);
	}

	@Override
	public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!level.isClientSide()) {
			MenuProvider menu = state.getMenuProvider(level, pos);

			if (menu != null) {
				player.openMenu(menu);
			}
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	/**
	 * In survival the loot table drops the box with its contents. Creative mode skips loot tables,
	 * so (like a shulker box) drop a filled box here, or the contents would be lost.
	 */
	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide() && player.isCreative()
				&& level.getBlockEntity(pos) instanceof MinersVacuumBlockEntity box && !box.isCompletelyEmpty()) {
			ItemStack stack = new ItemStack(this);
			stack.applyComponents(box.collectComponents());
			ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
			drop.setDefaultPickUpDelay();
			level.addFreshEntity(drop);
		}

		return super.playerWillDestroy(level, pos, state, player);
	}

	/**
	 * Lists what's inside when hovering over the item, like a shulker box: the first five stacks,
	 * then how many more. (From 1.21.5 the game does this by itself for any item with contents.)
	 */
	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, context, tooltip, flag);
		int shown = 0;
		int total = 0;

		for (ItemStack inside : stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems()) {
			total++;

			if (shown < 5) {
				shown++;
				tooltip.add(Component.translatable("container.shulkerBox.itemCount", inside.getHoverName(), inside.getCount()));
			}
		}

		if (total > shown) {
			tooltip.add(Component.translatable("container.shulkerBox.more", total - shown).withStyle(ChatFormatting.ITALIC));
		}
	}
}
