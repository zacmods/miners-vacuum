package com.zacmods.minersvacuum;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Menu layout (slot indexes):
 * <ul>
 *   <li>0-26: storage (3 rows)</li>
 *   <li>27-35: filter (1 row of display-only "ghost" slots)</li>
 *   <li>36-71: player inventory and hotbar</li>
 * </ul>
 *
 * <p>Clicking a filter slot with an item sets it to a one-item copy (your item is not used up).
 * Clicking it with an empty hand, or shift-clicking it, clears it.
 */
public class MinersVacuumMenu extends AbstractContainerMenu {
	public static final int STORAGE_START = 0;
	public static final int STORAGE_END = STORAGE_START + MinersVacuumBlockEntity.STORAGE_SIZE;
	public static final int FILTER_START = STORAGE_END;
	public static final int FILTER_END = FILTER_START + MinersVacuumBlockEntity.FILTER_SIZE;
	public static final int INVENTORY_START = FILTER_END;
	public static final int INVENTORY_END = INVENTORY_START + 36;

	// Pixel layout, shared with the screen.
	public static final int SLOT_X = 8;
	public static final int STORAGE_Y = 18;
	public static final int FILTER_Y = 84;
	public static final int INVENTORY_Y = 115;
	public static final int IMAGE_HEIGHT = 197;
	private static final int SLOT_SIZE = 18;

	private final Container storage;
	private final Container filter;

	// Client-side constructor: the server fills in the real contents.
	public MinersVacuumMenu(int containerId, Inventory inventory) {
		this(containerId, inventory,
				new SimpleContainer(MinersVacuumBlockEntity.STORAGE_SIZE),
				new ItemListContainer(MinersVacuumBlockEntity.FILTER_SIZE));
	}

	// Server-side constructor.
	public MinersVacuumMenu(int containerId, Inventory inventory, Container storage, Container filter) {
		super(ModContent.MINERS_VACUUM_MENU.get(), containerId);
		checkContainerSize(storage, MinersVacuumBlockEntity.STORAGE_SIZE);
		checkContainerSize(filter, MinersVacuumBlockEntity.FILTER_SIZE);
		this.storage = storage;
		this.filter = filter;

		storage.startOpen(inventory.player);

		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new StorageSlot(storage, col + row * 9,
						SLOT_X + col * SLOT_SIZE, STORAGE_Y + row * SLOT_SIZE));
			}
		}

		for (int col = 0; col < 9; col++) {
			this.addSlot(new FilterSlot(filter, col, SLOT_X + col * SLOT_SIZE, FILTER_Y));
		}

		// Player inventory (3 rows), then the hotbar 4 pixels lower.
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(inventory, col + row * 9 + 9, SLOT_X + col * SLOT_SIZE, INVENTORY_Y + row * SLOT_SIZE));
			}
		}

		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(inventory, col, SLOT_X + col * SLOT_SIZE, INVENTORY_Y + 3 * SLOT_SIZE + 4));
		}
	}

	private static boolean isFilterSlot(int slotId) {
		return slotId >= FILTER_START && slotId < FILTER_END;
	}

	@Override
	public void clicked(int slotId, int clickData, ClickType clickType, Player player) {
		if (isFilterSlot(slotId)) {
			Slot slot = this.slots.get(slotId);

			if (clickType == ClickType.PICKUP) {
				ItemStack carried = this.getCarried();
				slot.set(carried.isEmpty() ? ItemStack.EMPTY : carried.copyWithCount(1));
			} else if (clickType == ClickType.QUICK_MOVE) {
				slot.set(ItemStack.EMPTY);
			}

			// Every other kind of click (number keys, dragging, throwing, ...) does nothing here.
			return;
		}

		super.clicked(slotId, clickData, clickType, player);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		if (isFilterSlot(slotIndex)) {
			return ItemStack.EMPTY;
		}

		Slot slot = this.slots.get(slotIndex);

		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}

		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();

		if (slotIndex < STORAGE_END) {
			// Storage -> player inventory.
			if (!this.moveItemStackTo(stack, INVENTORY_START, INVENTORY_END, true)) {
				return ItemStack.EMPTY;
			}
		} else {
			// Player inventory -> storage (never into the filter row).
			if (!this.moveItemStackTo(stack, STORAGE_START, STORAGE_END, false)) {
				return ItemStack.EMPTY;
			}
		}

		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}

		return original;
	}

	@Override
	public boolean canTakeItemForPickAll(ItemStack carried, Slot slot) {
		return slot.container != this.filter && super.canTakeItemForPickAll(carried, slot);
	}

	@Override
	public boolean stillValid(Player player) {
		return this.storage.stillValid(player);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		this.storage.stopOpen(player);
	}

	/** A storage slot that refuses shulker boxes and other Miner's Vacuums, like a shulker box slot. */
	static class StorageSlot extends Slot {
		StorageSlot(Container container, int index, int x, int y) {
			super(container, index, x, y);
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return MinersVacuumBlockEntity.canStore(stack);
		}
	}

	/** A display-only slot: it can't be taken from or placed into the normal way. */
	static class FilterSlot extends Slot {
		FilterSlot(Container container, int index, int x, int y) {
			super(container, index, x, y);
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return false;
		}

		@Override
		public boolean mayPickup(Player player) {
			return false;
		}

		@Override
		public int getMaxStackSize() {
			return 1;
		}
	}
}
