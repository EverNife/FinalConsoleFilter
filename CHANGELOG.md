# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project follows
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [2.0.1] - 2026-12-09

Rebuilt on EverNifeCore 3.x: the rules, the config, the command and the `java.util.logging` hook live
in a platform-neutral `common` module, and the Bukkit plugin adds only the Log4j hook.

Needs [EverNifeCore](https://github.com/EverNife/EverNifeCore/releases) 3.x (`3.0.1-alpha.72` or newer); it does not
run on EverNifeCore 2.x.

### Changed

- **The jar is called `FinalConsoleFilter-<version>-Minecraft.jar`.** Delete the old `FinalConsoleFilter-1.0.7.jar`
  from `plugins/` when you update.
- **Commands and messages follow the 3.x command and locale engines** - `addRegex` answers to any
  casing, the rule arguments are a variadic tail, and the messages use `${rule}`.
- **Delete `plugins/FinalConsoleFilter/localization/lang_XX.yml`** and let the plugin seed it again:
  the five rule messages keep their keys, so an installed file keeps the 1.0.7 text, whose `%rule%`
  is no longer replaced; the `add` and `addRegex` descriptions moved to new keys, leaving the old
  entries unread.
- **An unknown subcommand and a failing subcommand get the core's answers** - `Unknown subcommand
  [..]! Available: ...` instead of `Parameters error, please use /<label> help`, and `Something went
  wrong running this command - it has been reported to the server log.` (for instance for an invalid
  regex in `addRegex`) instead of the server's internal-error message.
- **The core adds a `FinalConsoleFilter successfully enabled!` console line** at the end of every
  enable, seeds a `DebugMode.enabled: false` block in `config.yml`, and unregisters `/consolefilter`
  on every disable, logging a `Removing existent command` / `Removing existent alias` warning for each
  label. An unreadable `config.yml` is copied to `config.yml.bak` (it was `config.yml.corrupted`).
- **Clicking a `list` entry runs a link that expires after 30 minutes**, still gated by
  `finalconsolefilter.command.remove`.
- **The filters are removed when the plugin disables**, and the `java.util.logging` hook gives back
  the filter it replaced. A disabled plugin no longer filters.
- **`config.yml` keeps the casing you wrote in `ContainsList`**; matching still ignores case.
- **`ContainsList` and `RegexList` carry a comment the plugin rewrites on every enable and reload**,
  so a note edited into either comment goes back to the plugin's text.
- **The public API moved** to `br.com.finalcraft.finalconsolefilter.common` (and `.minecraft` for the
  Log4j hook), with `CFSettings.addContains` / `addRegex` / `removeRule` in place of the mutable
  lists. Published to Maven Local as `br.com.finalcraft:finalconsolefilter-common`.

### Fixed

- **`/consolefilter add <several words>` answers with the whole phrase**, not only its first word.
- **Adding or removing a rule while the server logs from another thread** no longer risks a
  `ConcurrentModificationException` inside that thread's log call.
- **A log line with no message** no longer throws inside the filter when a regex rule exists.
- **The `list` hover says "Click"** and names the right kind of rule.

### Removed

- **`SystemFilter`**, which replaced `System.out` with a wrapper that filtered nothing.
