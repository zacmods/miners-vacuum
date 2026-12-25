package com.zacmods.minersvacuum;

import java.util.Set;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Everything the mod registers: the block, its item, its block entity type and its menu type.
 */
public final class ModContent {
	private ModContent() {
	}

	private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MinersVacuum.MOD_ID);
	private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MinersVacuum.MOD_ID);
	private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(MinersVacuum.MOD_ID);
	private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MinersVacuum.MOD_ID);
	private static final DeferredRegister<MenuType<?>> MENUS =
			DeferredRegister.create(Registries.MENU, MinersVacuum.MOD_ID);

	// Copies the chest's strength, map colour, sounds and flammability.
	public static final DeferredBlock<MinersVacuumBlock> MINERS_VACUUM = BLOCKS.registerBlock(
			"miners_vacuum", MinersVacuumBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.CHEST));

	// Stacks to 1 and can't be put inside container items, like a shulker box. (Block items take their name from the block by
	// themselves before 1.21.2.)
	public static final DeferredItem<MinersVacuumItem> MINERS_VACUUM_ITEM = ITEMS.registerItem(
			"miners_vacuum",
			properties -> new MinersVacuumItem(MINERS_VACUUM.get(), properties),
			new Item.Properties().stacksTo(1));

	/** The filter row, stored on the item when a box is picked up. */
	public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> FILTER_COMPONENT =
			COMPONENTS.registerComponentType("filter", builder -> builder
					.persistent(ItemContainerContents.CODEC)
					.networkSynchronized(ItemContainerContents.STREAM_CODEC));

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MinersVacuumBlockEntity>> MINERS_VACUUM_BLOCK_ENTITY =
			BLOCK_ENTITIES.register("miners_vacuum",
					() -> new BlockEntityType<>(MinersVacuumBlockEntity::new, Set.of(MINERS_VACUUM.get()), null));

	public static final DeferredHolder<MenuType<?>, MenuType<MinersVacuumMenu>> MINERS_VACUUM_MENU =
			MENUS.register("miners_vacuum", () -> new MenuType<>(MinersVacuumMenu::new, FeatureFlags.VANILLA_SET));

	public static void register(IEventBus modBus) {
		COMPONENTS.register(modBus);
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		BLOCK_ENTITIES.register(modBus);
		MENUS.register(modBus);
	}
}
