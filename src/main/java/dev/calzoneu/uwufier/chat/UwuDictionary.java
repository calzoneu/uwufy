package dev.calzoneu.uwufier.chat;

import java.util.Map;

/**
 * Lookup tables for the two transformation stages. Add entries here to extend the mod;
 * keys must be lower case, values are written in their lower case form.
 */
public final class UwuDictionary {
	private static final Map<String, String> WORDS = Map.ofEntries(
			Map.entry("hello", "hewwo"),
			Map.entry("hi", "hai"),
			Map.entry("hey", "hai"),
			Map.entry("help", "hewp"),
			Map.entry("please", "pwease"),
			Map.entry("really", "weawwy"),
			Map.entry("friend", "fwiend"),
			Map.entry("love", "wove"),
			Map.entry("world", "wowwd"),
			Map.entry("little", "wittwe"),
			Map.entry("small", "smaww"),
			Map.entry("sorry", "sowwy"),
			Map.entry("thanks", "thankies"),
			Map.entry("goodbye", "bai"),
			Map.entry("bye", "bai"),
			Map.entry("yes", "yesh"),
			Map.entry("what", "wat"),
			Map.entry("good", "gud"),
			Map.entry("nice", "nyice"),
			Map.entry("no", "nyo"),
			Map.entry("now", "nyow"),
			Map.entry("know", "knyow"),
			Map.entry("name", "nyame"),
			Map.entry("cute", "cwute"),
			Map.entry("dude", "dood"),
			Map.entry("girl", "giwl"),
			Map.entry("boy", "boi"),
			Map.entry("stupid", "stoopid"),
			Map.entry("morning", "mowning"),
			Map.entry("night", "nyight")
	);

	private static final Map<Character, Character> CHARACTERS = Map.of(
			'r', 'w',
			'l', 'w'
	);

	private UwuDictionary() {
	}

	/**
	 * @return the replacement for a whole word, or {@code null} when the word is not known.
	 */
	public static String lookupWord(String lowerCaseWord) {
		return WORDS.get(lowerCaseWord);
	}

	public static char replaceCharacter(char lowerCaseCharacter) {
		return CHARACTERS.getOrDefault(lowerCaseCharacter, lowerCaseCharacter);
	}
}
