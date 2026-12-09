---
summary: "Free: hides from the console and the log file the lines you choose, by a piece of text or by a regex."
---
Some plugin or mod repeats the same warning a hundred times a minute, and the line you need disappears in the middle. FinalConsoleFilter hides the lines you choose, from the console and from the log file. Free, for Bukkit, Spigot and Paper.

## One command is enough

```
/consolefilter add moved too quickly
```

From now on, every line with this text is hidden. Upper and lower case make no difference.

## For harder cases, a regex

When the line changes every time, write a rule that describes it. See [Rules with regex](wiki:config#rules-with-regex).

## Easy to undo

`/consolefilter list` shows all the rules in the chat, and a click removes one. The lines come back at once.

Every command, permission and setting is in the [documentation](wiki:home).
