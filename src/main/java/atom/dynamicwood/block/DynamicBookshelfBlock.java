package atom.dynamicwood.block;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.block.entity.DynamicWoodBlockEntity;
import atom.dynamicwood.block.properties.DynamicWoodProperties;
import atom.dynamicwood.component.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import org.jetbrains.annotations.Nullable;
import java.util.List;

public class DynamicBookshelfBlock extends Block implements EntityBlock {
    public DynamicBookshelfBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(DynamicWoodProperties.FIREPROOF, false));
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
            ResourceLocation woodId = context.getItemInHand().get(ModDataComponents.getWoodType());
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
        ResourceLocation woodId = stack.get(ModDataComponents.getWoodType());
        if (woodId != null && level.getBlockEntity(pos) instanceof DynamicWoodBlockEntity be) {
            be.setWoodType(woodId);
        }
    }

    @Override
    public int getFlammability(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, net.minecraft.core.Direction direction) {
        return state.getValue(DynamicWoodProperties.FIREPROOF) ? 0 : 20;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, net.minecraft.core.Direction direction) {
        return state.getValue(DynamicWoodProperties.FIREPROOF) ? 0 : 30;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        var tool = params.getOptionalParameter(LootContextParams.TOOL);
        boolean hasSilkTouch = false;
        if (tool != null) {
            ItemEnchantments enchs = tool.get(DataComponents.ENCHANTMENTS);
            if (enchs != null) {
                hasSilkTouch = enchs.keySet().stream().anyMatch(h -> h.is(Enchantments.SILK_TOUCH));
            }
        }
        if (hasSilkTouch) {
            BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
            ResourceLocation woodId = null;
            if (be instanceof DynamicWoodBlockEntity dynamicBe) {
                woodId = dynamicBe.getWoodType();
            }
            if (DynamicWoodMod.isOak(woodId)) {
                return List.of(new ItemStack(Items.BOOKSHELF));
            }
            ItemStack stack = new ItemStack(this);
            stack.set(ModDataComponents.getWoodType(), woodId);
            return List.of(stack);
        }

        return List.of(new ItemStack(Items.BOOK, 3));
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        ResourceLocation woodId = null;
        if (level.getBlockEntity(pos) instanceof DynamicWoodBlockEntity be) {
            woodId = be.getWoodType();
        }
        if (DynamicWoodMod.isOak(woodId)) {
            return new ItemStack(Items.BOOKSHELF);
        }
        ItemStack stack = super.getCloneItemStack(level, pos, state);
        stack.set(ModDataComponents.getWoodType(), woodId);
        return stack;
    }
}
