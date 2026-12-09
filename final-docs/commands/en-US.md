---
title: FinalConsoleFilter - Commands and permissions
nav: Commands and permissions
summary: Every command, its permission and an example to copy.
keywords: [command list, permission node, /consolefilter, /finalconsolefilter, add, addregex, remove, list, reload, finalconsolefilter.command]
related: [config, installation]
---
The command is `/finalconsolefilter`, and `/consolefilter` is its alias. They work in the game and in the console.

| Command | What it does | Permission |
|---|---|---|
| [/consolefilter add](#consolefilter-add) | Hides the lines with a text | `finalconsolefilter.command.add`{copy} |
| [/consolefilter addregex](#consolefilter-addregex) | Hides the lines that match a regex | `finalconsolefilter.command.addregex`{copy} |
| [/consolefilter remove](#consolefilter-remove) | Removes a rule | `finalconsolefilter.command.remove`{copy} |
| [/consolefilter list](#consolefilter-list) | Shows the rules | `finalconsolefilter.command.list`{copy} |
| [/consolefilter reload](#consolefilter-reload) | Reads the file again | `finalconsolefilter.command.reload`{copy} |

Give them only to staff you trust: who hides lines can hide what they do.

## /consolefilter add

Hides every line that has this text, in any part of it.

```
/consolefilter add moved too quickly
```

**Usage:** `/consolefilter add <Text...>`

The text can have spaces, and goes without quotes. A short text hides too much: `add a` hides almost everything.

## /consolefilter addregex

Hides every line that matches this regex **from the beginning to the end**.

```
/consolefilter addregex .*lost connection.*
```

**Usage:** `/consolefilter addregex <Regex...>`

If you do not know regex, use `add`. See [Rules with regex](wiki:config#rules-with-regex).

## /consolefilter remove

Removes a rule, and the lines come back.

```
/consolefilter remove moved too quickly
```

**Usage:** `/consolefilter remove <Regex|Text...>`

Write the whole rule, as it is in `config.yml`.

## /consolefilter list

Shows the rules in the chat. Put the mouse over one to read it, and click to remove it.

```
/consolefilter list
```

Use it in the game. The console only shows the numbers of the rules: there, open `config.yml`.

## /consolefilter reload

Reads the rules of `config.yml` again, without a restart.

```
/consolefilter reload
```
