package atom.dynamicwood.mixin;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.block.entity.DynamicWoodBlockEntity;
import atom.dynamicwood.block.entity.DynamicWoodHolder;
import atom.dynamicwood.client.DynamicWoodModel;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "fuzs.visualworkbench.world.level.block.entity.CraftingTableBlockEntity")
public abstract class VisualWorkbenchCraftingTableBlockEntityMixin extends BlockEntity implements DynamicWoodHolder {
    @Unique
    private ResourceLocation dynamicwood$woodType = DynamicWoodBlockEntity.DEFAULT_WOOD;

    protected VisualWorkbenchCraftingTableBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public ResourceLocation getWoodType() {
        return dynamicwood$woodType != null ? dynamicwood$woodType : DynamicWoodBlockEntity.DEFAULT_WOOD;
    }

    @Override
    public void setWoodType(ResourceLocation woodType) {
        this.dynamicwood$woodType = (woodType != null) ? woodType : DynamicWoodBlockEntity.DEFAULT_WOOD;
        setChanged();
        if (level != null) {
            if (!level.isClientSide) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
            } else {
                requestModelDataUpdate();
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    public boolean isFireproof() {
        return DynamicWoodMod.isFireproofWood(getWoodType());
    }

    @Inject(method = {"saveAdditional", "m_183515_"}, at = @At("TAIL"), require = 0)
    private void dynamicwood$saveWoodType(CompoundTag tag, CallbackInfo ci) {
        tag.putString("wood_type", getWoodType().toString());
    }

    @Inject(method = {"load", "m_142466_"}, at = @At("TAIL"), require = 0)
    private void dynamicwood$loadWoodType(CompoundTag tag, CallbackInfo ci) {
        ResourceLocation parsed = tag.contains("wood_type") ? ResourceLocation.tryParse(tag.getString("wood_type")) : null;
        this.dynamicwood$woodType = (parsed != null) ? parsed : DynamicWoodBlockEntity.DEFAULT_WOOD;
        if (level != null && level.isClientSide) {
            requestModelDataUpdate();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public ModelData getModelData() {
        return ModelData.builder()
                .with(DynamicWoodModel.WOOD_PROPERTY, getWoodType())
                .build();
    }
}
