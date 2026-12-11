# YT Auto: solução de problemas

[English](troubleshooting.md) · **Português (Brasil)** · [Español](troubleshooting.es.md)

Voltar ao [README](../README.pt-BR.md).

- [O YT Auto não aparece no carro, ou o carro mostra só o player](#o-yt-auto-não-aparece-no-carro-ou-o-carro-mostra-só-o-player)
  - [Por que acontece](#por-que-acontece)
  - [Passo 1. Veja o aviso no app do celular](#passo-1-veja-o-aviso-no-app-do-celular)
  - [Passo 2. Reinstale pelo KingInstaller (método padrão)](#passo-2-reinstale-pelo-kinginstaller-método-padrão)
  - [Passo 3. Reinstale pelo método Shizuku do KingInstaller](#passo-3-reinstale-pelo-método-shizuku-do-kinginstaller)
  - [Passo 4. Se o Shizuku também não funcionar](#passo-4-se-o-shizuku-também-não-funcionar)
  - [Passo 5. Ative Fontes desconhecidas no Android Auto](#passo-5-ative-fontes-desconhecidas-no-android-auto)
  - [Passo 6. Confira o inicializador no carro](#passo-6-confira-o-inicializador-no-carro)
- [Outros problemas](#outros-problemas)
- [Ainda não resolveu? Abra uma issue](#ainda-não-resolveu-abra-uma-issue)

## O YT Auto não aparece no carro, ou o carro mostra só o player

Sintomas:

- O YT Auto não está na lista de apps do carro, nem em **Personalizar inicializador** > **Apps ocultos**.
- Ou o carro mostra só um player de mídia (abas como Histórico e Inscrições, sem vídeo), e o celular diz
  **"Abra o YT Auto pela lista de apps do carro"**.

### Por que acontece

O Android Auto só mostra o app completo (a tela de vídeo) para apps que ele acha que vieram da Play Store. O YT Auto
não está na Play Store, então precisa ser instalado de um jeito que grave a **Play Store como instaladora**. É isso
que o KingInstaller faz.

Abrir o `.apk` direto, instalar por um gerenciador de arquivos ou pelo navegador, ou um `adb install` simples gravam o
instalador de pacotes do celular, e o carro volta a mostrar só o player. **Isso vale também para toda atualização.**

Siga os passos na ordem e pare assim que funcionar. Depois de cada passo, force a parada do Android Auto (ou reinicie
o celular) e conecte de novo ao carro.

### Passo 1. Veja o aviso no app do celular

<img src="help/app-banner.pt-BR.jpg" alt="Aviso do YT Auto: O YT Auto não ficou registrado como da Play Store" width="360">

Abra o **YT Auto** no celular. Se o aviso acima aparecer no topo, a Play Store não foi gravada como instaladora:

- **"Reinstale pelo KingInstaller"**: você instalou o YT Auto de outro jeito. Vá para o passo 2.
- **"O YT Auto não ficou registrado como da Play Store ... escolha outro método (Shizuku ou Root)"**: o KingInstaller
  está no celular, mas o método padrão dele não funcionou neste aparelho. Vá para o passo 3.

Sem aviso? O instalador está certo; vá para os passos 5 e 6.

### Passo 2. Reinstale pelo KingInstaller (método padrão)

1. Baixe o `.apk` mais recente do YT Auto em [Releases](https://github.com/begati/yt-auto/releases) e o `.apk` mais
   recente do KingInstaller em <https://github.com/fcaronte/KingInstaller/releases>.
2. Instale o KingInstaller abrindo o APK dele normalmente (permita "instalar apps desconhecidos" para o navegador ou
   gerenciador de arquivos, se pedir).
3. Abra o KingInstaller, toque em **Selecione o APK para instalar** e escolha o `.apk` do YT Auto.
4. Deixe os métodos (Oppo/Realme/OnePlus, Root, Shizuku) **desligados**, toque em **Instalar como king** e confirme.
5. Veja a linha vermelha no topo do KingInstaller. Funcionou quando ela mostra **"Installed by: com.android.vending"**
   e o "Requested by" é um instalador de pacotes (não `com.android.shell`).
   **"Installed by: com.google.android.packageinstaller"** (ou "pode NÃO ser compatível com AA") quer dizer que esse
   método não funciona no seu celular: vá para o passo 3.

Em celulares **Oppo, realme e OnePlus**, tente primeiro o método **Oppo/Realme/OnePlus** do KingInstaller (ligue e
depois Instalar como king). Em celular com **root**, o método **Root** é o mais simples (veja o passo 4).

### Passo 3. Reinstale pelo método Shizuku do KingInstaller

O [Shizuku](https://shizuku.rikka.app/) deixa o KingInstaller instalar apps com mais permissões, sem root e sem
computador. Ele precisa de uma rede Wi-Fi (qualquer uma, não precisa de internet) para a **Depuração sem fio** do
Android.

Em **Xiaomi, Redmi e POCO** (HyperOS, MIUI), é este o passo que funciona: um usuário confirmou num Xiaomi
([#15](https://github.com/begati/yt-auto/issues/15)), e o autor do KingInstaller num POCO F6 com Android 16. O que
fez funcionar, tudo neste passo:

1. Ligue as duas opções extras do Xiaomi do 3.2 (**Instalar via USB** e **Depuração USB (configurações de
   segurança)**).
2. Deixe a economia de bateria do Shizuku em **Sem restrições** (3.2), pareie e inicie o Shizuku (3.3).
3. Desinstale o YT Auto e reinstale pelo método Shizuku (3.4).

Se mesmo assim o HyperOS impedir o Shizuku de iniciar, vá para o passo 4.

Se você ligou o Shizuku no KingInstaller e apareceu **"Shizuku não está em execução"**, é porque o app Shizuku precisa
estar instalado e iniciado antes. É isso que este passo faz.

#### 3.1 Instale o Shizuku

Baixe pela [Play Store](https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api) ou em
<https://github.com/RikkaApps/Shizuku/releases> e abra. Permita as notificações dele: o pareamento é feito por uma
notificação.

<img src="help/shizuku-off.pt-BR.jpg" alt="Shizuku não está em execução, com os botões Pareamento e Começar" width="300">

#### 3.2 Ative as Opções do desenvolvedor

Toque 7 vezes no número da versão e depois abra as Opções do desenvolvedor. O caminho muda conforme a marca:

| Celular | Toque 7 vezes | Opções do desenvolvedor |
|---|---|---|
| Xiaomi, Redmi, POCO (HyperOS, MIUI) | Configurações > Sobre o telefone > **Versão do SO** (ou Versão da MIUI) | Configurações > Configurações adicionais > Opções do desenvolvedor |
| Samsung (One UI) | Configurações > Sobre o telefone > Informações do software > **Número de compilação** | Configurações > Opções do desenvolvedor (no fim da lista) |
| Pixel, Motorola, Nokia | Configurações > Sobre o telefone > **Número da versão** | Configurações > Sistema > Opções do desenvolvedor |
| OnePlus, OPPO, realme (OxygenOS, ColorOS) | Configurações > Sobre o dispositivo > Versão > **Número da versão** | Configurações > Configurações adicionais (ou Configurações do sistema) > Opções do desenvolvedor |

Os nomes mudam um pouco entre versões; a busca das Configurações encontra "Número da versão" e "Opções do
desenvolvedor".

Nas Opções do desenvolvedor, ligue a **Depuração USB**.

**Só Xiaomi, Redmi e POCO:** ligue também **Instalar via USB** e **Depuração USB (configurações de segurança)**, se
existirem (podem pedir login na conta Mi e um chip no celular). Sem elas, o Android recusa instalações feitas pelo
Shizuku. Em Configurações > Apps > Shizuku > Economia de bateria, escolha **Sem restrições**, para o
HyperOS não fechar o Shizuku em segundo plano.

#### 3.3 Pareie e inicie o Shizuku

<img src="help/shizuku-pairing.pt-BR.jpg" alt="Passos de pareamento do Shizuku, com a notificação procurando o serviço de pareamento" width="300" align="right">

1. Conecte o celular a uma rede Wi-Fi.
2. No Shizuku, em **Começar pela Depuração via Wireless**, toque em **Pareamento**. O Shizuku mostra os passos e uma
   notificação "Procurando serviço de pareamento".
3. Toque em **Opções do Desenvolvedor** nessa tela, depois toque no **texto** "Depuração sem fio" (não só no botão)
   para abrir a página dela, e ligue.
4. Toque em **Parear o dispositivo com código de pareamento**. Aparece um código de seis dígitos.
5. Sem fechar essa janela, puxe a barra de notificações, abra a notificação do Shizuku, toque em **Inserir código de
   pareamento** e digite o código. O Shizuku avisa que o pareamento deu certo.
6. Volte ao Shizuku e toque em **Começar**. Em alguns segundos aparece **"Shizuku em execução"**.

O pareamento é só uma vez. Quando o celular reinicia, o Shizuku para: Wi-Fi ligado, Depuração sem fio ligada,
Shizuku > **Começar** de novo. Ele só precisa estar rodando quando você instala ou atualiza o YT Auto.

<br clear="right">

<img src="help/shizuku-on.pt-BR.jpg" alt="Shizuku em execução" width="300">

#### 3.4 Instale o YT Auto pelo Shizuku

<img src="help/king-ready.pt-BR.jpg" alt="KingInstaller com o APK do YT Auto selecionado e o método Shizuku ligado" width="300" align="right">

1. **Desinstale o YT Auto** (toque e segure o ícone > Informações do app > Desinstalar). Isso apaga o registro de
   instalador antigo. Você vai precisar entrar na conta e refazer as configurações.
2. Abra o KingInstaller e ligue o **Shizuku** em Método de instalação. O Shizuku pergunta se pode dar acesso ao
   KingInstaller: toque em **Permitir sempre**.
3. Toque em **Selecione o APK para instalar** e escolha o `.apk` do YT Auto.
4. Toque em **Instalar como king** e confirme a instalação.
5. Veja a linha vermelha no topo do KingInstaller: deve dizer **"Installed by: com.android.vending"**, e o
   "Requested by" não pode ser `com.android.shell`. No YT Auto, o
   aviso do passo 1 sumiu.

Se **Instalar como king** não fizer nada com o Shizuku ligado (nenhuma tela de instalação, o YT Auto não aparece ou a
linha não muda), esse método não funciona no seu celular (o autor do KingInstaller relata isso no Android 13 ou mais novo puro,
com o instalador de pacotes do Google, e na Samsung): vá para o passo 4.

<br clear="right">

### Passo 4. Se o Shizuku também não funcionar

Em alguns celulares, nenhum método do KingInstaller sem root grava o que o Android Auto confere. As opções:

- **Celular com root:** no KingInstaller, ligue **Root** e toque em Instalar como king. Em ROMs HyperOS e MIUI que não
  trazem o instalador de pacotes do Google, o módulo root [AA-Installer](https://github.com/Forsigh/AA-Installer)
  (Magisk, KernelSU ou APatch) adiciona esse instalador, e as instalações passam a ter o registro que o Android Auto
  confere. Com LSPosed, o menu do KingInstaller também indica o **XLauncher**, um módulo que libera todos os apps no
  Android Auto, seja qual for o instalador.
- **Sem root:** vá para o passo 5 (Fontes desconhecidas no Android Auto). É a opção que sobra sem root.

Não use `adb install -i com.android.vending` pelo computador: a Play Store aparece em "Installed by", mas o shell
(`com.android.shell`) aparece em "Requested by", e o Android Auto 14 ou mais novo recusa isso.

### Passo 5. Ative Fontes desconhecidas no Android Auto

Se nenhum método de instalação funcionar no seu celular (por exemplo no GrapheneOS), dá para mandar o Android Auto
aceitar apps que não vieram da Play Store:

<img src="help/aa-menu.pt-BR.jpg" alt="Configurações do Android Auto, menu com Configurações do desenvolvedor" width="300" align="right">

1. Abra as configurações do Android Auto no celular (Configurações > Dispositivos conectados > Android Auto, ou busque
   "Android Auto"; no GrapheneOS: Configurações > Apps > Android Auto).
2. Role até o fim e toque umas 10 vezes em **Versão**, até ele perguntar se quer permitir as configurações de
   desenvolvimento. Toque em **OK**.
3. Toque em **⋮** (canto superior direito) > **Configurações do desenvolvedor**.
4. Role para baixo e ligue **Fontes desconhecidas**. Só ligar o modo desenvolvedor não basta.
5. Reinicie o celular e conecte de novo ao carro.

<br clear="right">

<img src="help/aa-unknown.pt-BR.jpg" alt="Configurações do desenvolvedor do Android Auto com Fontes desconhecidas" width="300">

### Passo 6. Confira o inicializador no carro

1. Nas configurações do Android Auto no celular, abra **Personalizar inicializador** (em algumas versões,
   **Personalizar acesso rápido**). Role a lista inteira, inclusive **Apps ocultos**, e confira se o **YT Auto** está
   marcado.
2. No carro, abra o YT Auto pela **lista de apps** (o ícone de grade), não pelo card de mídia nem pelo botão de mídia.

## Outros problemas

**O celular diz "Os vídeos tocam só no carro".** É normal: o celular é o controle remoto. O vídeo toca na tela do
carro.

**"App não instalado" ou "o pacote entra em conflito com um pacote existente".** O YT Auto instalado foi assinado por
outra pessoa (outro build ou um fork). Desinstale e instale de novo.

**O YT Auto aparecia no carro e sumiu depois de uma atualização.** A atualização foi instalada fora do KingInstaller.
Reinstale pelo KingInstaller (passo 2 ou 3). Toda atualização tem que ir pelo mesmo caminho.

**A instrução de curva não aparece sobre o vídeo.** Precisa do acesso às notificações: nas configurações do app no
celular, ligue Navegação na tela e permita. O Google Maps só posta a notificação da curva quando a rota começa no
celular; uma rota iniciada na tela do carro não mostra curva (o Waze funciona dos dois jeitos).

**Não consigo entrar na conta pelo carro.** O login só funciona no celular (aviso no topo do app do celular); o carro
usa a mesma conta.

**Uma função do YouTube parou de funcionar.** O YT Auto usa o site mobile do YouTube, então uma mudança do lado do
YouTube pode quebrar algo. Atualize para a [versão mais recente](https://github.com/begati/yt-auto/releases/latest);
se continuar quebrado, abra uma issue.

## Ainda não resolveu? Abra uma issue

[Abra uma issue](https://github.com/begati/yt-auto/issues/new/choose) com:

- a versão do YT Auto, e a versão do Android Auto (configurações do Android Auto > Versão, um número como 15.6.x);
- o modelo do celular e a versão do Android;
- como você instalou o YT Auto, e quais passos acima você tentou, com o que cada um mostrou;
- a linha "Installed by" do KingInstaller, e se o aviso do passo 1 ainda aparece;
- prints do celular e uma foto da tela do carro.
