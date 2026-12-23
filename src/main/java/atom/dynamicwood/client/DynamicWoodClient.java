package atom.dynamicwood.client;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.block.entity.DynamicWoodBlockEntity;
import atom.dynamicwood.block.entity.DynamicWoodHolder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.LecternRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Map;

public class DynamicWoodClient implements ClientModInitializer {
    public static final DynamicWoodModel CRAFTING_TABLE_MODEL = new DynamicWoodModel(DynamicWoodModel.FurnitureType.CRAFTING_TABLE);
    public static final DynamicWoodModel BOOKSHELF_MODEL = new DynamicWoodModel(DynamicWoodModel.FurnitureType.BOOKSHELF);

    public static final Map<Direction, DynamicWoodModel> LADDER_BLOCK_MODELS = Map.of(
            Direction.NORTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.LADDER, Direction.NORTH),
            Direction.EAST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.LADDER, Direction.EAST),
            Direction.SOUTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.LADDER, Direction.SOUTH),
            Direction.WEST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.LADDER, Direction.WEST)
    );
    public static final DynamicWoodModel LADDER_ITEM_MODEL = new DynamicWoodModel(DynamicWoodModel.FurnitureType.LADDER, Direction.NORTH);

    public static final Map<Direction, DynamicWoodModel> BEEHIVE_BLOCK_MODELS = Map.of(
            Direction.NORTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.NORTH, false),
            Direction.EAST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.EAST, false),
            Direction.SOUTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.SOUTH, false),
            Direction.WEST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.WEST, false)
    );
    public static final Map<Direction, DynamicWoodModel> BEEHIVE_HONEY_BLOCK_MODELS = Map.of(
            Direction.NORTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.NORTH, true),
            Direction.EAST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.EAST, true),
            Direction.SOUTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.SOUTH, true),
            Direction.WEST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.WEST, true)
    );
    public static final DynamicWoodModel BEEHIVE_ITEM_MODEL = new DynamicWoodModel(DynamicWoodModel.FurnitureType.BEEHIVE, Direction.NORTH, false);

    public static final Map<Direction, DynamicWoodModel> BARREL_BLOCK_MODELS = Map.of(
            Direction.UP, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.UP, false),
            Direction.DOWN, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.DOWN, false),
            Direction.NORTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.NORTH, false),
            Direction.EAST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.EAST, false),
            Direction.SOUTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.SOUTH, false),
            Direction.WEST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.WEST, false)
    );
    public static final Map<Direction, DynamicWoodModel> BARREL_OPEN_BLOCK_MODELS = Map.of(
            Direction.UP, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.UP, true),
            Direction.DOWN, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.DOWN, true),
            Direction.NORTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.NORTH, true),
            Direction.EAST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.EAST, true),
            Direction.SOUTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.SOUTH, true),
            Direction.WEST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.WEST, true)
    );
    public static final DynamicWoodModel BARREL_ITEM_MODEL = new DynamicWoodModel(DynamicWoodModel.FurnitureType.BARREL, Direction.UP, false);

    public static final Map<Integer, DynamicWoodModel> COMPOSTER_BLOCK_MODELS = Map.of(
            0, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 0),
            1, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 1),
            2, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 2),
            3, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 3),
            4, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 4),
            5, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 5),
            6, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 6),
            7, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 7),
            8, new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 8)
    );
    public static final DynamicWoodModel COMPOSTER_ITEM_MODEL = new DynamicWoodModel(DynamicWoodModel.FurnitureType.COMPOSTER, Direction.NORTH, 0);

    public static final Map<Direction, DynamicWoodModel> LECTERN_BLOCK_MODELS = Map.of(
            Direction.NORTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.LECTERN, Direction.NORTH, 0),
            Direction.EAST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.LECTERN, Direction.EAST, 0),
            Direction.SOUTH, new DynamicWoodModel(DynamicWoodModel.FurnitureType.LECTERN, Direction.SOUTH, 0),
            Direction.WEST, new DynamicWoodModel(DynamicWoodModel.FurnitureType.LECTERN, Direction.WEST, 0)
    );
    public static final DynamicWoodModel LECTERN_ITEM_MODEL = new DynamicWoodModel(DynamicWoodModel.FurnitureType.LECTERN, Direction.NORTH, 0);

    public static final DynamicChestItemModel CHEST_ITEM_MODEL = new DynamicChestItemModel();

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void registerRenderer(
            net.minecraft.world.level.block.entity.BlockEntityType<? extends T> type,
            BlockEntityRendererProvider<T, S> provider
    ) {
        Registry.register(
                BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
                BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type),
                provider
        );
    }

    @Override
    public void onInitializeClient() {
        DynamicWoodMod.LOGGER.info("[UniversalWood] Initializing client renderer and model loading plugins...");

        registerRenderer(DynamicWoodMod.CHEST_BLOCK_ENTITY_TYPE, DynamicChestRenderer::new);
        registerRenderer(DynamicWoodMod.LECTERN_BLOCK_ENTITY_TYPE, LecternRenderer::new);

        BlockColorRegistry.register(List.of(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return WoodColorResolver.getTintArgb(DynamicWoodBlockEntity.DEFAULT_WOOD);
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter world, BlockPos pos) {
                Identifier woodId = DynamicWoodBlockEntity.DEFAULT_WOOD;
                if (world != null && pos != null) {
                    Object renderData = world.getBlockEntityRenderData(pos);
                    if (renderData instanceof Identifier id) {
                        woodId = id;
                    } else {
                        BlockEntity be = world.getBlockEntity(pos);
                        if (be instanceof DynamicWoodHolder holder) {
                            woodId = holder.getWoodType();
                        }
                    }
                }
                return WoodColorResolver.getTintArgb(woodId);
            }
        }), DynamicWoodMod.BEEHIVE, DynamicWoodMod.BARREL, DynamicWoodMod.COMPOSTER, DynamicWoodMod.LECTERN);

        ModelLoadingPlugin.register(pluginContext -> {
            pluginContext.modifyBlockModelAfterBake().register((model, context) -> {
                BlockState state = context.state();
                if (state != null) {
                    Identifier blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
                    if (state.is(DynamicWoodMod.CRAFTING_TABLE)
                            || ("visualworkbench".equals(blockId.getNamespace())
                                && blockId.getPath().contains("dynamicwood")
                                && blockId.getPath().contains("crafting_table"))) {
                        return CRAFTING_TABLE_MODEL;
                    }
                    if (state.is(DynamicWoodMod.BOOKSHELF)) {
                        return BOOKSHELF_MODEL;
                    }
                    if (state.is(DynamicWoodMod.LADDER)) {
                        Direction facing = state.hasProperty(LadderBlock.FACING) ? state.getValue(LadderBlock.FACING) : Direction.NORTH;
                        return LADDER_BLOCK_MODELS.getOrDefault(facing, LADDER_ITEM_MODEL);
                    }
                    if (state.is(DynamicWoodMod.BEEHIVE)) {
                        Direction facing = state.hasProperty(BeehiveBlock.FACING) ? state.getValue(BeehiveBlock.FACING) : Direction.NORTH;
                        boolean honey = state.hasProperty(BeehiveBlock.HONEY_LEVEL) && state.getValue(BeehiveBlock.HONEY_LEVEL) >= BeehiveBlock.MAX_HONEY_LEVELS;
                        return honey
                                ? BEEHIVE_HONEY_BLOCK_MODELS.getOrDefault(facing, BEEHIVE_ITEM_MODEL)
                                : BEEHIVE_BLOCK_MODELS.getOrDefault(facing, BEEHIVE_ITEM_MODEL);
                    }
                    if (state.is(DynamicWoodMod.BARREL)) {
                        Direction facing = state.hasProperty(BarrelBlock.FACING) ? state.getValue(BarrelBlock.FACING) : Direction.UP;
                        boolean open = state.hasProperty(BarrelBlock.OPEN) && state.getValue(BarrelBlock.OPEN);
                        return open
                                ? BARREL_OPEN_BLOCK_MODELS.getOrDefault(facing, BARREL_ITEM_MODEL)
                                : BARREL_BLOCK_MODELS.getOrDefault(facing, BARREL_ITEM_MODEL);
                    }
                    if (state.is(DynamicWoodMod.COMPOSTER)) {
                        int level = state.hasProperty(ComposterBlock.LEVEL) ? state.getValue(ComposterBlock.LEVEL) : 0;
                        return COMPOSTER_BLOCK_MODELS.getOrDefault(level, COMPOSTER_ITEM_MODEL);
                    }
                    if (state.is(DynamicWoodMod.LECTERN)) {
                        Direction facing = state.hasProperty(LecternBlock.FACING) ? state.getValue(LecternBlock.FACING) : Direction.NORTH;
                        return LECTERN_BLOCK_MODELS.getOrDefault(facing, LECTERN_ITEM_MODEL);
                    }
                }
                return model;
            });

            pluginContext.modifyItemModelAfterBake().register((model, context) -> {
                Identifier id = context.itemId();
                if (id != null) {
                    if (id.equals(Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "crafting_table"))) {
                        CRAFTING_TABLE_MODEL.setItemPropertiesFrom(model);
                        return CRAFTING_TABLE_MODEL;
                    }
                    if (id.equals(Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "bookshelf"))) {
                        BOOKSHELF_MODEL.setItemPropertiesFrom(model);
                        return BOOKSHELF_MODEL;
                    }
                    if (id.equals(Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "ladder"))) {
                        LADDER_ITEM_MODEL.setItemPropertiesFrom(model);
                        for (DynamicWoodModel m : LADDER_BLOCK_MODELS.values()) {
                            m.setItemPropertiesFrom(model);
                        }
                        return LADDER_ITEM_MODEL;
                    }
                    if (id.equals(Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "beehive"))) {
                        BEEHIVE_ITEM_MODEL.setItemPropertiesFrom(model);
                        for (DynamicWoodModel m : BEEHIVE_BLOCK_MODELS.values()) {
                            m.setItemPropertiesFrom(model);
                        }
                        for (DynamicWoodModel m : BEEHIVE_HONEY_BLOCK_MODELS.values()) {
                            m.setItemPropertiesFrom(model);
                        }
                        return BEEHIVE_ITEM_MODEL;
                    }
                    if (id.equals(Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "barrel"))) {
                        BARREL_ITEM_MODEL.setItemPropertiesFrom(model);
                        for (DynamicWoodModel m : BARREL_BLOCK_MODELS.values()) {
                            m.setItemPropertiesFrom(model);
                        }
                        for (DynamicWoodModel m : BARREL_OPEN_BLOCK_MODELS.values()) {
                            m.setItemPropertiesFrom(model);
                        }
                        return BARREL_ITEM_MODEL;
                    }
                    if (id.equals(Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "composter"))) {
                        COMPOSTER_ITEM_MODEL.setItemPropertiesFrom(model);
                        for (DynamicWoodModel m : COMPOSTER_BLOCK_MODELS.values()) {
                            m.setItemPropertiesFrom(model);
                        }
                        return COMPOSTER_ITEM_MODEL;
                    }
                    if (id.equals(Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "lectern"))) {
                        LECTERN_ITEM_MODEL.setItemPropertiesFrom(model);
                        for (DynamicWoodModel m : LECTERN_BLOCK_MODELS.values()) {
                            m.setItemPropertiesFrom(model);
                        }
                        return LECTERN_ITEM_MODEL;
                    }
                    if (id.equals(Identifier.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "chest"))) {
                        return CHEST_ITEM_MODEL;
                    }
                }
                return model;
            });
        });

        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new DynamicWoodReloadListener());

        DynamicWoodMod.LOGGER.info("[UniversalWood] Client initialization complete!");
    }
}
