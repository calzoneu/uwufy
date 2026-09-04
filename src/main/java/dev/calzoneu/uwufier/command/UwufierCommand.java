package dev.calzoneu.uwufier.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import dev.calzoneu.uwufier.config.UwufierConfig;

public final class UwufierCommand {
	private static final String COMMAND_NAME = "uwufier";
	private static final String ON_LITERAL = "on";
	private static final String OFF_LITERAL = "off";

	private UwufierCommand() {
	}

	public static void register() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
				dispatcher.register(ClientCommandManager.literal(COMMAND_NAME)
						.executes(UwufierCommand::reportStatus)
						.then(ClientCommandManager.literal(ON_LITERAL)
								.executes(context -> setEnabled(context, true)))
						.then(ClientCommandManager.literal(OFF_LITERAL)
								.executes(context -> setEnabled(context, false)))));
	}

	private static int reportStatus(CommandContext<FabricClientCommandSource> context) {
		String state = UwufierConfig.isEnabled() ? "ON" : "OFF";
		send(context, Component.literal("Uwufier is currently " + state + "."), ChatFormatting.GRAY);
		return Command.SINGLE_SUCCESS;
	}

	private static int setEnabled(CommandContext<FabricClientCommandSource> context, boolean enabled) {
		UwufierConfig.setEnabled(enabled);

		if (enabled) {
			send(context, Component.literal("Uwufier enabled! :3"), ChatFormatting.LIGHT_PURPLE);
		} else {
			send(context, Component.literal("Uwufier disabled."), ChatFormatting.GRAY);
		}

		return Command.SINGLE_SUCCESS;
	}

	private static void send(CommandContext<FabricClientCommandSource> context, MutableComponent message, ChatFormatting color) {
		context.getSource().sendFeedback(message.withStyle(color));
	}
}
