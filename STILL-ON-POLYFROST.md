# Still on Polyfrost

What VexminePlus and Vexmine Client still take from Polyfrost while Lonean's own versions are built, and what was turned off because it belonged to Polyfrost. Tick an item off when it moves to Lonean.

In the code these are marked `TEMPORARY`. The addresses VexminePlus uses are all in `src/main/kotlin/dev/lonean/vexmineplus/Endpoints.kt`.

## VexminePlus

### Data feeds on Polyfrost's server

All come from `https://data-v2.polyfrost.org/oneclient/` (`Endpoints.DATA` and `Endpoints.DATA_DIR`). Lonean's server is planned as `https://data-v2.lonean.dev/vexmine/`. While they are on Polyfrost, `Endpoints.GATED_DOMAINS` also gates `polyfrost.org` behind the Terms. Take it out once nothing uses it.

- [ ] Featured and sponsored servers in Multiplayer: `servers.json` (`FeaturedServers.kt`)
- [ ] Bad mods list: `bad-mods.json` and its explanations in `bad_mods_mds/` (`BadMods.kt`)
- [ ] Terms of Service version: `tos.json` (`LegalDocuments.kt`)
- [ ] Mod order for the Mods screen: `mod-order.txt`. It's read at runtime (`DefaultModOrder.kt`), and the build also downloads it as the offline copy (`downloadModOrder` in `build.gradle.kts`)
- [ ] Modpack changelog: `Polyfrost/DataStorageV2` on GitHub, `data/oneclient/MODPACK_CHANGELOG.md` (`Endpoints.MODPACK_CHANGELOG`, used by `ModpackChangelog.kt`)

### Turned off until Lonean has its own

Polyfrost's keys were taken out of the code. Without these values, release builds ship with the features off. Set them as GitHub secrets on `Loneann/vexmineplus`, or as Gradle properties for a local build. The README lists every name.

- [ ] Epic Online Services app, for world hosting, P2P joining and party voice: `vexmineplus.eos.production.*` (and `testing.*` for tester builds), or `VEXMINEPLUS_EOS_*`
- [ ] Sentry project, for crash reports: `vexmineplus.sentryDsn` or `VEXMINEPLUS_SENTRY_DSN`

### Libraries and build tools from Polyfrost's Maven

All are downloaded from `https://repo.polyfrost.org/releases`. They are open-source libraries, so they keep working. They would only need forks if Lonean wants to change them.

- [ ] polyfrost-gradle, the build plugin (`org.polyfrost.mod.settings` 0.1.9 in `settings.gradle.kts`). `polyfrost.namespace=lonean` in `gradle.properties` keeps it from using Polyfrost's tokens, Maven or publishing
- [ ] OneConfig, the settings framework players also install as a mod (the version comes from the plugin's catalog)
- [ ] PolyCompose, the UI library players also install as a mod (`deps.polycompose`)
- [ ] plusrenderer, bundled in the jar (`deps.plusrenderer`)
- [ ] MediaSession, bundled in the jar, for the media card (`deps.mediasession`)
- [ ] PolyNametag, compiled against only for its compatibility code (`deps.polynametag`)

### Kept on purpose

These still say OneClient or PolyPlus, but they aren't Polyfrost services. Leave them as they are:

- The server channel `oneclient:api`. Servers that support Polyfrost's server API talk to us through it
- The `/polyplus` command, an alias of `/vexmineplus`
- `"breaks": {"polyplus": "*"}` in `fabric.mod.json`, so the game won't start with both mods
- Credits to Polyfrost in `fabric.mod.json`, `README.md` and `CHANGELOG-PolyPlus.md`, since VexminePlus is a fork of their GPL code

## Vexmine Client

The launcher keeps its own list in Vexmine Client's `HOSTING.md`; that file is the one to update. In short, from `packages/vexmine_common/src/constants.rs` and `Cargo.toml`:

- [ ] Game and loader versions: `meta.polyfrost.org` (`METADATA_API_URL`)
- [ ] Mod bundles, curated versions, bundle warnings, bad mods and improvements: `data-v2.polyfrost.org/oneclient/` (`META_URL_BASE`, `meta_data_dir!`). The launcher drops Polyfrost's PolyPlus and Better Cloaks from the bundles as it reads them
- [ ] Crash diagnosis rules: `Polyfrost/CrashData` on GitHub (`CRASH_DATA_URL`)
- [ ] The `plusrenderer` build dependency: `Polyfrost/plusrenderer` on GitHub (`Cargo.toml`)
- [ ] The CurseForge API key, which is Polyfrost's (`CURSEFORGE_API_KEY`)

## Already moved to Lonean

- The Microsoft sign-in app: the launcher since 2.15.1, VexminePlus since 1.1.0
- The Vexmine+ server (`plus.lonean.dev`), the status check, the Terms and Privacy pages, the news feed and the Discord link
- Releases: GitHub Releases of `Loneann/vexmineplus`, instead of Modrinth and CurseForge
