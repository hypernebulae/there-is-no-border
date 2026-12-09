package hypernebulae.tinb.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugEntryPlayerSpeed;
import net.minecraft.client.gui.components.debug.DebugGroups;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import java.util.Locale;

@Mixin(DebugEntryPlayerSpeed.class)
public class DebugEntryPlayerSpeedMixin {
    @Overwrite
    public void display(final DebugScreenDisplayer displayer, final @Nullable Level serverOrClientLevel, final @Nullable LevelChunk clientChunk, final @Nullable LevelChunk serverChunk) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getCameraEntity() == null) return;
        double speed = minecraft.getCameraEntity().getKnownSpeed().length() * 20.0;
        displayer.addFactToGroup(DebugGroups.POSITION, "Speed", fact -> {
            if (minecraft.player != null && minecraft.player.isSpectator()) {
                fact.formattedValue("§a%.3f §fblocks/s (§fspectator speed: §a%.2f§f)", speed, minecraft.player.getAbilities().getFlyingSpeed());
            } else {
                fact.formattedValue("§a%.3f §fblocks/s", speed);
            }
        });
    }
}