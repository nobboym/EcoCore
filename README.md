# EcoCore

**Minecraft Paper plugin** · Java 21 · v1.1.0 · [nob_boy](https://github.com/nobboym)

[Download the latest JAR](https://github.com/nobboym/EcoCore/releases/latest) · [Commands, permissions and API](REFERENCE.md) · [All plugins](https://github.com/nobboym)

**Server economy, player homes and random teleportation.** Manage balances, homes, travel and transaction history on a survival server. EcoCore extends the EssentialsX core with rank settings, payment summaries, home history and in-game administration.

## Using EcoCore

Try `/wallet`, `/pay <player> 1k` and `/payhistory`. Use `/sethome <name>`, `/home <name>`, `/homelist` and `/homelimit` to manage homes.

Use `/ecocore wiki` for the in-game reference. Open `/ecocore editor` to change settings or run `/ecocore reload` after editing files. `/ecoplaceholders` lists the available placeholders.

Remote Ender Chest commands such as `/ec` require `essentials.enderchest`. See the [permission reference](REFERENCE.md#permissions) for staff inspection and editing.

## Configuration

Set ranks, history, teleport rules and messages in the source files below. The build combines the EcoCore settings and messages into `ecocore.yml`. Configure rank names for your own server.

[config.yml](src/main/resources/config.yml) · [messages.yml](src/main/resources/messages.yml)

## Upstream and license

EcoCore uses the [EssentialsX 2.22.0 source](https://github.com/EssentialsX/Essentials/tree/100f575293afff1c2bc8e1468ce1cffc153319fc). The upstream authors are credited in the [plugin descriptor](src/main/resources/plugin.yml) and [notice](src/main/resources/META-INF/EcoCore-NOTICE.txt). See the [GNU GPL v3](src/main/resources/META-INF/EcoCore-COPYING.txt).

## Build and install

Build with the unmodified EssentialsX 2.22.0 core. Gradle can fetch and verify the pinned release, or you can pass `-PessentialsJar=/path/to/EssentialsX-2.22.0.jar`. Install EcoCore alone as the core provider. Running a second Essentials core alongside it would conflict.

1. Install JDK 21 and Gradle 8.12.
2. Run `gradle build` from the repository root.
3. Copy the JAR from `build/libs/` to the Paper `plugins/` directory and restart the server.
