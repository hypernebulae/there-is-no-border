package hypernebulae.tinb;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

public class Commands implements ClientModInitializer {
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, _) -> {
            dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommands.literal("farlands").then(ClientCommands.literal("on").executes((context) -> {
                Main.farlands = true;
                context.getSource().sendFeedback(Component.literal("Farlands enabled"));
                return 1;
            }))).then(ClientCommands.literal("off").executes((context) -> {
                Main.farlands = false;
                context.getSource().sendFeedback(Component.literal("Farlands disabled"));
                return 1;
            })));
            dispatcher.register(ClientCommands.literal("precision").then(ClientCommands.argument("decimalPlaces", IntegerArgumentType.integer(0, 100)).executes((context) -> {
                int decimalPlaces = IntegerArgumentType.getInteger(context, "decimalPlaces");
                Main.precision = decimalPlaces == 0 ? "0" : "0." + "#".repeat(decimalPlaces);
                context.getSource().sendFeedback(Component.literal("Precision set to " + decimalPlaces));
                return 1;
            })));
            dispatcher.register(ClientCommands.literal("wbmax").executes((context) -> {
                context.getSource().getClient().player.connection.sendCommand("worldborder set 4294967296");
                return 1;
            }));
        });
    }
}