package atom.dynamicwood.block;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.block.entity.DynamicWoodBlockEntity;
import atom.dynamicwood.block.properties.DynamicWoodProperties;
import atom.dynamicwood.component.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DynamicComposterBlock extends ComposterBlock implements EntityBlock {

    public DynamicComposterBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(LEVEL, 0)
                .setValue(DynamicWoodProperties.FIREPROOF, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(DynamicWoodProperties.FIREPROOF);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state != null) {
            ResourceLocation woodId = ModDataComponents.getWoodType(context.getItemInHand());
            state = state.setValue(DynamicWoodProperties.FIREPROOF, DynamicWoodMod.isFireproofWood(woodId));
        }
        return state;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DynamicWoodBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        ResourceLocation woodId = ModDataComponents.getWoodType(stack);
        if (woodId != null && level.getBlockEntity(pos) instanceof DynamicWoodBlockEntity be) {
            be.setWoodType(woodId);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        ResourceLocation woodId = null;
        if (be instanceof DynamicWoodBlockEntity dynamicBe) {
            woodId = dynamicBe.getWoodType();
        }
        ItemStack blockDrop;
        if (DynamicWoodMod.isSpruce(woodId)) {
            blockDrop = new ItemStack(Items.COMPOSTER);
        } else {
            blockDrop = new ItemStack(this);
            ModDataComponents.setWoodType(blockDrop, woodId);
        }
        if (state.getValue(LEVEL) == READY) {
            return List.of(blockDrop, new ItemStack(Items.BONE_MEAL));
        }
        return List.of(blockDrop);
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        ResourceLocation woodId = null;
        if (level.getBlockEntity(pos) instanceof DynamicWoodBlockEntity be) {
            woodId = be.getWoodType();
        }
        if (DynamicWoodMod.isSpruce(woodId)) {
            return new ItemStack(Items.COMPOSTER);
        }
        ItemStack stack = super.getCloneItemStack(level, pos, state);
        ModDataComponents.setWoodType(stack, woodId);
        return stack;
    }
}
