package atom.dynamicwood.mixin;

import atom.dynamicwood.DynamicWoodMod;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(PoiType.class)
public abstract class PoiTypeMixin {

    @Shadow
    @Final
    private Set<BlockState> matchingStates;

    @Inject(method = "is", at = @At("RETURN"), cancellable = true)
    private void dynamicwood$barrelMatchesFishermanPoi(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) {
            if (state.is(DynamicWoodMod.BARREL) && this.matchingStates.contains(Blocks.BARREL.defaultBlockState())) {
                cir.setReturnValue(true);
            } else if (state.is(DynamicWoodMod.COMPOSTER) && this.matchingStates.contains(Blocks.COMPOSTER.defaultBlockState())) {
                cir.setReturnValue(true);
            } else if (state.is(DynamicWoodMod.LECTERN) && this.matchingStates.contains(Blocks.LECTERN.defaultBlockState())) {
                cir.setReturnValue(true);
            } else if (state.is(DynamicWoodMod.BEEHIVE) && this.matchingStates.contains(Blocks.BEEHIVE.defaultBlockState())) {
                cir.setReturnValue(true);
            }
        }
    }
}
