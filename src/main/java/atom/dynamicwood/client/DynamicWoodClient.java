package atom.dynamicwood.client;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.block.entity.DynamicWoodBlockEntity;
import atom.dynamicwood.block.entity.DynamicWoodHolder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.entity.BlockEntity;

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

    @Override
    public void onInitializeClient() {
        DynamicWoodMod.LOGGER.info("[UniversalWood] Initializing client renderer and model loading plugins...");

        BlockEntityRendererRegistry.register(DynamicWoodMod.CHEST_BLOCK_ENTITY_TYPE, DynamicChestRenderer::new);

        BuiltinItemRendererRegistry.INSTANCE.register(
                DynamicWoodMod.CHEST_ITEM,
                (stack, mode, matrices, vertexConsumers, light, overlay) ->
                        DynamicChestRenderer.renderItem(stack, matrices, vertexConsumers, light, overlay)
        );

        ColorProviderRegistry.BLOCK.register((state, world, pos, tintIndex) -> {
            if (tintIndex != 0) return -1;
            ResourceLocation woodId = DynamicWoodBlockEntity.DEFAULT_WOOD;
            if (world != null && pos != null) {
                Object renderData = world.getBlockEntityRenderData(pos);
                if (renderData instanceof ResourceLocation id) {
                    woodId = id;
                } else {
                    BlockEntity be = world.getBlockEntity(pos);
                    if (be instanceof DynamicWoodHolder holder) {
                        woodId = holder.getWoodType();
                    }
                }
            }
            return WoodColorResolver.getTintArgb(woodId);
        }, DynamicWoodMod.BEEHIVE, DynamicWoodMod.BARREL);

        ModelLoadingPlugin.register(pluginContext -> {
            pluginContext.modifyModelAfterBake().register((model, context) -> {
                ModelResourceLocation topId = context.topLevelId();
                if (topId != null) {
                    ResourceLocation id = topId.id();
                    String variant = topId.getVariant();
                    boolean isItem = "inventory".equals(variant);

                    if (id.equals(ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "crafting_table"))) {
                        if (isItem) CRAFTING_TABLE_MODEL.setTransformsFrom(model);
                        return CRAFTING_TABLE_MODEL;
                    }
                    if (id.equals(ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "bookshelf"))) {
                        if (isItem) BOOKSHELF_MODEL.setTransformsFrom(model);
                        return BOOKSHELF_MODEL;
                    }
                    if (id.equals(ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "ladder"))) {
                        if (isItem) {
                            LADDER_ITEM_MODEL.setTransformsFrom(model);
                            return LADDER_ITEM_MODEL;
                        }
                        Direction facing = parseFacing(variant);
                        return LADDER_BLOCK_MODELS.getOrDefault(facing, LADDER_ITEM_MODEL);
                    }
                    if (id.equals(ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "beehive"))) {
                        if (isItem) {
                            BEEHIVE_ITEM_MODEL.setTransformsFrom(model);
                            return BEEHIVE_ITEM_MODEL;
                        }
                        Direction facing = parseFacing(variant);
                        boolean honey = variant.contains("honey_level=5");
                        return honey
                                ? BEEHIVE_HONEY_BLOCK_MODELS.getOrDefault(facing, BEEHIVE_ITEM_MODEL)
                                : BEEHIVE_BLOCK_MODELS.getOrDefault(facing, BEEHIVE_ITEM_MODEL);
                    }
                    if (id.equals(ResourceLocation.fromNamespaceAndPath(DynamicWoodMod.MOD_ID, "barrel"))) {
                        if (isItem) {
                            BARREL_ITEM_MODEL.setTransformsFrom(model);
                            return BARREL_ITEM_MODEL;
                        }
                        Direction facing = parseFacing(variant);
                        boolean open = variant.contains("open=true");
                        return open
                                ? BARREL_OPEN_BLOCK_MODELS.getOrDefault(facing, BARREL_ITEM_MODEL)
                                : BARREL_BLOCK_MODELS.getOrDefault(facing, BARREL_ITEM_MODEL);
                    }
                }
                return model;
            });
        });

        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new DynamicWoodReloadListener());

        DynamicWoodMod.LOGGER.info("[UniversalWood] Client initialization complete!");
    }

    private static Direction parseFacing(String variant) {
        if (variant.contains("facing=up")) return Direction.UP;
        if (variant.contains("facing=down")) return Direction.DOWN;
        if (variant.contains("facing=east")) return Direction.EAST;
        if (variant.contains("facing=south")) return Direction.SOUTH;
        if (variant.contains("facing=west")) return Direction.WEST;
        return Direction.NORTH;
    }
}
