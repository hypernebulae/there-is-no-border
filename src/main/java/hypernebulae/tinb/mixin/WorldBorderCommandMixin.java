package hypernebulae.tinb.mixin;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.WorldBorderCommand;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Locale;

@Mixin({WorldBorderCommand.class})
public class WorldBorderCommandMixin {
    @Inject(method = "setSize", at = @At("HEAD"), cancellable = true)
    private static void allowLargerBorderSizes(CommandSourceStack source, double distance, long ticks, CallbackInfoReturnable<Integer> cir) {
        net.minecraft.server.level.ServerLevel level = source.getLevel();
        WorldBorder border = level.getWorldBorder();
        double current = border.getSize();

        if (current == distance || distance < 1.0) {
            return;
        }

        String formattedDistance = String.format(Locale.ROOT, "%.1f", distance);

        if (ticks > 0L) {
            border.lerpSizeBetween(current, distance, ticks, level.getGameTime());
            if (distance > current) {
                source.sendSuccess(() -> Component.translatable("commands.worldborder.set.grow", formattedDistance, String.format(Locale.ROOT, "%.2f", (double) ticks / 20.0)), true);
            } else {
                source.sendSuccess(() -> Component.translatable("commands.worldborder.set.shrink", formattedDistance, String.format(Locale.ROOT, "%.2f", (double) ticks / 20.0)), true);
            }
        } else {
            border.setSize(distance);
            source.sendSuccess(() -> Component.translatable("commands.worldborder.set.immediate", formattedDistance), true);
        }
        cir.setReturnValue((int) (distance - current));
    }

    @ModifyConstant(method = "register", constant = @Constant(doubleValue = -5.9999968E7), require = 2)
    private static double removeNegativeArgumentLimit(double original) {
        return Double.NEGATIVE_INFINITY;
    }

    @ModifyConstant(method = "register", constant = @Constant(doubleValue = 5.9999968E7), require = 2)
    private static double removePositiveArgumentLimit(double original) {
        return Double.POSITIVE_INFINITY;
    }

    @Inject(method = "setCenter", at = @At("HEAD"), cancellable = true)
    private static void allowAnyCenter(CommandSourceStack source, Vec2 center, CallbackInfoReturnable<Integer> cir) {
        WorldBorder border = source.getLevel().getWorldBorder();
        if (border.getCenterX() == (double) center.x && border.getCenterZ() == (double) center.y) {
            cir.setReturnValue(0);
            return;
        }
        border.setCenter(center.x, center.y);
        source.sendSuccess(() -> Component.translatable("commands.worldborder.center.success", String.format(Locale.ROOT, "%.2f", center.x), String.format(Locale.ROOT, "%.2f", center.y)), true);
        cir.setReturnValue(0);
    }
}