---
summary: "Gratuito: esconde do console e do arquivo de log as linhas que você escolher, por um trecho de texto ou por regex."
---
Algum plugin ou mod repete o mesmo aviso cem vezes por minuto, e a linha de que você precisa some no meio. O FinalConsoleFilter esconde as linhas que você escolher, do console e do arquivo de log. Gratuito, para Bukkit, Spigot e Paper.

## Um comando basta

```
/consolefilter add moved too quickly
```

A partir daí, toda linha com esse texto fica escondida. Maiúsculas e minúsculas não fazem diferença.

## Para os casos difíceis, uma regex

Quando a linha muda a cada vez, escreva uma regra que a descreve. Veja [Regras com regex](wiki:config#regras-com-regex).

## Fácil de desfazer

`/consolefilter list` mostra todas as regras no chat, e um clique remove uma. As linhas voltam na hora.

Todos os comandos, permissões e opções estão na [documentação](wiki:home).
