package hypernebulae.tinb.mixin;

import hypernebulae.tinb.Main;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import java.text.DecimalFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugEntryPosition;
import net.minecraft.client.gui.components.debug.DebugGroups;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(DebugEntryPosition.class)
public abstract class DebugEntryPositionMixin {
    private char getColorPrecision(double precision) {
        if (precision <= 0.03125) {
            return 'a';
        }
        return precision > 0.25 ? 'c' : 'e';
    }

    private char getXZColor(double coord) {
        double absolute = Math.abs(coord);
        if (absolute < 65536) {
            return 'f';
        } else if (absolute < 4194304) {
            return 'b';
        } else if (absolute < 3E7) {
            return 'a';
        } else if (absolute < 33554432) {
            return 'e';
        } else if (absolute < 2147483647) {
            return '6';
        } else {
            return 'c';
        }
    }

    private char getYColor(double coord) {
        if (coord > -64 && coord < 320) {
            return 'f';
        } else {
            double absolute = Math.abs(coord);
            if (absolute < 2048) {
                return 'b';
            } else if (absolute < 2E7) {
                return 'a';
            } else if (absolute < 3.2E7) {
                return 'e';
            } else if (absolute < 2147483647) {
                return '6';
            } else {
                return 'c';
            }
        }
    }

    @Overwrite
    public void display(final DebugScreenDisplayer displayer, final @Nullable Level serverOrClientLevel, final @Nullable LevelChunk clientChunk, final @Nullable LevelChunk serverChunk) {
        Minecraft minecraft = Minecraft.getInstance();
        Entity entity = minecraft.getCameraEntity();
        if (entity != null) {
            BlockPos feetPos = minecraft.getCameraEntity().blockPosition();
            ChunkPos chunkPos = ChunkPos.containing(feetPos);
            Direction direction = entity.getDirection();
            String var10000;
            switch (direction) {
                case NORTH -> var10000 = "Towards negative Z";
                case SOUTH -> var10000 = "Towards positive Z";
                case WEST -> var10000 = "Towards negative X";
                case EAST -> var10000 = "Towards positive X";
                default -> var10000 = "Invalid";
            }

            String faceString = var10000;
            LongSet var13;
            if (serverOrClientLevel instanceof ServerLevel serverLevel) {
                var13 = serverLevel.getForceLoadedChunks();
            } else {
                var13 = LongSets.EMPTY_SET;
            }

            double maxPosition = Math.max(Math.abs(entity.getX()), Math.max(Math.abs(entity.getY()), Math.abs(entity.getZ())));
            int exponent = Math.getExponent(maxPosition);
            double doublePrecision = Math.scalb(1.0, exponent - 52);
            float floatPrecision = (float) Math.scalb(1.0, exponent - 23);

            LongSet chunks = var13;
            displayer.addFactToGroup(DebugGroups.POSITION, "§cX§r", fact -> {
                double value = minecraft.getCameraEntity().getX();
                char color = getXZColor(value);
                String num = Math.abs(value) >= 1E10 || Double.isNaN(value) ? String.valueOf(value) : new DecimalFormat(Main.precision).format(value);
                fact.formattedValue("§" + color + num);
            });
            displayer.addFactToGroup(DebugGroups.POSITION, "§aY§r", fact -> {
                double value = minecraft.getCameraEntity().getY();
                char color = getYColor(value);
                String num = Math.abs(value) >= 1E10 || Double.isNaN(value) ? String.valueOf(value) : new DecimalFormat(Main.precision).format(value);
                fact.formattedValue("§" + color + num);
            });
            displayer.addFactToGroup(DebugGroups.POSITION, "§bZ§r", fact -> {
                double value = minecraft.getCameraEntity().getZ();
                char color = getXZColor(value);
                String num = Math.abs(value) >= 1E10 || Double.isNaN(value) ? String.valueOf(value) : new DecimalFormat(Main.precision).format(value);
                fact.formattedValue("§" + color + num);
            });
            displayer.addFactToGroup(DebugGroups.POSITION, "Precision", fact -> {
                String value = "§" + getColorPrecision(doublePrecision) + doublePrecision + "§r (§ffloat§r: §" + getColorPrecision(floatPrecision) + floatPrecision + "§r)";
                fact.formattedValue(value);
            });
            displayer.addFactToGroup(DebugGroups.POSITION, "Block", fact -> fact.value("§c" + feetPos.getX()).text(" ").value("§a" + feetPos.getY()).text(" ").value("§b" + feetPos.getZ()));
            displayer.addFactToGroup(DebugGroups.POSITION, "Chunk", fact -> fact.value("§c" + chunkPos.x()).text(" ").value("§a" + SectionPos.blockToSectionCoord(feetPos.getY())).text(" ").value("§b" + chunkPos.z()).text(" §r[").value("§c" + chunkPos.getRegionLocalX()).text(" ").value("§b" + chunkPos.getRegionLocalZ()).text("§r in ").formattedValue("§fr.§c%d§f.§b%d§f.mca", chunkPos.getRegionX(), chunkPos.getRegionZ()).text("§r]"));
            displayer.addFactToGroup(DebugGroups.POSITION, "Facing", fact -> fact.value(direction.toString()).text(" (").value(faceString).text(") (").formattedValue("%.1f", Mth.wrapDegrees(entity.getYRot())).text(" / ").formattedValue("%.1f", Mth.wrapDegrees(entity.getXRot())).text(")"));
            displayer.addFactToGroup(DebugGroups.POSITION, "Dimension", fact -> fact.value(minecraft.level.dimension().identifier().toString()));
            if (!chunks.isEmpty()) {
                displayer.addFactToGroup(DebugGroups.POSITION, "Forced Chunks", (fact) -> fact.value(chunks.size()));
            }
        }
    }
}