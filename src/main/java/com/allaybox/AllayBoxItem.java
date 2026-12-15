package com.allaybox;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

/**
 * The Allay Box item. Like a shulker box it can't be put inside other container items
 * (shulker boxes, bundles, or another Allay Box), so boxes can't be nested.
 */
public class AllayBoxItem extends BlockItem {
	public AllayBoxItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public boolean canFitInsideContainerItems() {
		return false;
	}
}
