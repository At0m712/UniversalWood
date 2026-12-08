package atom.dynamicwood.mixin;

import atom.dynamicwood.DynamicWoodMod;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Ingredient.class)
public abstract class IngredientMixin {

    @Inject(method = "test(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("RETURN"), cancellable = true)
    private void dynamicwood$testVanillaEquivalent(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && stack != null && !stack.isEmpty()) {
            Item vanilla = dynamicwood$getVanillaEquivalent(stack.getItem());
            if (vanilla != null && ((Ingredient) (Object) this).test(new ItemStack(vanilla))) {
                cir.setReturnValue(true);
            }
        }
    }

    @Unique
    private static Item dynamicwood$getVanillaEquivalent(Item item) {
        if (DynamicWoodMod.CHEST_ITEM.isPresent() && item == DynamicWoodMod.CHEST_ITEM.get()) {
            return Items.CHEST;
        }
        if (DynamicWoodMod.CRAFTING_TABLE_ITEM.isPresent() && item == DynamicWoodMod.CRAFTING_TABLE_ITEM.get()) {
            return Items.CRAFTING_TABLE;
        }
        if (DynamicWoodMod.BOOKSHELF_ITEM.isPresent() && item == DynamicWoodMod.BOOKSHELF_ITEM.get()) {
            return Items.BOOKSHELF;
        }
        if (DynamicWoodMod.LADDER_ITEM.isPresent() && item == DynamicWoodMod.LADDER_ITEM.get()) {
            return Items.LADDER;
        }
        if (DynamicWoodMod.BEEHIVE_ITEM.isPresent() && item == DynamicWoodMod.BEEHIVE_ITEM.get()) {
            return Items.BEEHIVE;
        }
        if (DynamicWoodMod.BARREL_ITEM.isPresent() && item == DynamicWoodMod.BARREL_ITEM.get()) {
            return Items.BARREL;
        }
        if (DynamicWoodMod.COMPOSTER_ITEM.isPresent() && item == DynamicWoodMod.COMPOSTER_ITEM.get()) {
            return Items.COMPOSTER;
        }
        if (DynamicWoodMod.LECTERN_ITEM.isPresent() && item == DynamicWoodMod.LECTERN_ITEM.get()) {
            return Items.LECTERN;
        }
        return null;
    }
}
