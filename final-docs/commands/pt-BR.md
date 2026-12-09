---
title: FinalConsoleFilter - Comandos e permissões
nav: Comandos e permissões
summary: Todos os comandos, a permissão de cada um e um exemplo para copiar.
keywords: [lista de comandos, nó de permissão, /consolefilter, /finalconsolefilter, add, addregex, remove, list, reload, finalconsolefilter.command]
related: [config, installation]
---
O comando é `/finalconsolefilter`, e `/consolefilter` é o atalho dele. Funcionam no jogo e no console.

| Comando | O que faz | Permissão |
|---|---|---|
| [/consolefilter add](#consolefilter-add) | Esconde as linhas com um texto | `finalconsolefilter.command.add`{copy} |
| [/consolefilter addregex](#consolefilter-addregex) | Esconde as linhas que casam com uma regex | `finalconsolefilter.command.addregex`{copy} |
| [/consolefilter remove](#consolefilter-remove) | Remove uma regra | `finalconsolefilter.command.remove`{copy} |
| [/consolefilter list](#consolefilter-list) | Mostra as regras | `finalconsolefilter.command.list`{copy} |
| [/consolefilter reload](#consolefilter-reload) | Lê o arquivo de novo | `finalconsolefilter.command.reload`{copy} |

Dê só à equipe em que você confia: quem esconde linhas pode esconder o que faz.

## /consolefilter add

Esconde toda linha que tem este texto, em qualquer parte dela.

```
/consolefilter add moved too quickly
```

**Uso:** `/consolefilter add <Text...>`

O texto pode ter espaços, e vai sem aspas. Um texto curto esconde demais: `add a` esconde quase tudo.

## /consolefilter addregex

Esconde toda linha que casa com esta regex **do começo ao fim**.

```
/consolefilter addregex .*lost connection.*
```

**Uso:** `/consolefilter addregex <Regex...>`

Se você não conhece regex, use o `add`. Veja [Regras com regex](wiki:config#regras-com-regex).

## /consolefilter remove

Remove uma regra, e as linhas voltam.

```
/consolefilter remove moved too quickly
```

**Uso:** `/consolefilter remove <Regex|Text...>`

Escreva a regra inteira, como ela está no `config.yml`.

## /consolefilter list

Mostra as regras no chat. Passe o mouse em cima de uma para ler, e clique para remover.

```
/consolefilter list
```

Use no jogo. O console só mostra os números das regras: lá, abra o `config.yml`.

## /consolefilter reload

Lê as regras do `config.yml` de novo, sem reiniciar.

```
/consolefilter reload
```
