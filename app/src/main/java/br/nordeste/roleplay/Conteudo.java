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
                    "Loja e painel dentro do app",
                    "Agora você acessa a LOJA e o PAINEL direto pelas abas aqui embaixo, "
                            + "sem precisar abrir o navegador."
            },
            {
                    "Em testes",
                    "O servidor está em fase de testes. Achou algum bug? Avise a equipe "
                            + "para a gente corrigir rápido."
            },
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
