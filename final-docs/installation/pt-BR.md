---
title: FinalConsoleFilter - Instalação
nav: Instalação
summary: Coloque dois jars no servidor e reinicie.
keywords: [instalar, baixar, requisitos, evernifecore, dependência, jar, java]
related: [commands, config, troubleshooting]
---
## Instalar

1. Coloque o [EverNifeCore 3](https://github.com/EverNife/EverNifeCore/releases/tag/v3.0.1-alpha.72) em `plugins/`.
2. Coloque o `FinalConsoleFilter-2.0.1-Minecraft.jar` em `plugins/`.
3. Reinicie o servidor.

Ele roda no Bukkit, no Spigot e nos servidores feitos a partir deles, como o Paper, com Java 8 ou mais novo.

> [!WARNING]
> O EverNifeCore 2 não funciona com esta versão. Use um que comece com 3.

## Atualizar da 1.0.7

A versão 2 precisa do EverNifeCore 3, então todos os plugins que usam o EverNifeCore mudam juntos.

1. Pare o servidor.
2. Apague o `FinalConsoleFilter-1.0.7.jar` e o jar do EverNifeCore 2 de `plugins/`.
3. Apague a pasta `plugins/FinalConsoleFilter/localization/`. As mensagens antigas mostram `%rule%` em vez da regra.
4. Coloque os dois jars novos em `plugins/` e ligue o servidor.

As suas regras do `config.yml` ficam.

## Veja funcionando

O plugin vem com uma regra para o texto `abra cadabra`. Escreva no chat:

```
Olá
```

```
abra cadabra
```

A primeira linha aparece no console e a segunda não. Os jogadores veem as duas: só o console e o arquivo de log são filtrados.

## Os arquivos que ele cria

Eles ficam em `plugins/FinalConsoleFilter/`.

| Arquivo | O que é |
|---|---|
| `config.yml` | As [regras](wiki:config) |
| `localization/` | As mensagens, em inglês e português do Brasil |

Para mudar o plugin para português, rode `/eclocale set FinalConsoleFilter PT_BR`{copy}, um comando do EverNifeCore. A permissão é `evernifecore.command.fclocale`{copy}.
