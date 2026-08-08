# RelicsPlugin — Relíquias Mágicas

Plugin para **Paper 1.21.6+** (usa a entidade Happy Ghast, então precisa dessa versão ou mais nova).

## Como compilar

Não consigo compilar aqui no meu ambiente (sem acesso ao repositório do PaperMC), então você vai precisar
buildar localmente. É simples:

1. Instale **JDK 21** e **Maven**.
2. Dentro da pasta do projeto, rode:
   ```
   mvn clean package
   ```
3. O jar final vai estar em `target/RelicsPlugin.jar`.
4. Jogue esse jar na pasta `plugins/` do seu servidor Paper e reinicie.

## Como usar

- `/relics2` abre um baú com as 6 relíquias. Clique em uma para recebê-la no inventário.
- Para **usar** uma relíquia, segure ela na mão e clique com o **botão direito**.

## As 6 relíquias

| # | Nome | Efeito | Cooldown |
|---|------|--------|----------|
| 1 | Relíquia do Osso | Invoca 10 lobos aliados + Resistência I por 10s | 2min30s |
| 2 | Relíquia da Willow | Abre baú com cabeças dos players online; escolher um = controlar seu corpo por 30s | 4min |
| 3 | Bolsa do Ladrão | Olhando pra alguém, abre inventário dela e rouba 1 item + fica invisível 30s. Sem alvo: item aleatório | 45s* |
| 4 | Elytra do Foguete | Planando, clique direito impulsiona como foguete sem gastar nenhum | 3s |
| 5 | Clava do Fluxo | 1º clique: impulso pra cima. 2º clique: dash na direção do olhar. Sem dano de queda | 8s* |
| 6 | Arreio Lendário | Invoca Happy Ghast montável, metade do tamanho, 2.5x mais rápido. Clique de novo dispensa | 60s* |

`*` Esses três cooldowns **não foram especificados** no seu pedido original, então assumi valores razoáveis.
Você pode mudar qualquer cooldown em `config.yml` (`cooldowns:`), sem precisar recompilar.

## Observação importante sobre a Relíquia da Willow

Fisicamente, não existe forma de um plugin "roubar" o input de teclado/mouse de outro jogador real —
cada cliente só controla o próprio personagem. Para simular o efeito "você controla ele", implementei assim:

- O corpo do alvo fica congelado (não se move sozinho).
- Todo movimento que **você** faz é aplicado como delta de posição no corpo do alvo — ou seja, andar, pular,
  olhar em volta etc. do seu personagem "empurra" o corpo do alvo para o mesmo lugar, dando a sensação de
  estar controlando-o.
- Sprint e sneak também são espelhados.
- **Shift + clique direito** enquanto controla alguém abre o inventário real do alvo (dá pra ver, pegar e mover itens).

Isso reproduz bem o efeito visual pedido, mas não é um "hijack" literal do cliente do outro jogador (isso exigiria
um mod client-side, que plugins de servidor não conseguem forçar).

## Sobre o Arreio Lendário

O Happy Ghast é spawnado via API e montado direto no jogador — não precisa literalmente equipar o item de arreio
(`Harness`) do jogo pra isso funcionar, já que o plugin controla a entidade diretamente.

## Estrutura do projeto

```
relics-plugin/
├── pom.xml
├── src/main/resources/
│   ├── plugin.yml
│   └── config.yml
└── src/main/java/com/relics/plugin/
    ├── RelicsPlugin.java        (classe principal, comando /relics2)
    ├── RelicType.java           (definição das 6 relíquias)
    ├── util/
    │   ├── ItemBuilder.java     (cria os itens das relíquias)
    │   └── CooldownManager.java
    ├── gui/
    │   ├── RelicsMenuListener.java   (baú principal /relics2)
    │   ├── WillowMenuListener.java   (baú de cabeças da Willow)
    │   └── ThiefBagMenuListener.java (visualizar/roubar inventário)
    ├── control/
    │   ├── WillowControlManager.java (lógica de "controlar" outro player)
    │   ├── FluxMaceManager.java      (impulso + dash)
    │   └── GhastManager.java         (Happy Ghast montável)
    └── listeners/
        └── RelicEffectListener.java  (dispara os efeitos no clique direito)
```
