package usefulfirecharges.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractFireballEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.item.FireChargeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

@Mixin(FireChargeItem.class)
public abstract class FireChargeItemMixin extends Item {
    @Shadow
    protected abstract void playUseSound(World world, BlockPos pos);

    public FireChargeItemMixin(Settings settings) {
        super(settings);
    }

    @WrapMethod(method = "useOnBlock")
    public ActionResult useOnBlock(ItemUsageContext context, Operation<ActionResult> original) {
        AtomicBoolean bool = new AtomicBoolean(false);
        ItemStack stack = context.getStack();
        if (stack.contains(DataComponentTypes.CUSTOM_DATA)) stack.get(DataComponentTypes.CUSTOM_DATA).apply(data-> bool.set(data.getInt("strength", 1) > 1));
        if (bool.get()) return ActionResult.PASS;

        return original.call(context);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        AtomicInteger strength = new AtomicInteger();
        if (stack.contains(DataComponentTypes.CUSTOM_DATA)) stack.get(DataComponentTypes.CUSTOM_DATA).apply(data-> strength.set(data.getInt("strength", 1)));
        else strength.set(1);
        playUseSound(world, user.getBlockPos());
        if (world instanceof ServerWorld serverWorld) {
            AbstractFireballEntity entity;
            if (strength.get() == 1) entity = new SmallFireballEntity(world, user, Vec3d.ZERO);
            else entity = new FireballEntity(world, user, Vec3d.ZERO, strength.get() - 1);
            entity.setPosition(user.getEyePos());
            entity.setItem(stack);

            ProjectileEntity.spawn(entity, serverWorld, stack, e -> e.setVelocity(user, user.getPitch(), user.getYaw(), 0.0F, 1.0F, 1.0F));
        }

        user.incrementStat(Stats.USED.getOrCreateStat(this));
        stack.decrementUnlessCreative(1, user);
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        if (stack.contains(DataComponentTypes.CUSTOM_DATA)) stack.get(DataComponentTypes.CUSTOM_DATA).apply(data-> {
            if(data.getInt("strength", 1) > 1) textConsumer.accept(Text.translatable("usefulfirecharges.strength", data.getInt("strength", 1)));
        });
    }
}
