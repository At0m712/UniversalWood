package atom.dynamicwood.mixin;

import atom.dynamicwood.recipe.DynamicWoodCraftingRecipe;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.List;

@Mixin(ClientRecipeBook.class)
public class ClientRecipeBookMixin {

    @ModifyVariable(method = "setupCollections", at = @At("HEAD"), argsOnly = true)
    private Iterable<RecipeHolder<?>> dynamicwood$expandDynamicWoodRecipes(Iterable<RecipeHolder<?>> recipes) {
        List<RecipeHolder<?>> expanded = new ArrayList<>();
        for (RecipeHolder<?> holder : recipes) {
            if (holder.value() instanceof DynamicWoodCraftingRecipe dw && !dw.getTarget().isEmpty()) {
                for (DynamicWoodCraftingRecipe variant : dw.expandDisplayVariants()) {
                    expanded.add(new RecipeHolder<>(holder.id(), variant));
                }
            } else {
                expanded.add(holder);
            }
        }
        return expanded;
    }
}
