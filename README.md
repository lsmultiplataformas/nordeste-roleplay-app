# Nordeste RolePlay — App Android v2.3.0

App oficial do servidor Nordeste RolePlay (179.198.105.167:7714), logo oficial
laranja/amarelo sobre preto, botoes em grade personalizada na tela inicial,
com duas abas embaixo:

- **INÍCIO** — status do servidor (consulta
  `https://nordeste-roleplay.vercel.app/api/status`; se a API não responder,
  mostra o IP e o botão JOGAR continua funcionando), notícias e regras
  (conteúdo local editável em
  `app/src/main/java/br/nordeste/roleplay/Conteudo.java`), botão **JOGAR**
  (deep link oficial do ReSA Multiplayer `resa-mp.com/join?host=...&port=...`),
  copiar IP e instalar o ReSA. Sem o ReSA instalado, orienta a instalação e
  copia o IP.
- **LOJA** — WebView para `https://nordeste-roleplay.vercel.app/loja`.
- **RANK / EVENTOS** — ranking, missões diárias e eventos via `/api/app`.
- **ORGS** (v2.3.0) — organizações governamentais e facções dos players
  (cor/TAG/líder/membros/base + **especialidade única, risco e atividade**
  quando a API trouxer, incluindo org manual criada no painel e org do
  jogo) via `/api/app` campo `orgs`; explica como criar facção
  (`/faccao criar`, especialidade obrigatória e única + mín. 3 membros,
  bot avisa/bloqueia se ocupada) e liderar gov (`/gov lider|sublider`) no
  Discord oficial. Sem segredo no APK.

Nenhuma chave/segredo no APK: só endereços públicos. Login/senha da loja ficam no site (WebView com cookies), nunca no código do app.

## Como compilar (grátis, sem computador)

1. Suba esta pasta para o repositório `lsmultiplataformas/nordeste-roleplay-app`
   (push na branch principal já dispara o build).
2. GitHub → aba **Actions** → **Build APK Nordeste RolePlay**.
   - Push: gera o artefato `NordesteRolePlay-APK` com `NordesteRolePlay-2.3.0.apk`.
   - **Run workflow** (manual): além do artefato, publica a Release `v2.3.0`
     com o APK para baixar direto no celular.

Local (se um dia tiver PC): JDK 17 + Gradle 8.7 + Android SDK 34,
`gradle assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`.

Desenvolvido por LeoSena.
