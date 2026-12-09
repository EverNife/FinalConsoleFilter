---
title: FinalConsoleFilter - Installation
nav: Installation
summary: Put two jars on the server and restart.
keywords: [install, download, requirements, evernifecore, dependency, jar, java]
related: [commands, config, troubleshooting]
---
## Install

1. Put [EverNifeCore 3](https://github.com/EverNife/EverNifeCore/releases/tag/v3.0.1-alpha.72) in `plugins/`.
2. Put `FinalConsoleFilter-2.0.1-Minecraft.jar` in `plugins/`.
3. Restart the server.

It runs on Bukkit, Spigot and the servers made from them, such as Paper, with Java 8 or newer.

> [!WARNING]
> EverNifeCore 2 does not work with this version. Use one that starts with 3.

## Update from 1.0.7

Version 2 needs EverNifeCore 3, so every plugin that uses EverNifeCore changes together.

1. Stop the server.
2. Delete `FinalConsoleFilter-1.0.7.jar` and the jar of EverNifeCore 2 from `plugins/`.
3. Delete the folder `plugins/FinalConsoleFilter/localization/`. The old messages show `%rule%` and not the rule.
4. Put the two new jars in `plugins/` and start the server.

Your rules in `config.yml` stay.

## See it working

The plugin comes with a rule for the text `abra cadabra`. Write in the chat:

```
Hello
```

```
abra cadabra
```

The first line appears in the console and the second does not. The players see both: only the console and the log file are filtered.

## The files it creates

They are in `plugins/FinalConsoleFilter/`.

| File | What it is |
|---|---|
| `config.yml` | The [rules](wiki:config) |
| `localization/` | The messages, in English and Brazilian Portuguese |

To change the plugin to Portuguese, run `/eclocale set FinalConsoleFilter PT_BR`{copy}, a command of EverNifeCore. The permission is `evernifecore.command.fclocale`{copy}.
