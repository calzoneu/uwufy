# Uwufier

A client-side Fabric mod for **Minecraft Java Edition 26.2** that uwu-fies every chat message you
send, right before it leaves your client — so everyone else sees the uwu-fied version.

```
hello world           ->  hewwo wowwd
please help me        ->  pwease hewp me
Hello, my dear FRIEND ->  Hewwo, my deaw FWIEND
/msg Steve hello      ->  /msg Steve hello        (commands are never touched)
```

## Requirements

| | |
|---|---|
| Minecraft | 26.2 |
| Loader | Fabric Loader 0.19.5+ |
| API | Fabric API 0.159.x for 26.2 |
| Java | 25 |
| Side | Client only (safe to use on any server) |

## Building

From the project root:

```bash
./gradlew build
```

On Windows use `gradlew.bat build`. Building needs a JDK 25 or newer on `JAVA_HOME`. The first run
downloads Gradle 9.5.1, Fabric Loom and the Minecraft dependencies, so it takes a few minutes and
needs an internet connection.

Minecraft 26.2 ships unobfuscated, so the build uses plain Fabric Loom with no mappings and no
remapping step — the jar Gradle produces is the jar you ship.

The finished mod is written to:

```
build/libs/uwufier-1.0.0.jar
```

Ignore `uwufier-1.0.0-sources.jar` — that one only contains the source code.

## Installing

1. Install **Fabric Loader** for Minecraft 26.2 (https://fabricmc.net/use/installer).
2. Download **Fabric API** for 26.2 and drop it into your `mods` folder.
3. Copy `build/libs/uwufier-1.0.0.jar` into the same `mods` folder:
   * Windows: `%appdata%\.minecraft\mods`
   * macOS: `~/Library/Application Support/minecraft/mods`
   * Linux: `~/.minecraft/mods`
4. Launch the game with the Fabric profile.

The mod is client-only — nothing needs to be installed on the server.

## Usage

| Command | Effect |
|---|---|
| `/uwufier` | prints `Uwufier is currently ON.` / `Uwufier is currently OFF.` |
| `/uwufier on` | `Uwufier enabled! :3` |
| `/uwufier off` | `Uwufier disabled.` |

The mod starts enabled. There is no GUI, no config screen and no keybind.

## How it works

### Chat interception

`ChatInterceptor` registers a listener on
`ClientSendMessageEvents.MODIFY_CHAT` (`fabric-message-api-v1`). That event is fired by Fabric API
after the client has already decided that your input is a *chat message* — not a command, not a sign,
not a book — and before the chat packet is handed to the network layer. The listener returns the text
that is actually sent, so other players receive the uwu-fied message while everything else in the
game is untouched:

* incoming messages, server messages and system messages never pass through this event,
* commands are routed to the separate `MODIFY_COMMAND` event, which this mod deliberately does not
  register, so `/msg Steve hello` stays exactly as typed,
* signs, books, GUI text and command output are unrelated code paths.

If Uwufier is disabled the listener returns the original message. It also returns the original
message when the transformed text would exceed the 256 character chat limit, so a long message can
never be rejected by the server because of the mod.

`/uwufier` itself is a **client-side** command registered through
`ClientCommandRegistrationCallback` (`fabric-command-api-v2`); it is executed locally and is never
sent to the server.

### Uwufication

`Uwufier` is pure text logic with no Minecraft dependencies, which makes it easy to test and extend.
A message goes through three levels:

1. **Token level.** The message is split into whitespace-separated tokens, and tokens that should not
   be corrupted are skipped entirely: anything starting with `/`, links (`https://…`, `www.…`,
   `something.com/…`), anything containing a digit, and anything containing `@ : _ \ §` — which
   covers coordinates, item ids like `minecraft:diamond_sword`, selectors like `@p`, most player
   names and formatting codes.
2. **Word level.** Inside a surviving token only runs of letters are transformed, so punctuation,
   emoticons and brackets are preserved. Each word is looked up in `UwuDictionary` (`hello → hewwo`,
   `thanks → thankies`, `no → nyo`, …). A hit is used as-is and the original capitalisation is
   re-applied: `Hello → Hewwo`, `HELLO → HEWWO`, `HeLLo → HeWWo`.
3. **Character level.** Only if the dictionary misses, the per-character rules run (`r → w`,
   `l → w`), again preserving case.

Because every letter run is visited exactly once and a dictionary hit stops there, replacements are
never re-processed — `hewwo` cannot be transformed a second time, and the order of the two stages is
fixed by construction rather than by careful sequencing of regexes.

### Extending

Everything you would want to change lives in `UwuDictionary`:

```java
Map.entry("beautiful", "bootiful")   // word replacements, lower case keys
'r', 'w'                             // character replacements
```

Protection rules live in `Uwufier.isProtected`.

## Project layout

```
src/main/java/dev/calzoneu/uwufier/
├── UwufierMod.java              client entrypoint, wires everything up
├── chat/
│   ├── ChatInterceptor.java     MODIFY_CHAT listener + chat length guard
│   ├── Uwufier.java             transformation algorithm
│   └── UwuDictionary.java       word and character tables
├── command/
│   └── UwufierCommand.java      /uwufier, /uwufier on, /uwufier off
└── config/
    └── UwufierConfig.java       enabled state (defaults to on)

src/main/resources/
├── fabric.mod.json              mod metadata
└── assets/uwufier/icon.png      mod icon shown in the mod list
```

No mixins are needed: Fabric API's message and command modules already provide the hooks, so
`fabric.mod.json` has no `mixins` entry and there is no mixin config file to maintain.
