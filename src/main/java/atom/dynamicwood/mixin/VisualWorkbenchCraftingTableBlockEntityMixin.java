package atom.dynamicwood.mixin;

import atom.dynamicwood.DynamicWoodMod;
import atom.dynamicwood.block.entity.DynamicWoodBlockEntity;
import atom.dynamicwood.block.entity.DynamicWoodHolder;
import atom.dynamicwood.component.ModDataComponents;
import net.fabricmc.fabric.api.blockgetter.v2.RenderDataBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "fuzs.visualworkbench.common.world.level.block.entity.CraftingTableBlockEntity")
public abstract class VisualWorkbenchCraftingTableBlockEntityMixin extends BlockEntity implements DynamicWoodHolder, RenderDataBlockEntity {
    @Unique
    private Identifier dynamicwood$woodType = DynamicWoodBlockEntity.DEFAULT_WOOD;

    protected VisualWorkbenchCraftingTableBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public Identifier getWoodType() {
        return dynamicwood$woodType != null ? dynamicwood$woodType : DynamicWoodBlockEntity.DEFAULT_WOOD;
    }

    @Override
    public void setWoodType(Identifier woodType) {
        this.dynamicwood$woodType = (woodType != null) ? woodType : DynamicWoodBlockEntity.DEFAULT_WOOD;
        setChanged();
        if (level != null) {
            if (!level.isClientSide()) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
            } else {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    public boolean isFireproof() {
        return DynamicWoodMod.isFireproofWood(getWoodType());
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"), require = 0)
    private void dynamicwood$saveWoodType(ValueOutput output, CallbackInfo ci) {
        output.store("wood_type", Identifier.CODEC, getWoodType());
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"), require = 0)
    private void dynamicwood$loadWoodType(ValueInput input, CallbackInfo ci) {
        this.dynamicwood$woodType = input.read("wood_type", Identifier.CODEC).orElse(DynamicWoodBlockEntity.DEFAULT_WOOD);
        if (level != null && level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        Identifier wood = components.get(ModDataComponents.WOOD_TYPE);
        if (wood != null) {
            this.dynamicwood$woodType = wood;
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(ModDataComponents.WOOD_TYPE, getWoodType());
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("wood_type");
    }

    @Override
    public Object getRenderData() {
        return getWoodType();
    }
}
