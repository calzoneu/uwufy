package dev.calzoneu.uwufier.chat;

import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;

import dev.calzoneu.uwufier.config.UwufierConfig;

/**
 * Hooks the outgoing chat pipeline. {@code MODIFY_CHAT} runs after the client has decided the
 * input is a chat message and before the packet is sent, so commands, incoming messages and any
 * other text in the game never reach this code.
 */
public final class ChatInterceptor {
	private static final int MAX_CHAT_LENGTH = 256;

	private ChatInterceptor() {
	}

	public static void register() {
		ClientSendMessageEvents.MODIFY_CHAT.register(ChatInterceptor::modifyChatMessage);
	}

	private static String modifyChatMessage(String message) {
		if (!UwufierConfig.isEnabled()) {
			return message;
		}

		String uwufied = Uwufier.uwufy(message);
		return uwufied.length() > MAX_CHAT_LENGTH ? message : uwufied;
	}
}
