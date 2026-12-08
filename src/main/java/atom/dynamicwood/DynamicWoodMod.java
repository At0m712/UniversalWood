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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;

@Mod(DynamicWoodMod.MOD_ID)
public class DynamicWoodMod {
    public static final String MOD_ID = "dynamicwood";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MOD_ID);
    public static final DeferredRegister<PoiType> POI_TYPES = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, MOD_ID);

    public static final DeferredBlock<DynamicCraftingTableBlock> CRAFTING_TABLE = BLOCKS.register(
            "crafting_table",
            () -> new DynamicCraftingTableBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE))
    );

    public static final DeferredBlock<DynamicBookshelfBlock> BOOKSHELF = BLOCKS.register(
            "bookshelf",
            () -> new DynamicBookshelfBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BOOKSHELF))
    );

    public static final DeferredBlock<DynamicLadderBlock> LADDER = BLOCKS.register(
            "ladder",
            () -> new DynamicLadderBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LADDER))
    );

    public static final DeferredBlock<DynamicChestBlock> CHEST = BLOCKS.register(
            "chest",
            () -> new DynamicChestBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CHEST))
    );

    public static final DeferredBlock<DynamicBeehiveBlock> BEEHIVE = BLOCKS.register(
            "beehive",
            () -> new DynamicBeehiveBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEEHIVE))
    );

    public static final DeferredBlock<DynamicBarrelBlock> BARREL = BLOCKS.register(
            "barrel",
            () -> new DynamicBarrelBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL))
    );

    public static final DeferredBlock<DynamicComposterBlock> COMPOSTER = BLOCKS.register(
            "composter",
            () -> new DynamicComposterBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.COMPOSTER))
    );

    public static final DeferredBlock<DynamicLecternBlock> LECTERN = BLOCKS.register(
            "lectern",
            () -> new DynamicLecternBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LECTERN))
    );

    public static final DeferredItem<DynamicWoodBlockItem> CRAFTING_TABLE_ITEM = ITEMS.register(
            "crafting_table",
            () -> new DynamicWoodBlockItem(CRAFTING_TABLE.get(), new Item.Properties())
    );

    public static final DeferredItem<DynamicWoodBlockItem> BOOKSHELF_ITEM = ITEMS.register(
            "bookshelf",
            () -> new DynamicWoodBlockItem(BOOKSHELF.get(), new Item.Properties())
    );

    public static final DeferredItem<DynamicWoodBlockItem> LADDER_ITEM = ITEMS.register(
            "ladder",
            () -> new DynamicWoodBlockItem(LADDER.get(), new Item.Properties())
    );

    public static final DeferredItem<DynamicWoodBlockItem> CHEST_ITEM = ITEMS.register(
            "chest",
            () -> new DynamicWoodBlockItem(CHEST.get(), new Item.Properties())
    );

    public static final DeferredItem<DynamicWoodBlockItem> BEEHIVE_ITEM = ITEMS.register(
            "beehive",
            () -> new DynamicWoodBlockItem(BEEHIVE.get(), new Item.Properties())
    );

    public static final DeferredItem<DynamicWoodBlockItem> BARREL_ITEM = ITEMS.register(
            "barrel",
            () -> new DynamicWoodBlockItem(BARREL.get(), new Item.Properties())
    );

    public static final DeferredItem<DynamicWoodBlockItem> COMPOSTER_ITEM = ITEMS.register(
            "composter",
            () -> new DynamicWoodBlockItem(COMPOSTER.get(), new Item.Properties())
    );

    public static final DeferredItem<DynamicWoodBlockItem> LECTERN_ITEM = ITEMS.register(
            "lectern",
            () -> new DynamicWoodBlockItem(LECTERN.get(), new Item.Properties())
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DynamicWoodBlockEntity>> WOOD_BLOCK_ENTITY_TYPE =
            BLOCK_ENTITY_TYPES.register("dynamic_wood", () ->
                    BlockEntityType.Builder.of(DynamicWoodBlockEntity::new,
                            CRAFTING_TABLE.get(), BOOKSHELF.get(), LADDER.get(), COMPOSTER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DynamicChestBlockEntity>> CHEST_BLOCK_ENTITY_TYPE =
            BLOCK_ENTITY_TYPES.register("dynamic_chest", () ->
                    BlockEntityType.Builder.of(DynamicChestBlockEntity::new, CHEST.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DynamicBeehiveBlockEntity>> BEEHIVE_BLOCK_ENTITY_TYPE =
            BLOCK_ENTITY_TYPES.register("dynamic_beehive", () ->
                    BlockEntityType.Builder.of(DynamicBeehiveBlockEntity::new, BEEHIVE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DynamicBarrelBlockEntity>> BARREL_BLOCK_ENTITY_TYPE =
            BLOCK_ENTITY_TYPES.register("dynamic_barrel", () ->
                    BlockEntityType.Builder.of(DynamicBarrelBlockEntity::new, BARREL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DynamicLecternBlockEntity>> LECTERN_BLOCK_ENTITY_TYPE =
            BLOCK_ENTITY_TYPES.register("dynamic_lectern", () ->
                    BlockEntityType.Builder.of(DynamicLecternBlockEntity::new, LECTERN.get()).build(null));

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

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DynamicWoodCraftingRecipe>> DYNAMIC_CRAFTING_SERIALIZER =
            RECIPE_SERIALIZERS.register("dynamic_crafting", () -> new SimpleCraftingRecipeSerializer<>(DynamicWoodCraftingRecipe::new));

    public static final DeferredHolder<PoiType, PoiType> BEEHIVE_POI =
            POI_TYPES.register("beehive", () -> new PoiType(Set.copyOf(BEEHIVE.get().getStateDefinition().getPossibleStates()), 0, 1));

    public DynamicWoodMod(IEventBus modEventBus) {
        LOGGER.info("[UniversalWood] Initializing NeoForge mod...");
        DynamicWoodConfig.load();
        ModDataComponents.register(modEventBus);
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITY_TYPES.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        POI_TYPES.register(modEventBus);
        DynamicWoodItemGroups.register(modEventBus);
        LOGGER.info("[UniversalWood] Successfully registered!");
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
}
