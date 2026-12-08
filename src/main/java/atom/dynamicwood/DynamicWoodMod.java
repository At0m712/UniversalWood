package atom.dynamicwood;

import atom.dynamicwood.block.DynamicBarrelBlock;
import atom.dynamicwood.block.DynamicBeehiveBlock;
import atom.dynamicwood.block.DynamicBookshelfBlock;
import atom.dynamicwood.block.DynamicChestBlock;
import atom.dynamicwood.block.DynamicComposterBlock;
import atom.dynamicwood.block.DynamicCraftingTableBlock;
import atom.dynamicwood.block.DynamicLadderBlock;
import atom.dynamicwood.block.DynamicLecternBlock;
import atom.dynamicwood.block.entity.DynamicBarrelBlockEntity;
import atom.dynamicwood.block.entity.DynamicBeehiveBlockEntity;
import atom.dynamicwood.block.entity.DynamicChestBlockEntity;
import atom.dynamicwood.block.entity.DynamicLecternBlockEntity;
import atom.dynamicwood.block.entity.DynamicWoodBlockEntity;
import atom.dynamicwood.component.ModDataComponents;
import atom.dynamicwood.config.DynamicWoodConfig;
import atom.dynamicwood.item.DynamicWoodBlockItem;
import atom.dynamicwood.item.DynamicWoodItemGroups;
import atom.dynamicwood.recipe.DynamicWoodCraftingRecipe;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PoiHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DynamicWoodMod implements ModInitializer {
    public static final String MOD_ID = "dynamicwood";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final ResourceKey<Block> CRAFTING_TABLE_BLOCK_KEY = ResourceKey.create(
            Registries.BLOCK,
            Identifier.fromNamespaceAndPath(MOD_ID, "crafting_table")
    );
    public static final ResourceKey<Item> CRAFTING_TABLE_ITEM_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(MOD_ID, "crafting_table")
    );

    public static final ResourceKey<Block> BOOKSHELF_BLOCK_KEY = ResourceKey.create(
            Registries.BLOCK,
            Identifier.fromNamespaceAndPath(MOD_ID, "bookshelf")
    );
    public static final ResourceKey<Item> BOOKSHELF_ITEM_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(MOD_ID, "bookshelf")
    );

    public static final ResourceKey<Block> LADDER_BLOCK_KEY = ResourceKey.create(
            Registries.BLOCK,
            Identifier.fromNamespaceAndPath(MOD_ID, "ladder")
    );
    public static final ResourceKey<Item> LADDER_ITEM_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(MOD_ID, "ladder")
    );

    public static final ResourceKey<Block> CHEST_BLOCK_KEY = ResourceKey.create(
            Registries.BLOCK,
            Identifier.fromNamespaceAndPath(MOD_ID, "chest")
    );
    public static final ResourceKey<Item> CHEST_ITEM_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(MOD_ID, "chest")
    );

    public static final ResourceKey<Block> BEEHIVE_BLOCK_KEY = ResourceKey.create(
            Registries.BLOCK,
            Identifier.fromNamespaceAndPath(MOD_ID, "beehive")
    );
    public static final ResourceKey<Item> BEEHIVE_ITEM_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(MOD_ID, "beehive")
    );

    public static final ResourceKey<Block> BARREL_BLOCK_KEY = ResourceKey.create(
            Registries.BLOCK,
            Identifier.fromNamespaceAndPath(MOD_ID, "barrel")
    );
    public static final ResourceKey<Item> BARREL_ITEM_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(MOD_ID, "barrel")
    );

    public static final ResourceKey<Block> COMPOSTER_BLOCK_KEY = ResourceKey.create(
            Registries.BLOCK,
            Identifier.fromNamespaceAndPath(MOD_ID, "composter")
    );
    public static final ResourceKey<Item> COMPOSTER_ITEM_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(MOD_ID, "composter")
    );

    public static final ResourceKey<Block> LECTERN_BLOCK_KEY = ResourceKey.create(
            Registries.BLOCK,
            Identifier.fromNamespaceAndPath(MOD_ID, "lectern")
    );
    public static final ResourceKey<Item> LECTERN_ITEM_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(MOD_ID, "lectern")
    );

    public static final DynamicCraftingTableBlock CRAFTING_TABLE = Registry.register(
            BuiltInRegistries.BLOCK,
            CRAFTING_TABLE_BLOCK_KEY,
            new DynamicCraftingTableBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE)
                            .setId(CRAFTING_TABLE_BLOCK_KEY)
            )
    );

    public static final DynamicBookshelfBlock BOOKSHELF = Registry.register(
            BuiltInRegistries.BLOCK,
            BOOKSHELF_BLOCK_KEY,
            new DynamicBookshelfBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.BOOKSHELF)
                            .setId(BOOKSHELF_BLOCK_KEY)
            )
    );

    public static final DynamicLadderBlock LADDER = Registry.register(
            BuiltInRegistries.BLOCK,
            LADDER_BLOCK_KEY,
            new DynamicLadderBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.LADDER)
                            .setId(LADDER_BLOCK_KEY)
            )
    );

    public static final DynamicChestBlock CHEST = Registry.register(
            BuiltInRegistries.BLOCK,
            CHEST_BLOCK_KEY,
            new DynamicChestBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.CHEST)
                            .setId(CHEST_BLOCK_KEY)
            )
    );

    public static final DynamicBeehiveBlock BEEHIVE = Registry.register(
            BuiltInRegistries.BLOCK,
            BEEHIVE_BLOCK_KEY,
            new DynamicBeehiveBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.BEEHIVE)
                            .setId(BEEHIVE_BLOCK_KEY)
            )
    );

    public static final DynamicBarrelBlock BARREL = Registry.register(
            BuiltInRegistries.BLOCK,
            BARREL_BLOCK_KEY,
            new DynamicBarrelBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL)
                            .setId(BARREL_BLOCK_KEY)
            )
    );

    public static final DynamicComposterBlock COMPOSTER = Registry.register(
            BuiltInRegistries.BLOCK,
            COMPOSTER_BLOCK_KEY,
            new DynamicComposterBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.COMPOSTER)
                            .setId(COMPOSTER_BLOCK_KEY)
            )
    );

    public static final DynamicLecternBlock LECTERN = Registry.register(
            BuiltInRegistries.BLOCK,
            LECTERN_BLOCK_KEY,
            new DynamicLecternBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.LECTERN)
                            .setId(LECTERN_BLOCK_KEY)
            )
    );

    public static final DynamicWoodBlockItem CRAFTING_TABLE_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            CRAFTING_TABLE_ITEM_KEY,
            new DynamicWoodBlockItem(
                    CRAFTING_TABLE,
                    new Item.Properties().setId(CRAFTING_TABLE_ITEM_KEY)
            )
    );

    public static final DynamicWoodBlockItem BOOKSHELF_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            BOOKSHELF_ITEM_KEY,
            new DynamicWoodBlockItem(
                    BOOKSHELF,
                    new Item.Properties().setId(BOOKSHELF_ITEM_KEY)
            )
    );

    public static final DynamicWoodBlockItem LADDER_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            LADDER_ITEM_KEY,
            new DynamicWoodBlockItem(
                    LADDER,
                    new Item.Properties().setId(LADDER_ITEM_KEY)
            )
    );

    public static final DynamicWoodBlockItem CHEST_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            CHEST_ITEM_KEY,
            new DynamicWoodBlockItem(
                    CHEST,
                    new Item.Properties().setId(CHEST_ITEM_KEY)
            )
    );

    public static final DynamicWoodBlockItem BEEHIVE_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            BEEHIVE_ITEM_KEY,
            new DynamicWoodBlockItem(
                    BEEHIVE,
                    new Item.Properties().setId(BEEHIVE_ITEM_KEY)
            )
    );

    public static final DynamicWoodBlockItem BARREL_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            BARREL_ITEM_KEY,
            new DynamicWoodBlockItem(
                    BARREL,
                    new Item.Properties().setId(BARREL_ITEM_KEY)
            )
    );

    public static final DynamicWoodBlockItem COMPOSTER_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            COMPOSTER_ITEM_KEY,
            new DynamicWoodBlockItem(
                    COMPOSTER,
                    new Item.Properties().setId(COMPOSTER_ITEM_KEY)
            )
    );

    public static final DynamicWoodBlockItem LECTERN_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            LECTERN_ITEM_KEY,
            new DynamicWoodBlockItem(
                    LECTERN,
                    new Item.Properties().setId(LECTERN_ITEM_KEY)
            )
    );

    public static final BlockEntityType<DynamicWoodBlockEntity> WOOD_BLOCK_ENTITY_TYPE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "dynamic_wood"),
            FabricBlockEntityTypeBuilder.create(DynamicWoodBlockEntity::new, CRAFTING_TABLE, BOOKSHELF, LADDER, COMPOSTER).build()
    );

    public static final BlockEntityType<DynamicChestBlockEntity> CHEST_BLOCK_ENTITY_TYPE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "dynamic_chest"),
            FabricBlockEntityTypeBuilder.create(DynamicChestBlockEntity::new, CHEST).build()
    );

    public static final BlockEntityType<DynamicBeehiveBlockEntity> BEEHIVE_BLOCK_ENTITY_TYPE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "dynamic_beehive"),
            FabricBlockEntityTypeBuilder.create(DynamicBeehiveBlockEntity::new, BEEHIVE).build()
    );

    public static final BlockEntityType<DynamicBarrelBlockEntity> BARREL_BLOCK_ENTITY_TYPE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "dynamic_barrel"),
            FabricBlockEntityTypeBuilder.create(DynamicBarrelBlockEntity::new, BARREL).build()
    );

    public static final BlockEntityType<DynamicLecternBlockEntity> LECTERN_BLOCK_ENTITY_TYPE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "dynamic_lectern"),
            FabricBlockEntityTypeBuilder.create(DynamicLecternBlockEntity::new, LECTERN).build()
    );

    public static boolean isSpruce(@Nullable Identifier woodId) {
        if (woodId == null) {
            return false;
        }
        String path = woodId.getPath();
        if (path.startsWith("block/")) {
            path = path.substring(6);
        }
        return woodId.getNamespace().equals("minecraft") && path.equals("spruce_planks");
    }

    public static boolean isOak(@Nullable Identifier woodId) {
        if (woodId == null) {
            return true;
        }
        if (woodId.equals(DynamicWoodBlockEntity.DEFAULT_WOOD)) {
            return true;
        }
        String path = woodId.getPath();
        if (path.startsWith("block/")) {
            path = path.substring(6);
        }
        return woodId.getNamespace().equals("minecraft") && path.equals("oak_planks");
    }

    public static boolean isFireproofWood(@Nullable Identifier woodId) {
        if (woodId == null) {
            return false;
        }
        String path = woodId.getPath();
        if (path.startsWith("block/")) {
            path = path.substring(6);
        }
        if (path.contains("crimson") || path.contains("warped") || path.contains("nether") || woodId.getNamespace().contains("nether")) {
            return true;
        }
        Identifier blockId = Identifier.fromNamespaceAndPath(woodId.getNamespace(), path);
        Block block = BuiltInRegistries.BLOCK.getOptional(blockId).orElse(null);
        if (block != null) {
            return !block.defaultBlockState().ignitedByLava();
        }
        return false;
    }

    @Override
    public void onInitialize() {
        LOGGER.info("[UniversalWood] Initializing common components and registrations...");
        DynamicWoodConfig.load();
        ModDataComponents.initialize();
        DynamicWoodItemGroups.initialize();

        Registry.register(
                BuiltInRegistries.RECIPE_SERIALIZER,
                Identifier.fromNamespaceAndPath(MOD_ID, "dynamic_crafting"),
                DynamicWoodCraftingRecipe.SERIALIZER
        );

        net.fabricmc.fabric.api.registry.FlammableBlockRegistry.getDefaultInstance().add(CRAFTING_TABLE, 5, 20);
        net.fabricmc.fabric.api.registry.FlammableBlockRegistry.getDefaultInstance().add(BOOKSHELF, 30, 20);
        net.fabricmc.fabric.api.registry.FlammableBlockRegistry.getDefaultInstance().add(LADDER, 15, 60);
        net.fabricmc.fabric.api.registry.FlammableBlockRegistry.getDefaultInstance().add(BEEHIVE, 5, 20);
        net.fabricmc.fabric.api.registry.FlammableBlockRegistry.getDefaultInstance().add(COMPOSTER, 5, 20);
        net.fabricmc.fabric.api.registry.FlammableBlockRegistry.getDefaultInstance().add(LECTERN, 30, 20);

        PoiHelper.register(Identifier.fromNamespaceAndPath(MOD_ID, "beehive"), 0, 1, BEEHIVE);

        LOGGER.info("[UniversalWood] Successfully initialized!");
    }
}
