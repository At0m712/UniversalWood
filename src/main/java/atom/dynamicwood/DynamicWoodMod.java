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
import atom.dynamicwood.config.DynamicWoodConfig;
import atom.dynamicwood.item.DynamicChestBlockItem;
import atom.dynamicwood.item.DynamicWoodBlockItem;
import atom.dynamicwood.item.DynamicWoodItemGroups;
import atom.dynamicwood.recipe.DynamicWoodCraftingRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;

@Mod(DynamicWoodMod.MOD_ID)
public class DynamicWoodMod {
    public static final String MOD_ID = "dynamicwood";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, MOD_ID);
    public static final DeferredRegister<PoiType> POI_TYPES = DeferredRegister.create(ForgeRegistries.POI_TYPES, MOD_ID);

    public static final RegistryObject<DynamicCraftingTableBlock> CRAFTING_TABLE = BLOCKS.register(
            "crafting_table",
            () -> new DynamicCraftingTableBlock(BlockBehaviour.Properties.copy(Blocks.CRAFTING_TABLE))
    );

    public static final RegistryObject<DynamicBookshelfBlock> BOOKSHELF = BLOCKS.register(
            "bookshelf",
            () -> new DynamicBookshelfBlock(BlockBehaviour.Properties.copy(Blocks.BOOKSHELF))
    );

    public static final RegistryObject<DynamicLadderBlock> LADDER = BLOCKS.register(
            "ladder",
            () -> new DynamicLadderBlock(BlockBehaviour.Properties.copy(Blocks.LADDER))
    );

    public static final RegistryObject<DynamicChestBlock> CHEST = BLOCKS.register(
            "chest",
            () -> new DynamicChestBlock(BlockBehaviour.Properties.copy(Blocks.CHEST))
    );

    public static final RegistryObject<DynamicBeehiveBlock> BEEHIVE = BLOCKS.register(
            "beehive",
            () -> new DynamicBeehiveBlock(BlockBehaviour.Properties.copy(Blocks.BEEHIVE))
    );

    public static final RegistryObject<DynamicBarrelBlock> BARREL = BLOCKS.register(
            "barrel",
            () -> new DynamicBarrelBlock(BlockBehaviour.Properties.copy(Blocks.BARREL))
    );

    public static final RegistryObject<DynamicComposterBlock> COMPOSTER = BLOCKS.register(
            "composter",
            () -> new DynamicComposterBlock(BlockBehaviour.Properties.copy(Blocks.COMPOSTER))
    );

    public static final RegistryObject<DynamicLecternBlock> LECTERN = BLOCKS.register(
            "lectern",
            () -> new DynamicLecternBlock(BlockBehaviour.Properties.copy(Blocks.LECTERN))
    );

    public static final RegistryObject<DynamicWoodBlockItem> CRAFTING_TABLE_ITEM = ITEMS.register(
            "crafting_table",
            () -> new DynamicWoodBlockItem(CRAFTING_TABLE.get(), new Item.Properties())
    );

    public static final RegistryObject<DynamicWoodBlockItem> BOOKSHELF_ITEM = ITEMS.register(
            "bookshelf",
            () -> new DynamicWoodBlockItem(BOOKSHELF.get(), new Item.Properties())
    );

    public static final RegistryObject<DynamicWoodBlockItem> LADDER_ITEM = ITEMS.register(
            "ladder",
            () -> new DynamicWoodBlockItem(LADDER.get(), new Item.Properties())
    );

    public static final RegistryObject<DynamicWoodBlockItem> CHEST_ITEM = ITEMS.register(
            "chest",
            () -> new DynamicChestBlockItem(CHEST.get(), new Item.Properties())
    );

    public static final RegistryObject<DynamicWoodBlockItem> BEEHIVE_ITEM = ITEMS.register(
            "beehive",
            () -> new DynamicWoodBlockItem(BEEHIVE.get(), new Item.Properties())
    );

    public static final RegistryObject<DynamicWoodBlockItem> BARREL_ITEM = ITEMS.register(
            "barrel",
            () -> new DynamicWoodBlockItem(BARREL.get(), new Item.Properties())
    );

    public static final RegistryObject<DynamicWoodBlockItem> COMPOSTER_ITEM = ITEMS.register(
            "composter",
            () -> new DynamicWoodBlockItem(COMPOSTER.get(), new Item.Properties())
    );

    public static final RegistryObject<DynamicWoodBlockItem> LECTERN_ITEM = ITEMS.register(
            "lectern",
            () -> new DynamicWoodBlockItem(LECTERN.get(), new Item.Properties())
    );

    public static final RegistryObject<BlockEntityType<DynamicWoodBlockEntity>> WOOD_BLOCK_ENTITY_TYPE =
            BLOCK_ENTITY_TYPES.register("dynamic_wood", () ->
                    BlockEntityType.Builder.of(DynamicWoodBlockEntity::new,
                            CRAFTING_TABLE.get(), BOOKSHELF.get(), LADDER.get(), COMPOSTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<DynamicChestBlockEntity>> CHEST_BLOCK_ENTITY_TYPE =
            BLOCK_ENTITY_TYPES.register("dynamic_chest", () ->
                    BlockEntityType.Builder.of(DynamicChestBlockEntity::new, CHEST.get()).build(null));

    public static final RegistryObject<BlockEntityType<DynamicBeehiveBlockEntity>> BEEHIVE_BLOCK_ENTITY_TYPE =
            BLOCK_ENTITY_TYPES.register("dynamic_beehive", () ->
                    BlockEntityType.Builder.of(DynamicBeehiveBlockEntity::new, BEEHIVE.get()).build(null));

    public static final RegistryObject<BlockEntityType<DynamicBarrelBlockEntity>> BARREL_BLOCK_ENTITY_TYPE =
            BLOCK_ENTITY_TYPES.register("dynamic_barrel", () ->
                    BlockEntityType.Builder.of(DynamicBarrelBlockEntity::new, BARREL.get()).build(null));

    public static final RegistryObject<BlockEntityType<DynamicLecternBlockEntity>> LECTERN_BLOCK_ENTITY_TYPE =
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

    public static final RegistryObject<RecipeSerializer<DynamicWoodCraftingRecipe>> DYNAMIC_CRAFTING_SERIALIZER =
            RECIPE_SERIALIZERS.register("dynamic_crafting", () -> new SimpleCraftingRecipeSerializer<>(DynamicWoodCraftingRecipe::new));

    public static final RegistryObject<PoiType> BEEHIVE_POI =
            POI_TYPES.register("beehive", () -> new PoiType(Set.copyOf(BEEHIVE.get().getStateDefinition().getPossibleStates()), 0, 1));

    @SuppressWarnings("removal")
    public DynamicWoodMod() {
        LOGGER.info("[UniversalWood] Initializing Forge 1.20.1 mod...");
        DynamicWoodConfig.load();
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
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
        ResourceLocation blockId = new ResourceLocation(woodId.getNamespace(), path);
        Block block = BuiltInRegistries.BLOCK.getOptional(blockId).orElse(null);
        if (block != null) {
            return !block.defaultBlockState().ignitedByLava();
        }
        return false;
    }
}
