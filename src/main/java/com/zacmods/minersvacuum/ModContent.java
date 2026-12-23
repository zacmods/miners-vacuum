package com.zacmods.minersvacuum;

import java.util.Set;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Everything the mod registers: the block, its item, its block entity type and its menu type.
 */
public final class ModContent {
	private ModContent() {
	}

	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MinersVacuum.MOD_ID);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MinersVacuum.MOD_ID);
	private static final DeferredRegister<DataComponentType<?>> COMPONENTS =
			DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MinersVacuum.MOD_ID);
	private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MinersVacuum.MOD_ID);
	private static final DeferredRegister<MenuType<?>> MENUS =
			DeferredRegister.create(Registries.MENU, MinersVacuum.MOD_ID);

	// Copies the chest's strength, map colour, sounds and flammability.
	public static final RegistryObject<MinersVacuumBlock> MINERS_VACUUM = BLOCKS.register("miners_vacuum",
			() -> new MinersVacuumBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CHEST).setId(BLOCKS.key("miners_vacuum"))));

	// Stacks to 1 and can't be put inside container items, like a shulker box.
	public static final RegistryObject<MinersVacuumItem> MINERS_VACUUM_ITEM = ITEMS.register("miners_vacuum",
			() -> new MinersVacuumItem(MINERS_VACUUM.get(), new Item.Properties()
					.setId(ITEMS.key("miners_vacuum"))
					.stacksTo(1)
					.useBlockDescriptionPrefix()));

	/** The filter row, stored on the item when a box is picked up. */
	public static final RegistryObject<DataComponentType<ItemContainerContents>> FILTER_COMPONENT =
			COMPONENTS.register("filter", () -> DataComponentType.<ItemContainerContents>builder()
					.persistent(ItemContainerContents.CODEC)
					.networkSynchronized(ItemContainerContents.STREAM_CODEC)
					.build());

	public static final RegistryObject<BlockEntityType<MinersVacuumBlockEntity>> MINERS_VACUUM_BLOCK_ENTITY =
			BLOCK_ENTITIES.register("miners_vacuum",
					() -> new BlockEntityType<>(MinersVacuumBlockEntity::new, Set.of(MINERS_VACUUM.get())));

	public static final RegistryObject<MenuType<MinersVacuumMenu>> MINERS_VACUUM_MENU =
			MENUS.register("miners_vacuum", () -> new MenuType<>(MinersVacuumMenu::new, FeatureFlags.VANILLA_SET));

	public static void register(BusGroup modBus) {
		COMPONENTS.register(modBus);
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		BLOCK_ENTITIES.register(modBus);
		MENUS.register(modBus);
	}
}
