package atom.dynamicwood.mixin;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.block.entity.DynamicWoodHolder;
import atom.dynamicwood.component.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;

@Pseudo
@Mixin(targets = "fuzs.visualworkbench.common.world.level.block.CraftingTableWithInventoryBlock")
public abstract class VisualWorkbenchCraftingTableBlockMixin extends BaseEntityBlock {
    protected VisualWorkbenchCraftingTableBlockMixin(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Unique
    private boolean dynamicwood$isDynamicWoodTable() {
        Identifier id = BuiltInRegistries.BLOCK.getKey(this);
        return "visualworkbench".equals(id.getNamespace())
                && id.getPath().contains("dynamicwood")
                && id.getPath().contains("crafting_table");
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (dynamicwood$isDynamicWoodTable()) {
            Identifier woodId = stack.get(ModDataComponents.WOOD_TYPE);
            if (woodId != null && level.getBlockEntity(pos) instanceof DynamicWoodHolder holder) {
                holder.setWoodType(woodId);
            }
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        if (!dynamicwood$isDynamicWoodTable()) {
            return super.getDrops(state, params);
        }
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        Identifier woodId = null;
        if (be instanceof DynamicWoodHolder holder) {
            woodId = holder.getWoodType();
        }
        if (DynamicWoodMod.isOak(woodId)) {
            return List.of(new ItemStack(Items.CRAFTING_TABLE));
        }
        ItemStack stack = new ItemStack(DynamicWoodMod.CRAFTING_TABLE);
        stack.set(ModDataComponents.WOOD_TYPE, woodId);
        return List.of(stack);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        if (!dynamicwood$isDynamicWoodTable()) {
            return super.getCloneItemStack(level, pos, state, includeData);
        }
        Identifier woodId = null;
        if (level.getBlockEntity(pos) instanceof DynamicWoodHolder holder) {
            woodId = holder.getWoodType();
        }
        if (DynamicWoodMod.isOak(woodId)) {
            return new ItemStack(Items.CRAFTING_TABLE);
        }
        ItemStack stack = new ItemStack(DynamicWoodMod.CRAFTING_TABLE);
        stack.set(ModDataComponents.WOOD_TYPE, woodId);
        return stack;
    }
}
