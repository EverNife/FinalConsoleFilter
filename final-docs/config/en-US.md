---
title: FinalConsoleFilter - Rules
nav: Rules
summary: Write the rules in config.yml, with a piece of text or with a regex.
keywords: [config.yml, HidePatterns, ContainsList, RegexList, regex, filter, log file, examples, login, issued server command]
related: [commands, troubleshooting]
---
The rules are in `plugins/FinalConsoleFilter/config.yml`. After you change it, run `/consolefilter reload`{copy}.

## Rules with text

Hide every line that has one of these texts. This is what most servers need.

```yaml
HidePatterns:
  ContainsList:
    - 'moved too quickly'
    - '/tpa'
```

Each line is a rule, between single quotes. Upper and lower case make no difference. The file comes with three rules. `abra cadabra` is only an example: you can delete it. The other two hide commands that clicks in the chat run.

## Rules with regex

Hide lines that change every time, by describing what they look like.

```yaml
HidePatterns:
  RegexList:
    - '.*Player \w+ took \d+ damage.*'
```

| Piece | It means |
|---|---|
| `.*` | Any text, even none |
| `\w+` | A name |
| `\d+` | A number |

The regex must describe the **whole** line, so start and end it with `.*`. Here upper and lower case make a difference: to ignore it, start with `(?i)`. The list comes empty.

## What a rule sees

A rule sees only the message, without the time, the level and the name of the thread at the beginning of the line. In this line, it sees what is after the last `]:`.

```
[12:30:45] [Server thread/WARN]: Steve moved too quickly!
```

When an error is hidden by its message, the long text below it, the stack trace, is hidden too. A text that is only inside the stack trace does not hide anything.

The hidden lines are not saved anywhere. Before you ask for support for another plugin, remove the rules and repeat the problem.

## Examples

Copy the lines you need:

```yaml
HidePatterns:
  ContainsList:
    - 'moved too quickly'
    - 'moved wrongly'
    - 'issued server command: /msg'
  RegexList:
    - '(?i).*can.t keep up.*'
```

| Rule | What it hides |
|---|---|
| `moved too quickly` | The warnings of players who move fast |
| `moved wrongly` | The warnings of players who move wrongly |
| `issued server command: /msg` | The private messages of players, if your server writes commands in the log |
| `(?i).*can.t keep up.*` | The warning of a server that is late |

The last one hides a real problem: use it only for a while.
