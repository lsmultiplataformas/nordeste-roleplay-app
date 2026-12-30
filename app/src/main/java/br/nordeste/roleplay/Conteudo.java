package br.nordeste.roleplay;

/**
 * Conteudo local da tela inicial (notícias e regras).
 * Para atualizar, edite os textos abaixo e compile uma nova versão do app.
 * Nenhuma chave ou segredo deve entrar neste arquivo (ou em qualquer outro do APK).
 */
public final class Conteudo {

    private Conteudo() {}

    /** Cada noticia: { titulo, texto }. A primeira aparece no topo. */
    public static final String[][] NOTICIAS = {
            {
                    "Bem-vindo ao Nordeste RolePlay!",
                    "Servidor RolePlay para Android e PC. Toque em JOGAR para entrar "
                            + "com o ReSA Multiplayer já no servidor certo."
            },
            {
                    "Nova aba SISTEMAS: tudo que o servidor tem!",
                    "A lista completa dos sistemas do jogo, do Discord e do "
                            + "app agora fica na aba SISTEMAS aqui embaixo — "
                            + "a mesma do canal 📋┇sistemas no Discord."
            },
            {
                    "Nova aba IMOVEIS: casas à venda!",
                    "Veja as casas por faixa (Popular, Média, Luxo e Mansão) na "
                            + "aba IMOVEIS — casa com 🤝 é venda de jogador via "
                            + "agência. Visita, compra e anunciar a sua casa são "
                            + "dentro do jogo, na imobiliária da praia de LS: "
                            + "/gps Imobiliaria."
            },
            {
                    "Nova aba ORGS: crie sua facção!",
                    "Veja governo e facções na aba ORGS. Para criar a sua, use "
                            + "/faccao criar no Discord oficial (aprovação da staff)."
            },
            {
                    "Ranking, missões e eventos no app!",
                    "Agora você acessa a LOJA direto pela aba aqui embaixo, "
                            + "sem precisar abrir o navegador."
            },
            {
                    "Em testes",
                    "O servidor está em fase de testes. Achou algum bug? Avise a equipe "
                            + "para a gente corrigir rápido."
            },
    };


    /** Aba SISTEMAS (v2.4.4): mesma lista completa do canal
     *  📋┇sistemas do Discord. Cada categoria: { titulo, itens }. */
    public static final String[][] SISTEMAS = {
            {"🌵 Começando no Nordeste", "🎮 Android e PC — entre pelo app (JOGAR abre o ReSA no servidor certo) ou pelo IP\n👤 Conta e login — personagem salvo: nível, dinheiro, casa, veículo e organização\n🎓 Tutorial guiado — primeiros passos p/ quem chegou agora (/tutorial)\n🗺️ GPS da cidade — serviços, empregos, concessionária, imobiliária e casas (/gps)\n🎒 Inventário — itens, armas e documentos do personagem, em janela clicável\n🪪 Documentos — RG, carteira, porte e CNH A/B/C/D\n🎙️ Voz no jogo — fale com quem está perto de você (SampVoice)\n🛡️ Anti-cheat — proteção ativa contra hack e abuso"},
            {"💼 Trabalho e economia", "🧑‍🏭 Empregos e profissões — trabalhe, suba de nível e ganhe seu dinheiro\n🏦 Banco e PIX — guarde, saque e transfira dinheiro do jogo\n🏢 Empresas — negócios pela cidade p/ comprar, vender e trabalhar\n🔧 Mecânica e oficina — conserto e serviços p/ seu veículo\n⛽ Postos e radares — abasteça e respeite o limite nas ruas\n🛒 Mercado e lotérica — compras do dia a dia e sorte no jogo\n🏛️ Prefeitura e cartório — serviços oficiais da cidade (DETRAN e cartório)"},
            {"🏴 Organizações, lei e crime", "🏛️ 26 governamentais — PM, Civil, Federal, BOPE, CHOQUE, Exército, TV Nordeste e mais\n🏴 Facções dos players — crie a sua pelo Discord — aprovação humana da staff\n🎯 Especialidade única — armas, drogas, desmanche, assalto, contrabando e mais: só uma org por especialidade\n🏠 Base e perímetro — pickup da org, muros, cercas e portão só p/ quem tem a tag\n🚗 Garagem da org — veículos da organização spawnam na garagem\n🔐 Cofre da facção — guarde armas e dinheiro da org na base\n⚔️ Gangzones e guerras — dispute território com outras organizações\n🏭 Fábricas — produção de armas, munição, bombas e lockpick\n🌿 Produção de drogas — plantio e produção p/ o tráfico das facções\n👨‍👩‍👧 Famílias e grafites — grupos e marcações pela cidade"},
            {"🏠 Casas e veículos", "🏡 Casas próprias — compre, more e nasça na sua casa; 1 casa por jogador\n🏠 Imobiliária Nordeste — catálogo por faixa na praia de LS: visite (GPS + 5 min) e compre à vista\n🤝 Venda pela agência — anuncie sua casa p/ outro jogador — comissão de 5% só quando vender\n🚗 Concessionária Nordeste Motors — prédio de 2 andares na pista de skate, vendedor no balcão (F)\n🎨 Cor e preview — veja o carro girando e escolha a cor antes de comprar\n💳 Financiamento — entrada de 30%, saldo em 10 parcelas no payday\n🅿️ Garagem — seu veículo guardado e retirado quando quiser\n🔁 Venda entre jogadores — venda seu veículo p/ outro player pelo sistema"},
            {"🎉 Eventos e progressão", "⏰ Eventos de hora em hora — Corrida, Esconde-Esconde, Bate-Bate e Mata-Mata em rotação\n🏆 Ranking — top jogadores por nível, dinheiro e coins (sem admin na lista)\n⭐ VIP, Sócio e Patrocinador — benefícios no jogo, entrega automática após o pagamento\n🪙 Coins — moeda premium p/ veículos e itens especiais\n🎁 Caixinha de presente — recompensas surpresa dentro do jogo\n📅 Missões diárias — acompanhe as missões do dia no app"},
            {"💬 Discord e app conectados", "🔗 Vínculo jogo ↔ Discord — /vincular aqui + /discord CODIGO no jogo: cargo da org e VIP automáticos\n📱 Vínculo do app — código no app + /app CODIGO no jogo\n💎 Loja VIP no Discord — compre VIP/coins por Pix e receba no jogo\n🚗 Concessionária no Discord — escolha categoria, veículo e cor; carro cai na sua garagem\n🏠 Imobiliária no Discord e no app — casas à venda atualizadas do catálogo do jogo\n💰 Saldo e perfil — /saldo e /perfil: dinheiro, banco, coins, VIP, org e veículo iguais ao jogo\n📝 Formulários — whitelist, recrutamento, facção e liderança gov — aprovação humana\n🎫 Tickets de suporte — denúncia, bug, dúvida, VIP e mover base, em canal privado\n🐞 Relato de bugs — /bugs no jogo, /bug aqui e aba BUGS no app — mesma fila\n🎵 Música — sala temporária numerada: cria, toca e apaga quando você sai\n📡 Status e eventos ao vivo — servidor online, quem joga, guerras e eventos anunciados aqui\n📱 App Nordeste — jogar, loja, ranking, orgs, imóveis, eventos, bugs e sistemas"},
    };

    /** Regras principais exibidas na tela inicial, uma por linha. */
    public static final String[] REGRAS = {
            "Respeite todos os jogadores e a equipe.",
            "Proibido usar hack, mod menu ou qualquer vantagem indevida.",
            "Não faça RDM/VDM: não mate nem atropele sem motivo de RP.",
            "Não faça metagaming: use só o que seu personagem sabe no jogo.",
            "Não divulgue outros servidores dentro do jogo.",
            "Siga as ordens da equipe em atendimentos e denúncias.",
    };
}
