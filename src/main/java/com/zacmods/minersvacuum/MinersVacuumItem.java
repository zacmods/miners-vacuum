package com.zacmods.minersvacuum;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

/**
 * The Miner's Vacuum item. Like a shulker box it can't be put inside other container items
 * (shulker boxes, bundles, or another Miner's Vacuum), so boxes can't be nested.
 */
public class MinersVacuumItem extends BlockItem {
	public MinersVacuumItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public boolean canFitInsideContainerItems() {
		return false;
	}
}
