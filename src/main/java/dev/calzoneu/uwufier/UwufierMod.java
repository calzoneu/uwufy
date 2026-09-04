package dev.calzoneu.uwufier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ClientModInitializer;

import dev.calzoneu.uwufier.chat.ChatInterceptor;
import dev.calzoneu.uwufier.command.UwufierCommand;

public class UwufierMod implements ClientModInitializer {
	public static final String MOD_ID = "uwufier";

	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		ChatInterceptor.register();
		UwufierCommand.register();

		LOGGER.info("Uwufier ready :3");
	}
}
