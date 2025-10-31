package usefulfirecharges;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.World;

import java.util.concurrent.atomic.AtomicInteger;

public class FireChargeRecipe extends SpecialCraftingRecipe {
    public FireChargeRecipe(CraftingRecipeCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingRecipeInput input, World world) {
        if (input.getStackCount() < 5) return false;
        int fireChargeStrength = -1;
        int fireCharges = 0;
        boolean hasBlazePowder = false;
        boolean hasCoal = false;
        int gunpowder = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getStackInSlot(i);
            if (stack.isEmpty()) continue;

            if (stack.isOf(Items.FIRE_CHARGE)) {
                fireCharges++;
                AtomicInteger strength = new AtomicInteger();
                if (stack.contains(DataComponentTypes.CUSTOM_DATA)) stack.get(DataComponentTypes.CUSTOM_DATA).apply(data-> strength.set(data.getInt("strength", 1)));
                else strength.set(1);
                if (fireChargeStrength == -1) fireChargeStrength = strength.get();
                else if(fireChargeStrength != strength.get()) return false;
            } else if (stack.isOf(Items.BLAZE_POWDER) && !hasBlazePowder) hasBlazePowder = true;
            else if ((stack.isOf(Items.COAL) || stack.isOf(Items.CHARCOAL)) && !hasCoal) hasCoal = true;
            else if (stack.isOf(Items.GUNPOWDER)) gunpowder++;
            else return false;
        }
        return hasBlazePowder && hasCoal && fireCharges == 2 && gunpowder >= Math.min(fireChargeStrength / 3, 5);
    }

    @Override
    public ItemStack craft(CraftingRecipeInput input, RegistryWrapper.WrapperLookup registries) {
        int fireChargeStrength = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getStackInSlot(i);
            if (stack.isOf(Items.FIRE_CHARGE)) {
                AtomicInteger strength = new AtomicInteger();
                if (stack.contains(DataComponentTypes.CUSTOM_DATA)) stack.get(DataComponentTypes.CUSTOM_DATA).apply(data-> strength.set(data.getInt("strength", 1)));
                else strength.set(1);
                fireChargeStrength = strength.get();
                break;
            }
        }
        ItemStack stack = new ItemStack(Items.FIRE_CHARGE);
        NbtCompound nbt = new NbtCompound();
        nbt.putInt("strength", fireChargeStrength + 1);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
        return stack;
    }

    @Override
    public RecipeSerializer<? extends SpecialCraftingRecipe> getSerializer() {
        return Main.FIRE_CHARGE_CRAFTING_SERIALIZER;
    }
}
