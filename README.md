# Nordeste RolePlay — App Android v2.0.0

App oficial do servidor Nordeste RolePlay (179.198.105.167:7714), escuro/verde,
com três abas embaixo:

- **INÍCIO** — status do servidor (consulta
  `https://nordeste-roleplay.vercel.app/api/status`; se a API não responder,
  mostra o IP e o botão JOGAR continua funcionando), notícias e regras
  (conteúdo local editável em
  `app/src/main/java/br/nordeste/roleplay/Conteudo.java`), botão **JOGAR**
  (deep link oficial do ReSA Multiplayer `resa-mp.com/join?host=...&port=...`),
  copiar IP e instalar o ReSA. Sem o ReSA instalado, orienta a instalação e
  copia o IP.
- **LOJA** — WebView para `https://nordeste-roleplay.vercel.app/loja`.
- **PAINEL** — WebView para `https://nordeste-roleplay.vercel.app/admin`.

Nenhuma chave/segredo no APK: só endereços públicos. Login/senha do painel e
da loja ficam no site (WebView com cookies), nunca no código do app.

## Como compilar (grátis, sem computador)

1. Suba esta pasta para o repositório `lsmultiplataformas/nordeste-roleplay-app`
   (push na branch principal já dispara o build).
2. GitHub → aba **Actions** → **Build APK Nordeste RolePlay**.
   - Push: gera o artefato `NordesteRolePlay-APK` com `NordesteRolePlay-2.0.0.apk`.
   - **Run workflow** (manual): além do artefato, publica a Release `v2.0.0`
     com o APK para baixar direto no celular.

Local (se um dia tiver PC): JDK 17 + Gradle 8.7 + Android SDK 34,
`gradle assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`.

Desenvolvido por LeoSena.
