---
title: FinalConsoleFilter - Troubleshooting
nav: Troubleshooting
summary: Find what you see happening, and how to fix it.
keywords: [error, not working, does not load, line still appears, failed to load regex, stack trace, startup, faq]
related: [config, commands, installation]
---
## The plugin does not load

EverNifeCore is missing, or it is version 2. This version needs [EverNifeCore 3](https://github.com/EverNife/EverNifeCore/releases/tag/v3.0.1-alpha.72).

## The line still appears

- You edited the file and did not run `/consolefilter reload`{copy}.
- The rule has the time or the level of the line. See [What a rule sees](wiki:config#what-a-rule-sees).
- The text has a number or a name that changes. Use a smaller piece of it.
- It is a regex without `.*` at the beginning and at the end.
- It appears while the server starts. The plugin only hides what comes after it loads.
- It is an error that a plugin prints outside the log of the server. This plugin cannot hide it.

## "Failed to load regex [...]"

The regex between the brackets is written wrong. The other rules keep working. Fix this one in `config.yml` and run `/consolefilter reload`{copy}.

With `/consolefilter addregex`, the same mistake answers "Something went wrong running this command", and nothing is saved.

## A line I need disappeared

A rule is too short. In the game, run `/consolefilter list`{copy} and click the rule to remove it.
