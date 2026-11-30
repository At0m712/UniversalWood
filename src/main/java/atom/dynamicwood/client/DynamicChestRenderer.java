package atom.dynamicwood.client;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.block.entity.DynamicChestBlockEntity;
import atom.dynamicwood.block.entity.DynamicWoodBlockEntity;
import atom.dynamicwood.component.ModDataComponents;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

public class DynamicChestRenderer implements BlockEntityRenderer<DynamicChestBlockEntity> {
    public static final ResourceLocation NORMAL_WOOD_TEX = new ResourceLocation(DynamicWoodMod.MOD_ID, "textures/entity/chest/dynamic_normal.png");
    public static final ResourceLocation NORMAL_LOCK_TEX = new ResourceLocation(DynamicWoodMod.MOD_ID, "textures/entity/chest/dynamic_normal_lock.png");
    public static final ResourceLocation LEFT_WOOD_TEX = new ResourceLocation(DynamicWoodMod.MOD_ID, "textures/entity/chest/dynamic_left.png");
    public static final ResourceLocation LEFT_LOCK_TEX = new ResourceLocation(DynamicWoodMod.MOD_ID, "textures/entity/chest/dynamic_left_lock.png");
    public static final ResourceLocation RIGHT_WOOD_TEX = new ResourceLocation(DynamicWoodMod.MOD_ID, "textures/entity/chest/dynamic_right.png");
    public static final ResourceLocation RIGHT_LOCK_TEX = new ResourceLocation(DynamicWoodMod.MOD_ID, "textures/entity/chest/dynamic_right_lock.png");

    private final ModelPart lid;
    private final ModelPart bottom;
    private final ModelPart lock;
    private final ModelPart doubleLeftLid;
    private final ModelPart doubleLeftBottom;
    private final ModelPart doubleLeftLock;
    private final ModelPart doubleRightLid;
    private final ModelPart doubleRightBottom;
    private final ModelPart doubleRightLock;

    private static ModelPart itemSingleLid;
    private static ModelPart itemSingleBottom;
    private static ModelPart itemSingleLock;

    public DynamicChestRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart single = context.bakeLayer(ModelLayers.CHEST);
        this.bottom = single.getChild("bottom");
        this.lid = single.getChild("lid");
        this.lock = single.getChild("lock");

        ModelPart left = context.bakeLayer(ModelLayers.DOUBLE_CHEST_LEFT);
        this.doubleLeftBottom = left.getChild("bottom");
        this.doubleLeftLid = left.getChild("lid");
        this.doubleLeftLock = left.getChild("lock");

        ModelPart right = context.bakeLayer(ModelLayers.DOUBLE_CHEST_RIGHT);
        this.doubleRightBottom = right.getChild("bottom");
        this.doubleRightLid = right.getChild("lid");
        this.doubleRightLock = right.getChild("lock");
    }

    public static void clearItemModelCache() {
        itemSingleLid = null;
        itemSingleBottom = null;
        itemSingleLock = null;
    }

    public static void renderItem(ItemStack stack, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (itemSingleBottom == null) {
            ModelPart single = Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.CHEST);
            itemSingleBottom = single.getChild("bottom");
            itemSingleLid = single.getChild("lid");
            itemSingleLock = single.getChild("lock");
        }

        ResourceLocation woodId = ModDataComponents.getWoodType(stack);
        if (woodId == null) {
            woodId = DynamicWoodBlockEntity.DEFAULT_WOOD;
        }
        int tintArgb = WoodColorResolver.getTintArgb(woodId);

        poseStack.pushPose();
        renderParts(poseStack, bufferSource.getBuffer(RenderType.entityCutout(NORMAL_WOOD_TEX)), itemSingleLid, itemSingleLock, itemSingleBottom, 0.0f, packedLight, packedOverlay, tintArgb);
        renderParts(poseStack, bufferSource.getBuffer(RenderType.entityCutout(NORMAL_LOCK_TEX)), itemSingleLid, itemSingleLock, itemSingleBottom, 0.0f, packedLight, packedOverlay, 0xFFFFFFFF);
        poseStack.popPose();
    }

    @Override
    public void render(DynamicChestBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        Level level = blockEntity.getLevel();
        boolean hasLevel = level != null;
        BlockState state = hasLevel
                ? blockEntity.getBlockState()
                : DynamicWoodMod.CHEST.get().defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);

        ChestType chestType = state.hasProperty(ChestBlock.TYPE) ? state.getValue(ChestBlock.TYPE) : ChestType.SINGLE;
        Direction facing = state.hasProperty(ChestBlock.FACING) ? state.getValue(ChestBlock.FACING) : Direction.SOUTH;

        poseStack.pushPose();
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        poseStack.translate(-0.5f, -0.5f, -0.5f);

        DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> neighborCombineResult;
        if (hasLevel && state.getBlock() instanceof ChestBlock chestBlock) {
            neighborCombineResult = chestBlock.combine(state, level, blockEntity.getBlockPos(), true);
        } else {
            neighborCombineResult = DoubleBlockCombiner.Combiner::acceptNone;
        }

        float open = neighborCombineResult.apply(ChestBlock.opennessCombiner(blockEntity)).get(partialTick);
        open = 1.0f - open;
        open = 1.0f - open * open * open;
        int combinedLight = neighborCombineResult.apply(new BrightnessCombiner<>()).applyAsInt(packedLight);

        ModelPart useLid;
        ModelPart useLock;
        ModelPart useBottom;
        ResourceLocation woodTex;
        ResourceLocation lockTex;
        if (chestType == ChestType.LEFT) {
            useLid = this.doubleLeftLid;
            useLock = this.doubleLeftLock;
            useBottom = this.doubleLeftBottom;
            woodTex = LEFT_WOOD_TEX;
            lockTex = LEFT_LOCK_TEX;
        } else if (chestType == ChestType.RIGHT) {
            useLid = this.doubleRightLid;
            useLock = this.doubleRightLock;
            useBottom = this.doubleRightBottom;
            woodTex = RIGHT_WOOD_TEX;
            lockTex = RIGHT_LOCK_TEX;
        } else {
            useLid = this.lid;
            useLock = this.lock;
            useBottom = this.bottom;
            woodTex = NORMAL_WOOD_TEX;
            lockTex = NORMAL_LOCK_TEX;
        }

        int tintArgb = WoodColorResolver.getTintArgb(blockEntity.getWoodType());

        renderParts(poseStack, bufferSource.getBuffer(RenderType.entityCutout(woodTex)), useLid, useLock, useBottom, open, combinedLight, packedOverlay, tintArgb);
        renderParts(poseStack, bufferSource.getBuffer(RenderType.entityCutout(lockTex)), useLid, useLock, useBottom, open, combinedLight, packedOverlay, 0xFFFFFFFF);

        poseStack.popPose();
    }

    private static void renderParts(PoseStack poseStack, VertexConsumer consumer, ModelPart lid, ModelPart lock, ModelPart bottom, float open, int light, int overlay, int color) {
        lid.xRot = -(open * ((float) Math.PI / 2f));
        lock.xRot = lid.xRot;
        float r = ((color >>> 16) & 0xFF) / 255.0f;
        float g = ((color >>> 8) & 0xFF) / 255.0f;
        float b = (color & 0xFF) / 255.0f;
        float a = ((color >>> 24) & 0xFF) / 255.0f;
        lid.render(poseStack, consumer, light, overlay, r, g, b, a);
        lock.render(poseStack, consumer, light, overlay, r, g, b, a);
        bottom.render(poseStack, consumer, light, overlay, r, g, b, a);
    }
}
