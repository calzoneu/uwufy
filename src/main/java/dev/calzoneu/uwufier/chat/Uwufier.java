package dev.calzoneu.uwufier.chat;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure text transformation: no Minecraft state is touched here.
 *
 * <p>A message is split into whitespace separated tokens. Tokens that look like commands,
 * links, coordinates, ids or player names are left untouched. Inside every other token only
 * letter runs are transformed, first through the word dictionary and, if that misses,
 * through the character rules. Each letter run is visited exactly once, so a replacement
 * can never be transformed a second time.
 */
public final class Uwufier {
	private static final Pattern TOKEN = Pattern.compile("\\S+");
	private static final Pattern WORD = Pattern.compile("\\p{L}+");
	private static final Pattern LINK = Pattern.compile(
			"^(?:[a-z][a-z0-9+.-]*://|www\\.)|\\.(?:com|net|org|io|gg|dev|me|tv|co|uk|xyz)(?:[/?#]|$)",
			Pattern.CASE_INSENSITIVE);

	private static final char COMMAND_PREFIX = '/';
	private static final String PROTECTED_CHARACTERS = "@:_\\§";

	private Uwufier() {
	}

	public static String uwufy(String message) {
		if (message == null || message.isBlank() || message.charAt(0) == COMMAND_PREFIX) {
			return message;
		}

		StringBuilder result = new StringBuilder(message.length() + 8);
		Matcher tokens = TOKEN.matcher(message);
		int copied = 0;

		while (tokens.find()) {
			result.append(message, copied, tokens.start());
			result.append(uwufyToken(tokens.group()));
			copied = tokens.end();
		}

		result.append(message, copied, message.length());
		return result.toString();
	}

	private static String uwufyToken(String token) {
		if (isProtected(token)) {
			return token;
		}

		StringBuilder result = new StringBuilder(token.length() + 4);
		Matcher words = WORD.matcher(token);
		int copied = 0;

		while (words.find()) {
			result.append(token, copied, words.start());
			result.append(uwufyWord(words.group()));
			copied = words.end();
		}

		result.append(token, copied, token.length());
		return result.toString();
	}

	private static boolean isProtected(String token) {
		if (token.charAt(0) == COMMAND_PREFIX || LINK.matcher(token).find()) {
			return true;
		}

		for (int i = 0; i < token.length(); i++) {
			char character = token.charAt(i);

			if (Character.isDigit(character) || PROTECTED_CHARACTERS.indexOf(character) >= 0) {
				return true;
			}
		}

		return false;
	}

	private static String uwufyWord(String word) {
		String replacement = UwuDictionary.lookupWord(word.toLowerCase(Locale.ROOT));
		return replacement != null ? matchCase(word, replacement) : replaceCharacters(word);
	}

	private static String replaceCharacters(String word) {
		StringBuilder result = new StringBuilder(word.length());

		for (int i = 0; i < word.length(); i++) {
			char original = word.charAt(i);
			char lowerCase = Character.toLowerCase(original);
			char replacement = UwuDictionary.replaceCharacter(lowerCase);

			if (replacement == lowerCase) {
				result.append(original);
			} else {
				result.append(Character.isUpperCase(original) ? Character.toUpperCase(replacement) : replacement);
			}
		}

		return result.toString();
	}

	private static String matchCase(String source, String replacement) {
		if (source.length() > 1 && isUpperCase(source)) {
			return replacement.toUpperCase(Locale.ROOT);
		}

		StringBuilder result = new StringBuilder(replacement.length());

		for (int i = 0; i < replacement.length(); i++) {
			char character = replacement.charAt(i);
			boolean upperCase = i < source.length() && Character.isUpperCase(source.charAt(i));
			result.append(upperCase ? Character.toUpperCase(character) : character);
		}

		return result.toString();
	}

	private static boolean isUpperCase(String word) {
		for (int i = 0; i < word.length(); i++) {
			if (Character.isLowerCase(word.charAt(i))) {
				return false;
			}
		}

		return true;
	}
}
