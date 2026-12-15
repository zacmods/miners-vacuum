package com.allaybox;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Allay Box: a 27-slot chest that pulls in loose items around it.
 *
 * <p>The block entity itself is the 27-slot storage {@link Container}, so hoppers, comparators and
 * other mods see only the storage. The 9 filter slots live in a separate {@link ItemListContainer}
 * and only hold one-item display copies.
 */
public class AllayBoxBlockEntity extends BlockEntity implements Container, MenuProvider {
	public static final int STORAGE_SIZE = 27;
	public static final int FILTER_SIZE = 9;

	/** How far (in blocks, in every direction) the box reaches for items. */
	public static final double RADIUS = 8.0;
	/** Items closer than this to the centre of the box are put inside. */
	private static final double COLLECT_DISTANCE = 1.3;
	/** Speed items are pulled at, in blocks per tick. */
	private static final double PULL_SPEED = 0.35;
	/** The box scans every this many ticks. */
	private static final int SCAN_INTERVAL = 2;

	private final NonNullList<ItemStack> items = NonNullList.withSize(STORAGE_SIZE, ItemStack.EMPTY);
	private final ItemListContainer filter = new ItemListContainer(FILTER_SIZE, this::setChanged);

	private int tickCounter = 0;
	private int soundCooldown = 0;

	public AllayBoxBlockEntity(BlockPos pos, BlockState state) {
		super(ModContent.ALLAY_BOX_BLOCK_ENTITY, pos, state);
	}

	public Container getFilter() {
		return filter;
	}

	// ---------------------------------------------------------------- vacuum

	public static void serverTick(Level level, BlockPos pos, BlockState state, AllayBoxBlockEntity box) {
		if (box.soundCooldown > 0) {
			box.soundCooldown--;
		}

		if (++box.tickCounter % SCAN_INTERVAL != 0) {
			return;
		}

		// A redstone signal pauses the box, just like a hopper.
		if (level.hasNeighborSignal(pos)) {
			return;
		}

		Vec3 center = Vec3.atCenterOf(pos);
		AABB area = new AABB(pos).inflate(RADIUS);
		// Items with a pickup delay (just thrown by a player, or display items that can never be
		// picked up) are left alone until they become collectable.
		List<ItemEntity> nearby = level.getEntitiesOfClass(ItemEntity.class, area,
				e -> e.isAlive() && !e.hasPickUpDelay());

		boolean collectedSomething = false;

		for (ItemEntity itemEntity : nearby) {
			ItemStack stack = itemEntity.getItem();

			if (stack.isEmpty() || !box.matchesFilter(stack) || !box.hasRoomFor(stack)) {
				continue;
			}

			Vec3 toBox = center.subtract(itemEntity.position());

			if (toBox.length() <= COLLECT_DISTANCE) {
				ItemStack remainder = box.insert(stack.copy());

				if (remainder.getCount() != stack.getCount()) {
					collectedSomething = true;
				}

				if (remainder.isEmpty()) {
					itemEntity.discard();
				} else {
					itemEntity.setItem(remainder);
				}
			} else {
				// Pull the item toward the box. A small upward nudge keeps it from dragging along
				// the ground. push() also tells clients about the new velocity right away.
				Vec3 wanted = toBox.normalize().scale(PULL_SPEED).add(0.0, 0.05, 0.0);
				Vec3 current = itemEntity.getDeltaMovement();
				itemEntity.push(wanted.x - current.x, wanted.y - current.y, wanted.z - current.z);
			}
		}

		if (collectedSomething && box.soundCooldown == 0) {
			level.playSound(null, pos, SoundEvents.ALLAY_ITEM_TAKEN, SoundSource.BLOCKS, 0.35F,
					0.9F + level.getRandom().nextFloat() * 0.3F);
			box.soundCooldown = 10;
		}
	}

	/** True if the filter is empty, or the item matches one of the filter slots (by item type). */
	public boolean matchesFilter(ItemStack stack) {
		boolean filterEmpty = true;

		for (int i = 0; i < FILTER_SIZE; i++) {
			ItemStack wanted = filter.getItem(i);

			if (wanted.isEmpty()) {
				continue;
			}

			filterEmpty = false;

			if (ItemStack.isSameItem(wanted, stack)) {
				return true;
			}
		}

		return filterEmpty;
	}

	private boolean hasRoomFor(ItemStack stack) {
		for (ItemStack existing : items) {
			if (existing.isEmpty()) {
				return true;
			}

			if (ItemStack.isSameItemSameComponents(existing, stack)
					&& existing.getCount() < Math.min(existing.getMaxStackSize(), getMaxStackSize())) {
				return true;
			}
		}

		return false;
	}

	/** Puts as much of the stack as fits into storage and returns what didn't fit. */
	private ItemStack insert(ItemStack stack) {
		// First top up stacks of the same item, then use empty slots.
		for (int i = 0; i < STORAGE_SIZE && !stack.isEmpty(); i++) {
			ItemStack existing = items.get(i);

			if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, stack)) {
				int limit = Math.min(existing.getMaxStackSize(), getMaxStackSize());
				int moved = Math.min(stack.getCount(), limit - existing.getCount());

				if (moved > 0) {
					existing.grow(moved);
					stack.shrink(moved);
				}
			}
		}

		for (int i = 0; i < STORAGE_SIZE && !stack.isEmpty(); i++) {
			if (items.get(i).isEmpty()) {
				int limit = Math.min(stack.getMaxStackSize(), getMaxStackSize());
				items.set(i, stack.split(limit));
			}
		}

		setChanged();
		return stack;
	}

	// ---------------------------------------------------------------- saving

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		ContainerHelper.saveAllItems(output.child("Filter"), filter.getItems());
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items.clear();
		filter.getItems().clear();
		ContainerHelper.loadAllItems(input, items);
		ContainerHelper.loadAllItems(input.childOrEmpty("Filter"), filter.getItems());
	}

	// ---------------------------------------------------------------- menu

	@Override
	public Component getDisplayName() {
		return Component.translatable("block.allaybox.allay_box");
	}

	@Override
	public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
		return new AllayBoxMenu(containerId, inventory, this, filter);
	}

	// ---------------------------------------------------------------- Container (storage only)

	@Override
	public int getContainerSize() {
		return STORAGE_SIZE;
	}

	@Override
	public boolean isEmpty() {
		for (ItemStack stack : items) {
			if (!stack.isEmpty()) {
				return false;
			}
		}

		return true;
	}

	@Override
	public ItemStack getItem(int slot) {
		return items.get(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int count) {
		ItemStack result = ContainerHelper.removeItem(items, slot, count);

		if (!result.isEmpty()) {
			setChanged();
		}

		return result;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return ContainerHelper.takeItem(items, slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		items.set(slot, stack);
		stack.limitSize(getMaxStackSize(stack));
		setChanged();
	}

	@Override
	public boolean stillValid(Player player) {
		return Container.stillValidBlockEntity(this, player);
	}

	@Override
	public void clearContent() {
		items.clear();
		setChanged();
	}
}
