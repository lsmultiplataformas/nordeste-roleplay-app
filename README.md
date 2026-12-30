# Nordeste RolePlay — App Android v2.4.4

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
- **SISTEMAS** (v2.4.4) — lista completa de tudo que o servidor tem
  (jogo, organizações, casas, veículos, eventos, Discord e app),
  mesma do canal 📋┇sistemas do Discord; atalho na tela inicial.
- **IMOVEIS** (v2.4.3) — vitrine das casas à venda por faixa
  (Popular/Média/Luxo/Mansão, com filtro), lendo o campo `imoveis`/`casas`
  de `/api/app` e, se vier vazio/ausente, `/api/imoveis` (campos com nomes
  alternativos: preco/valor, bairro/zona, id/id_item, interior, posicao).
  Visita e compra são dentro do jogo, na imobiliária da praia de LS
  (`/gps Imobiliaria`); o app não vende casa. Casa de jogador anunciada
  pela agência (`agencia:true` do backend) leva o selo **🤝 Venda de
  jogador via agência** no card, e a aba explica como anunciar a
  própria casa (atendente na praia de LS, F, comissão de 5% na venda);
  campo ausente = casa do servidor (parsing antigo intacto). Barra com 9 abas contando o
  PAINEL secreto (8 visíveis para o player), nomes numa linha só.
- **ORGS** (v2.3.1) — organizações governamentais e facções dos players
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
   - Push: gera o artefato `NordesteRolePlay-APK` com `NordesteRolePlay-2.4.3.apk`.
   - **Run workflow** (manual): além do artefato, publica a Release `v2.4.4`
     com o APK para baixar direto no celular.

Local (se um dia tiver PC): JDK 17 + Gradle 8.7 + Android SDK 34,
`gradle assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`.

Desenvolvido por LeoSena.
