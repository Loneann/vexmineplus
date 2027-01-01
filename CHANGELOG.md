# Changelog

All notable changes to VexminePlus are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

VexminePlus is a fork of Polyfrost's PolyPlus. 1.0.0 is based on PolyPlus 2.6.8, 1.1.0 brings in everything up to PolyPlus 2.8.0, and 1.2.0 everything up to PolyPlus 2.8.1 and the changes after it. PolyPlus's own history, from before and during the fork, is in [CHANGELOG-PolyPlus.md](CHANGELOG-PolyPlus.md).

## [Unreleased]

## [1.2.0] - 2027-01-01

Brings in Polyfrost's PolyPlus 2.8.1 and the changes after it, up to commit 8d359da2.

### Added

- Buttons on the V1 main menu that open your replays from Keyframe, Flashback or Replay Mod
- A Party setting to turn off the notification you get when your party leader switches servers or hosts a world

### Changed

- Lobby music always fades out while the game is in the background. The setting for it is gone

### Fixed

- Players no longer disappear behind their own translucent cosmetics and emotes on 1.8.9 with Argentum
- Other mods' message screens stay as they are, so the game no longer gets stuck on "Switching mods. One moment." after Hotwire leaves a world or server

## [1.1.1] - 2026-12-29

### Changed

- When the Minecraft login has run out, failed cape and duo emote requests write one line to the game log instead of a full error trace

## [1.1.0] - 2026-12-27

Brings in Polyfrost's PolyPlus 2.6.9 to 2.8.0.

### Added

- Support for Lunar Client's Apollo server API, so servers that use it can show waypoints, cooldowns, timers, titles, glow, borders, nametags, holograms, notifications and more. Each Apollo feature can be turned off, and cooldowns, timers and the height limit are HUDs you can move in the HUD editor
- Support for version 2 of the VexminePlus server API
- Other mods can add their own buttons to the main menu
- Settings to turn off sponsored servers (Multiplayer) and crash reports (Privacy)
- A "Connection Notifications" option can hide the notifications shown when the connection to Vexmine+ drops or comes back
- The Marketplace and Wardrobe show featured cosmetics, and the Marketplace shows every bundle instead of only the newest one
- Redeem code in the Marketplace also accepts a friend's referral code. Add friend shows new players where to enter one, above their own code, with how long they have left to use one
- Cosmetics unlocked by linking Discord show a "Link Discord to unlock" action in the Store instead of checkout
- Drag or click the media card's progress bar to jump to that part of the song
- A new panorama for 26.4
- Players on Minecraft 26.4.1 can join 26.4 servers, and the server list no longer shows them as incompatible

### Changed

- The Wardrobe's cape order lists VexminePlus, Vexmine Capes, Wynntils and Minecraft. An order you saved keeps its place for each of them
- Player heads are drawn in 3D
- Sponsored servers show in a random order for each player that stays the same between launches, and only on the Minecraft versions they support
- StreamHider no longer hides the server, your location or chat by default, including on existing installs and in OneConfig profiles. Profiles where you changed StreamHider's settings stay as they are
- LootBeams and Detail Armor Bar's armor durability alerts are off by default. Both are turned off once for existing players, and stay on if you turn them back on
- The media card leaves extras like "(Official Video)" out of song titles
- Colored auras like Crystal Aura take the aura tint again
- Dynamic FOV on 1.8.9 moved to Argentum Extras' Camera Effects settings
- VexminePlus needs Fabric Loader 0.19.5 or newer (0.20.1 on 26.4), OneConfig 1.12.1 and PolyCompose 3.3.0
- Stopped logging warnings about mods that aren't installed

### Removed

- The OptiFine, MinecraftCapes, Cosmetica and Other cape mods sections of the cape order, including equipping Cosmetica capes

### Fixed

- Switching to or renewing an account saved by Vexmine Client works again. VexminePlus now signs in with Vexmine Client's own Microsoft app, as the launcher has since 2.15.1. Accounts you added in game with VexminePlus 1.0 need to sign in once more
- Your Minecraft cape no longer covers capes from other cape mods
- Player heads show your new skin right after you change it, including in the Tab player list
- VexminePlus no longer reconnects and refetches everything every second when the Vexmine+ server keeps dropping the connection
- The 26.4 server compatibility layer works for more servers, such as MCC Island
- The lobby, pause, social and connection screens get smaller at low GUI scales instead of always filling the window
- Fullbright mods like BetterGamma and Gamma Utils no longer wash out the lobby, and lights in the lobby update properly on 1.8.9 with PolyFullBright 1.1.1 or newer
- The lobby wave reveal works with Argentum, and the main menu lobby stays on screen during background resource reloads
- Typing in chat no longer re-checks the whole message for emoji every frame, and the emoji picker search gets typed characters on 1.21.1 and 1.21.11
- Friend limit errors show a readable message, and Add friend says why you can't use a referral code
- The pause screen's media card names Spotify and shows Apple Music's artist and album on Windows, no longer keeps the last song's cover, and no longer shows a made-up time when the player gives no position or length
- The tab list badge shows before the name again on most servers without widening the name column
- Pet and player previews keep the pet and the player's feet above the fade, legs no longer show through boots, and unequipping a glove pair removes both gloves
- Creating a OneConfig profile no longer accepts the Terms of Service again after you declined them
- Debugify users are no longer kicked by some servers' sign checks
- A broken panorama cache no longer drops resource packs
- EvergreenHUD's media buttons no longer block clicks on the main menu and lobby while hidden behind the media card
- Minecraft 1.8.9 only reloads sounds after OneConfig downloads its sounds, instead of all resources
- Resizing the window on the vanilla Options screen no longer adds another Vexmine Client button each time
- The attack cooldown resets after a missed hit on servers that turn off the miss penalty
- The mod metadata names the license the code is under, the GPL with its Minecraft linking exception

## [1.0.3] - 2026-12-20

### Added
- Vexmine Capes has its own place in the Wardrobe's cape order, right below VexminePlus capes. You can move it or turn it off there, and open its menu from the Wardrobe

### Changed
- With Vexmine Capes installed or not, your Minecraft cape is no longer in the cape order list. It still shows when you wear no other cape

## [1.0.2] - 2026-12-19

### Fixed
- The "services with problems: Poly+" warning no longer appears. It came from Polyfrost's status page and was about Polyfrost's own server, not Vexmine+. VexminePlus now checks the Vexmine+ server it is connected to, the same way Vexmine Client does, and warns only when that server can't be reached. Being offline doesn't count. The warning clears by itself within a minute of the server coming back, and the warning button in the lobby checks again when clicked

## [1.0.1] - 2026-12-17

### Added
- A "HUD Previews Behind Menus" setting under Vexmine Client > General, off by default. With it off, HUDs behind the settings and Mods screens look as they do in game instead of showing example content such as a sample boss bar and scoreboard. Edit HUD still shows the previews

## [1.0.0] - 2026-12-15

### Changed
- PolyPlus is now VexminePlus, the companion mod for Vexmine Client. It recognises Vexmine Client, reads its accounts and Terms answer, and uses Lonean's online services
- New Vexmine Client logos on the loading screen, main menu, pause screen and settings, and a new badge on name tags and in the tab list
- The command is `/vexmineplus`
- Minecraft 26.4 builds use Fabric API 0.169.4

### Removed
- World hosting, party voice and crash reports are off unless the build is given its own service keys
