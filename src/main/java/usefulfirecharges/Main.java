package usefulfirecharges;

import net.fabricmc.api.ModInitializer;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;

public class Main implements ModInitializer {
    public static final RecipeSerializer<? extends SpecialCraftingRecipe> FIRE_CHARGE_CRAFTING_SERIALIZER = RecipeSerializer.register("usefulfirecharges:crafting_special_fire_charge", new SpecialCraftingRecipe.SpecialRecipeSerializer<>(FireChargeRecipe::new));

    @Override
    public void onInitialize() {
    }
}
