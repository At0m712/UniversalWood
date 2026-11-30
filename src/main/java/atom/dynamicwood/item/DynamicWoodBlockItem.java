package atom.dynamicwood.item;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.block.entity.DynamicWoodHolder;
import atom.dynamicwood.client.DynamicChestRenderer;
import atom.dynamicwood.component.ModDataComponents;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public class DynamicWoodBlockItem extends BlockItem {
    public DynamicWoodBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        if (this == DynamicWoodMod.CHEST_ITEM.get()) {
            consumer.accept(new IClientItemExtensions() {
                private BlockEntityWithoutLevelRenderer renderer;

                @Override
                public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                    if (renderer == null) {
                        renderer = new BlockEntityWithoutLevelRenderer(
                                Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                                Minecraft.getInstance().getEntityModels()
                        ) {
                            @Override
                            public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
                                DynamicChestRenderer.renderItem(stack, poseStack, buffer, packedLight, packedOverlay);
                            }
                        };
                    }
                    return renderer;
                }
            });
        }
    }

    @Override
    protected boolean placeBlock(BlockPlaceContext context, BlockState state) {
        boolean placed = super.placeBlock(context, state);
        if (placed) {
            Level level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            ItemStack stack = context.getItemInHand();
            ResourceLocation woodId = ModDataComponents.getWoodType(stack);
            if (woodId != null && level.getBlockEntity(pos) instanceof DynamicWoodHolder holder) {
                holder.setWoodType(woodId);
            }
        }
        return placed;
    }

    @Override
    public Component getName(ItemStack stack) {
        ResourceLocation woodId = ModDataComponents.getWoodType(stack);
        if (woodId != null) {
            Item plankItem = BuiltInRegistries.ITEM.getOptional(woodId).orElse(null);
            if (plankItem == null && woodId.getPath().startsWith("block/")) {
                ResourceLocation itemId = new ResourceLocation(woodId.getNamespace(), woodId.getPath().substring(6));
                plankItem = BuiltInRegistries.ITEM.getOptional(itemId).orElse(null);
            }
            if (plankItem != null) {
                return Component.translatable(this.getDescriptionId() + ".typed", plankItem.getName(new ItemStack(plankItem)));
            }
            Block plankBlock = BuiltInRegistries.BLOCK.getOptional(woodId).orElse(null);
            if (plankBlock != null) {
                return Component.translatable(this.getDescriptionId() + ".typed", plankBlock.getName());
            }
        }
        return super.getName(stack);
    }
}
