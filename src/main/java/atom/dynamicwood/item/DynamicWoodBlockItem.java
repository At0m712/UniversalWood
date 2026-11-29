package atom.dynamicwood.item;

import atom.dynamicwood.block.entity.DynamicWoodHolder;
import atom.dynamicwood.component.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class DynamicWoodBlockItem extends BlockItem {
    public DynamicWoodBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    protected boolean placeBlock(BlockPlaceContext context, BlockState state) {
        boolean placed = super.placeBlock(context, state);
        if (placed) {
            Level level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            ItemStack stack = context.getItemInHand();
            ResourceLocation woodId = stack.get(ModDataComponents.getWoodType());
            if (woodId != null && level.getBlockEntity(pos) instanceof DynamicWoodHolder holder) {
                holder.setWoodType(woodId);
            }
        }
        return placed;
    }

    @Override
    public Component getName(ItemStack stack) {
        ResourceLocation woodId = stack.get(ModDataComponents.getWoodType());
        if (woodId != null) {
            Item plankItem = BuiltInRegistries.ITEM.getOptional(woodId).orElse(null);
            if (plankItem == null && woodId.getPath().startsWith("block/")) {
                ResourceLocation itemId = ResourceLocation.fromNamespaceAndPath(woodId.getNamespace(), woodId.getPath().substring(6));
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
