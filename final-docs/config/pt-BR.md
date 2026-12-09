---
title: FinalConsoleFilter - Regras
nav: Regras
summary: Escreva as regras no config.yml, com um trecho de texto ou com uma regex.
keywords: [config.yml, HidePatterns, ContainsList, RegexList, regex, filtro, arquivo de log, exemplos, login, issued server command]
related: [commands, troubleshooting]
---
As regras ficam em `plugins/FinalConsoleFilter/config.yml`. Depois de mudar, rode `/consolefilter reload`{copy}.

## Regras com texto

Esconda toda linha que tem um destes textos. É o que a maioria dos servidores precisa.

```yaml
HidePatterns:
  ContainsList:
    - 'moved too quickly'
    - '/tpa'
```

Cada linha é uma regra, entre aspas simples. Maiúsculas e minúsculas não fazem diferença. O arquivo vem com três regras. `abra cadabra` é só de exemplo: pode apagar. As outras duas escondem comandos que os cliques no chat rodam.

## Regras com regex

Esconda linhas que mudam a cada vez, descrevendo como elas são.

```yaml
HidePatterns:
  RegexList:
    - '.*Player \w+ took \d+ damage.*'
```

| Pedaço | Quer dizer |
|---|---|
| `.*` | Qualquer texto, até nenhum |
| `\w+` | Um nome |
| `\d+` | Um número |

A regex tem de descrever a linha **inteira**, então comece e termine com `.*`. Aqui maiúsculas e minúsculas fazem diferença: para ignorar, comece com `(?i)`. A lista vem vazia.

## O que uma regra vê

Uma regra vê só a mensagem, sem a hora, o nível e o nome da thread do começo da linha. Nesta linha, ela vê o que está depois do último `]:`.

```
[12:30:45] [Server thread/WARN]: Steve moved too quickly!
```

Quando um erro é escondido pela mensagem dele, o texto comprido embaixo, o stack trace, some também. Um texto que só está dentro do stack trace não esconde nada.

As linhas escondidas não são salvas em lugar nenhum. Antes de pedir suporte de outro plugin, remova as regras e repita o problema.

## Exemplos

Copie as linhas de que você precisa:

```yaml
HidePatterns:
  ContainsList:
    - 'moved too quickly'
    - 'moved wrongly'
    - 'issued server command: /msg'
  RegexList:
    - '(?i).*can.t keep up.*'
```

| Regra | O que esconde |
|---|---|
| `moved too quickly` | Os avisos de jogadores que andam rápido |
| `moved wrongly` | Os avisos de jogadores que andam errado |
| `issued server command: /msg` | As mensagens privadas dos jogadores, se o seu servidor escreve os comandos no log |
| `(?i).*can.t keep up.*` | O aviso de um servidor atrasado |

A última esconde um problema de verdade: use só por um tempo.
