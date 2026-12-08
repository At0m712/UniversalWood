package atom.dynamicwood.mixin;

import atom.dynamicwood.DynamicWoodMod;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(PoiTypes.class)
public abstract class PoiTypesMixin {

    @Inject(method = "forState", at = @At("HEAD"), cancellable = true)
    private static void dynamicwood$barrelForState(BlockState state, CallbackInfoReturnable<Optional<Holder<PoiType>>> cir) {
        if (DynamicWoodMod.BARREL.isPresent() && state.is(DynamicWoodMod.BARREL.get())) {
            cir.setReturnValue(BuiltInRegistries.POINT_OF_INTEREST_TYPE.getHolder(PoiTypes.FISHERMAN).map(holder -> holder));
        } else if (DynamicWoodMod.COMPOSTER.isPresent() && state.is(DynamicWoodMod.COMPOSTER.get())) {
            cir.setReturnValue(BuiltInRegistries.POINT_OF_INTEREST_TYPE.getHolder(PoiTypes.FARMER).map(holder -> holder));
        } else if (DynamicWoodMod.LECTERN.isPresent() && state.is(DynamicWoodMod.LECTERN.get())) {
            cir.setReturnValue(BuiltInRegistries.POINT_OF_INTEREST_TYPE.getHolder(PoiTypes.LIBRARIAN).map(holder -> holder));
        }
    }

    @Inject(method = "hasPoi", at = @At("HEAD"), cancellable = true)
    private static void dynamicwood$barrelHasPoi(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if ((DynamicWoodMod.BARREL.isPresent() && state.is(DynamicWoodMod.BARREL.get()))
                || (DynamicWoodMod.COMPOSTER.isPresent() && state.is(DynamicWoodMod.COMPOSTER.get()))
                || (DynamicWoodMod.LECTERN.isPresent() && state.is(DynamicWoodMod.LECTERN.get()))) {
            cir.setReturnValue(true);
        }
    }
}
