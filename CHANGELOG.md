# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project follows
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [2.0.1] - 2026-09-24

Rebuilt on EverNifeCore 3.x: the rules, the config, the command and the `java.util.logging` hook live
in a platform-neutral `common` module, and the Bukkit plugin adds only the Log4j hook. Contract
changes are listed in [CONTRACT-CHANGES.md](CONTRACT-CHANGES.md).

### Changed

- **Commands and messages follow the 3.x command and locale engines** - `addRegex` answers to any
  casing, the rule arguments are a variadic tail, and the messages use `${rule}`. See
  CONTRACT-CHANGES.md.
- **A rule that starts with `-` needs `--` in front of it** (`/consolefilter add -- -foo`): the 3.x
  command engine reads the first token as a flag.
- **Clicking a `list` entry runs a link that expires after 30 minutes**, still gated by
  `finalconsolefilter.command.remove`.
- **The filters are removed when the plugin disables**, and the `java.util.logging` hook gives back
  the filter it replaced. A disabled plugin no longer filters.
- **`config.yml` keeps the casing you wrote in `ContainsList`**; matching still ignores case.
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
