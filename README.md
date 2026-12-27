<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="https://raw.githubusercontent.com/Loneann/vexmineclient/main/branding/vexmine-logo-dark-bg.png" />
  <img src="https://raw.githubusercontent.com/Loneann/vexmineclient/main/branding/vexmine-logo-light-bg.png" alt="Vexmine Client" width="480" />
</picture>

# VexminePlus

</div>

VexminePlus is the companion mod for [Vexmine Client](https://lonean.dev/projects/vexmineclient). It adds Vexmine Client's online features to the game. Vexmine Client installs and updates it for you.

VexminePlus is a fork of Polyfrost's [PolyPlus](https://github.com/Polyfrost/PolyPlus), released under the same GPL-3.0 license.

### Host a world

Pick a world from the main menu, or use the button that replaces "Open to LAN", and your friends can join without any port forwarding (they need VexminePlus too).

- Choose the game mode and whether cheats are allowed
- Invite single friends, a group or your party
- Share your resource pack with everyone who joins using `/vexmineplus sharepack`
- Works with Simple Voice Chat
- Regular LAN hosting is still there

### Friends and chat

Open the Social menu with `Shift+K`, or from the lobby.

- Add friends by username
- Direct messages and group chats
- Block players
- See your world invites and rejoin worlds you were invited to

### Cosmetics

Capes, wings, head and face items, gloves, feet, auras, back and shoulder items, plus pets on modern versions and emotes from an emote wheel.

- Try things on in the wardrobe and buy new ones from the marketplace
- Choose whose cosmetics you see for each type: everyone, friends only, just yourself or nobody
- A badge on nametags and in the tab list shows who else uses VexminePlus

### Parties and voice chat

Start a party with your friends and it follows you between worlds and servers.

- Voice chat for the whole party, with voice activity or push to talk (`V`)
- Proximity mode, where you hear party members from the direction they're standing in
- Play Together moves everyone to the leader's server or hosted world
- Your party sees your lobby scene, and you can share your own captures with them
- Ping blocks, players and dropped items with middle click, or hold it for a wheel of ping types

### The lobby

The main menu is a live 3D lobby made from places you've played. While you play, VexminePlus saves scenes from your worlds and servers, and the lobby rebuilds one behind the menu and puts your player in it.

- Pages for multiplayer, singleplayer, your wardrobe, the cosmetics marketplace, friends, stats and news from the Lonean blog
- Browse and watch your Replay Mod or Flashback recordings from the Replays page
- Pick how the scene reveals itself, what time of day it shows and which music plays
- Save the spot you're standing on as a scene, rename scenes and pin the one you like most
- Switch to the classic VexminePlus main menu (Quickplay, featured servers and a player preview) or back to vanilla

### Pause screen

The pause screen shows your player next to the menu and has shortcuts to the wardrobe, your party and your replay recording. There's a compact style too, or you can keep the vanilla one with VexminePlus's buttons beside it.

### Chat emoji

Type a shortcode like `:sob:` and it turns into an emoji. You get suggestions while you type, and there's a picker next to the chat box.

### Extras

- A first launch setup screen for toggle sprint, motion blur, GUI scale and other Vexmine Client mods
- A branded loading screen
- A warning when your memory allocation is hurting performance
- A raw input switch in the controls screen (1.8.9)

## Terms of Service

The online features need you to accept the Lonean [Terms of Service](https://lonean.dev/legal/terms) and [Privacy Policy](https://lonean.dev/legal/privacy). If you decline, parties, voice, hosting, friends, chat and cosmetics stay off. You can change your answer under Privacy in the VexminePlus settings, or in Vexmine Client.

## Compatibility

VexminePlus doesn't work together with Auto Reauth or with wWaypoints older than 0.9.0. Don't install it next to Polyfrost's PolyPlus.

## Supported versions

- Minecraft 1.8.9 on Ornithe.
- Minecraft 1.21.1, 1.21.11, 26.1-26.3, and 26.4 on Fabric.

VexminePlus needs [OneConfig](https://modrinth.com/mod/oneconfig), the Compose Multiplatform mod and Fabric Language Kotlin. The Fabric builds also need Fabric API.

## Downloads

Every release is on [GitHub Releases](https://github.com/Loneann/vexmineplus/releases), with one jar per Minecraft version and a `manifest.json` that Vexmine Client reads to install the right one.

## Building

Gradle has to run on JDK 25; the 1.21 builds also need JDK 21 installed. The build uses Polyfrost's [polyfrost-gradle](https://github.com/Polyfrost/polyfrost-gradle) plugin, with its settings under `lonean.*` instead of `polyfrost.*`.

```
./gradlew ":26.4-fabric:build"
./gradlew polyCheck   # the checks CI runs, for the active version
./gradlew polyFix     # fixes what it can, such as formatting
```

`-Plonean.beta=true` (or `LONEAN_BETA=true`) makes a tester build, which uses the staging backend.

World hosting, party voice and crash reports use services whose keys are not in the source. Pass them at build time, or the jar builds with those features off:

| Gradle property | Environment variable |
|---|---|
| `vexmineplus.sentryDsn` | `VEXMINEPLUS_SENTRY_DSN` |
| `vexmineplus.eos.production.productId` | `VEXMINEPLUS_EOS_PRODUCTION_PRODUCT_ID` |
| `vexmineplus.eos.production.sandboxId` | `VEXMINEPLUS_EOS_PRODUCTION_SANDBOX_ID` |
| `vexmineplus.eos.production.deploymentId` | `VEXMINEPLUS_EOS_PRODUCTION_DEPLOYMENT_ID` |
| `vexmineplus.eos.production.clientId` | `VEXMINEPLUS_EOS_PRODUCTION_CLIENT_ID` |
| `vexmineplus.eos.production.clientSecret` | `VEXMINEPLUS_EOS_PRODUCTION_CLIENT_SECRET` |

Use `testing` instead of `production` for a second Epic Online Services app used by tester builds and the staging backend. The values end up in `vexmineplus-secrets.properties` inside the jar.

The web addresses VexminePlus uses are in `src/main/kotlin/dev/lonean/vexmineplus/Endpoints.kt`. Some still point at Polyfrost while Lonean's own servers are set up; they are marked `TEMPORARY` there. [STILL-ON-POLYFROST.md](STILL-ON-POLYFROST.md) lists everything still taken from Polyfrost.

## Support

- Report bugs on [GitHub](https://github.com/Loneann/vexmineplus/issues) or ask on the [Lonean Discord](https://discord.com/invite/lonean).
