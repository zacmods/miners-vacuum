package com.zacmods.minersvacuum;

import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * A small list-backed container used for the filter row. Every filter slot holds at most one item,
 * and changes are reported back to the owning block entity so they get saved.
 */
public class ItemListContainer implements Container {
	private final NonNullList<ItemStack> items;
	private final Runnable onChanged;

	public ItemListContainer(int size, Runnable onChanged) {
		this.items = NonNullList.withSize(size, ItemStack.EMPTY);
		this.onChanged = onChanged;
	}

	/** Client-side copy that is not tied to a block entity. */
	public ItemListContainer(int size) {
		this(size, () -> { });
	}

	public NonNullList<ItemStack> getItems() {
		return items;
	}

	@Override
	public int getContainerSize() {
		return items.size();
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
		stack.limitSize(getMaxStackSize());
		setChanged();
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public void setChanged() {
		onChanged.run();
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public void clearContent() {
		items.clear();
		setChanged();
	}
}
