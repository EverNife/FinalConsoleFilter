---
title: FinalConsoleFilter - Solução de problemas
nav: Solução de problemas
summary: Ache o que está acontecendo, e como resolver.
keywords: [erro, não funciona, não carrega, a linha continua aparecendo, failed to load regex, stack trace, inicialização, perguntas]
related: [config, commands, installation]
---
## O plugin não carrega

Falta o EverNifeCore, ou ele é a versão 3. Esta versão precisa do [EverNifeCore 2.0.4](https://github.com/EverNife/EverNifeCore/releases/tag/v2.0.4.4).

## A linha continua aparecendo

- Você editou o arquivo e não rodou `/consolefilter reload`{copy}.
- A regra tem a hora ou o nível da linha. Veja [O que uma regra vê](wiki:config#o-que-uma-regra-ve).
- O texto tem um número ou um nome que muda. Use um pedaço menor dele.
- É uma regex sem `.*` no começo e no fim.
- Ela aparece enquanto o servidor liga. O plugin só esconde o que vem depois que ele carrega.
- É um erro que um plugin escreve fora do log do servidor. Este plugin não consegue esconder.

## "Failed to load regex [...]"

A regex entre os colchetes está escrita errado. As outras regras continuam funcionando. Corrija essa no `config.yml` e rode `/consolefilter reload`{copy}.

Com o `/consolefilter addregex`, o mesmo erro mostra um erro interno, e nada é salvo.

## Uma linha de que eu preciso sumiu

Uma regra está curta demais. No jogo, rode `/consolefilter list`{copy} e clique na regra para remover.

## A resposta mostra só a primeira palavra da regra

A regra inteira foi salva. Esta versão só escreve a primeira palavra na resposta do `add`.
