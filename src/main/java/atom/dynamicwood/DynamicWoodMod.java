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
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.jetbrains.annotations.Nullable;

public class DynamicWoodMod implements ModInitializer {
    public static final String MOD_ID = "dynamicwood";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final DynamicCraftingTableBlock CRAFTING_TABLE = Registry.register(
            BuiltInRegistries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "crafting_table"),
            new DynamicCraftingTableBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE))
    );

    public static final DynamicBookshelfBlock BOOKSHELF = Registry.register(
            BuiltInRegistries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "bookshelf"),
            new DynamicBookshelfBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BOOKSHELF))
    );

    public static final DynamicLadderBlock LADDER = Registry.register(
            BuiltInRegistries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "ladder"),
            new DynamicLadderBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LADDER))
    );

    public static final DynamicChestBlock CHEST = Registry.register(
            BuiltInRegistries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "chest"),
            new DynamicChestBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CHEST))
    );

    public static final DynamicBeehiveBlock BEEHIVE = Registry.register(
            BuiltInRegistries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "beehive"),
            new DynamicBeehiveBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEEHIVE))
    );

    public static final DynamicBarrelBlock BARREL = Registry.register(
            BuiltInRegistries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "barrel"),
            new DynamicBarrelBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL))
    );

    public static final DynamicComposterBlock COMPOSTER = Registry.register(
            BuiltInRegistries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "composter"),
            new DynamicComposterBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.COMPOSTER))
    );

    public static final DynamicLecternBlock LECTERN = Registry.register(
            BuiltInRegistries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "lectern"),
            new DynamicLecternBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LECTERN))
    );

    public static final DynamicWoodBlockItem CRAFTING_TABLE_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "crafting_table"),
            new DynamicWoodBlockItem(CRAFTING_TABLE, new Item.Properties())
    );

    public static final DynamicWoodBlockItem BOOKSHELF_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "bookshelf"),
            new DynamicWoodBlockItem(BOOKSHELF, new Item.Properties())
    );

    public static final DynamicWoodBlockItem LADDER_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "ladder"),
            new DynamicWoodBlockItem(LADDER, new Item.Properties())
    );

    public static final DynamicWoodBlockItem CHEST_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "chest"),
            new DynamicWoodBlockItem(CHEST, new Item.Properties())
    );

    public static final DynamicWoodBlockItem BEEHIVE_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "beehive"),
            new DynamicWoodBlockItem(BEEHIVE, new Item.Properties())
    );

    public static final DynamicWoodBlockItem BARREL_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "barrel"),
            new DynamicWoodBlockItem(BARREL, new Item.Properties())
    );

    public static final DynamicWoodBlockItem COMPOSTER_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "composter"),
            new DynamicWoodBlockItem(COMPOSTER, new Item.Properties())
    );

    public static final DynamicWoodBlockItem LECTERN_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "lectern"),
            new DynamicWoodBlockItem(LECTERN, new Item.Properties())
    );

    public static final BlockEntityType<DynamicWoodBlockEntity> WOOD_BLOCK_ENTITY_TYPE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "dynamic_wood"),
            FabricBlockEntityTypeBuilder.create(DynamicWoodBlockEntity::new, CRAFTING_TABLE, BOOKSHELF, LADDER, COMPOSTER).build()
    );

    public static final BlockEntityType<DynamicChestBlockEntity> CHEST_BLOCK_ENTITY_TYPE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "dynamic_chest"),
            FabricBlockEntityTypeBuilder.create(DynamicChestBlockEntity::new, CHEST).build()
    );

    public static final BlockEntityType<DynamicBeehiveBlockEntity> BEEHIVE_BLOCK_ENTITY_TYPE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "dynamic_beehive"),
            FabricBlockEntityTypeBuilder.create(DynamicBeehiveBlockEntity::new, BEEHIVE).build()
    );

    public static final BlockEntityType<DynamicBarrelBlockEntity> BARREL_BLOCK_ENTITY_TYPE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "dynamic_barrel"),
            FabricBlockEntityTypeBuilder.create(DynamicBarrelBlockEntity::new, BARREL).build()
    );

    public static final BlockEntityType<DynamicLecternBlockEntity> LECTERN_BLOCK_ENTITY_TYPE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "dynamic_lectern"),
            FabricBlockEntityTypeBuilder.create(DynamicLecternBlockEntity::new, LECTERN).build()
    );

    public static boolean isSpruce(@Nullable ResourceLocation woodId) {
        if (woodId == null) {
            return false;
        }
        String path = woodId.getPath();
        if (path.startsWith("block/")) {
            path = path.substring(6);
        }
        return woodId.getNamespace().equals("minecraft") && path.equals("spruce_planks");
    }

    public static boolean isOak(@Nullable ResourceLocation woodId) {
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

    public static boolean isFireproofWood(@Nullable ResourceLocation woodId) {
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
        ResourceLocation blockId = ResourceLocation.fromNamespaceAndPath(woodId.getNamespace(), path);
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
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "dynamic_crafting"),
                new SimpleCraftingRecipeSerializer<>(DynamicWoodCraftingRecipe::new)
        );

        FlammableBlockRegistry.getDefaultInstance().add(CRAFTING_TABLE, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(BOOKSHELF, 30, 20);
        FlammableBlockRegistry.getDefaultInstance().add(LADDER, 15, 60);
        FlammableBlockRegistry.getDefaultInstance().add(BEEHIVE, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(COMPOSTER, 5, 20);
        FlammableBlockRegistry.getDefaultInstance().add(LECTERN, 30, 20);

        PointOfInterestHelper.register(ResourceLocation.fromNamespaceAndPath(MOD_ID, "beehive"), 0, 1, BEEHIVE);

        LOGGER.info("[UniversalWood] Successfully initialized!");
    }
}
