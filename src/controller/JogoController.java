package controller;

import model.*;
import persistence.ArquivoParser;
import persistence.SaveManager;
import view.ConsoleView;

import java.util.*;

public class JogoController {
    private ConsoleView view;
    private ArquivoParser parser;
    private SaveManager saveManager;
    private BatalhaController batalhaController;

    private Map<String, String[]> classesMap;
    private List<Item> catalogoItens;
    private List<Monstro> catalogoMonstros;
    private Map<String, String> textos;
    private List<Cenario> todosCenarios;
    private Map<String, Cenario> mapaCenarios;

    private Grupo grupo;
    private Cenario cenarioAtual;
    private boolean sairDoJogo;

    public JogoController() {
        this.view = new ConsoleView();
        this.parser = new ArquivoParser();
        this.saveManager = new SaveManager();
        this.batalhaController = new BatalhaController(view);
    }

    public void iniciar() {
        carregarDadosExternos();
        construirMundo();

        view.exibirTexto(textos.getOrDefault("INTRO", "Bem-vindo ao RPG!"));

        while (true) {
            this.sairDoJogo = false;
            view.exibirTitulo("MENU PRINCIPAL");
            view.exibirTexto("1 - Novo Jogo");
            view.exibirTexto("2 - Carregar Jogo Salvo (save.txt)");
            view.exibirTexto("3 - Sair");

            int op = view.lerInteiro("Escolha: ", 1, 3);
            if (op == 1) {
                criarNovoJogo();
                loopPrincipal();
            } else if (op == 2) {
                if (!saveManager.existeSave()) {
                    view.exibirTexto("Nenhum arquivo save.txt encontrado.");
                } else {
                    this.grupo = new Grupo(0);
                    List<Quest> quests = criarQuests();
                    String idCen = saveManager.carregar(grupo, parser, classesMap, catalogoItens, quests, todosCenarios);
                    if (idCen != null && mapaCenarios.containsKey(idCen)) {
                        this.cenarioAtual = mapaCenarios.get(idCen);
                        view.exibirTexto("Save carregado com sucesso!");
                        loopPrincipal();
                    } else {
                        view.exibirTexto("Nao foi possivel carregar o save.");
                    }
                }
            } else {
                view.exibirTexto("Encerrando o jogo...");
                break;
            }

            if (sairDoJogo) {
                view.exibirTexto("Encerrando o jogo...");
                break;
            }
        }
    }

    private void carregarDadosExternos() {
        this.classesMap = parser.carregarClasses();
        this.catalogoItens = parser.carregarItems();
        this.catalogoMonstros = parser.carregarMonstros();
        this.textos = parser.carregarTextos();
    }

    private List<Quest> criarQuests() {
        List<Quest> lista = new ArrayList<>();
        lista.add(new Quest("Q1", textos.get("QUEST_1_TITULO"), textos.get("QUEST_1_DESC"), "BATALHA_CAMPO", "QUALQUER", 2, 90, 60));
        lista.add(new Quest("Q2", textos.get("QUEST_2_TITULO"), textos.get("QUEST_2_DESC"), "TESOURO_CAVERNA", "K1", 1, 150, 100));
        lista.add(new Quest("Q3", textos.get("QUEST_3_TITULO"), textos.get("QUEST_3_DESC"), "VISITAR_CIDADE", "C3", 1, 130, 90));
        lista.add(new Quest("Q4", textos.get("QUEST_4_TITULO"), textos.get("QUEST_4_DESC"), "BATALHA_CAMPO", "QUALQUER", 4, 200, 140));
        lista.add(new Quest("Q5", textos.get("QUEST_5_TITULO"), textos.get("QUEST_5_DESC"), "TESOURO_CAVERNA", "K2", 1, 320, 220));
        return lista;
    }

    private void construirMundo() {
        this.todosCenarios = new ArrayList<>();
        this.mapaCenarios = new HashMap<>();

        List<Quest> quests = criarQuests();

        Cidade c1 = new Cidade("C1", "Vila de Oakhaven", textos.get("CIDADE_1_DESC"),
                new Inn("Estalagem do Carvalho", 20),
                new Loja("Ferreiro & Alquimista de Oakhaven", catalogoItens),
                new Taverna("Taverna Javali Dourado", Arrays.asList(quests.get(0), quests.get(1))));

        Cidade c2 = new Cidade("C2", "Forte Pedra Cinza", textos.get("CIDADE_2_DESC"),
                new Inn("Quartel de Descanso", 35),
                new Loja("Arsenal da Fortaleza", catalogoItens),
                new Taverna("Taverna Escudo Quebrado", Arrays.asList(quests.get(2), quests.get(3))));

        Cidade c3 = new Cidade("C3", "Cidadela de Valen", textos.get("CIDADE_3_DESC"),
                new Inn("Estalagem Real", 50),
                new Loja("Emporio da Capital", catalogoItens),
                new Taverna("Taverna Coroa de Prata", Collections.singletonList(quests.get(4))));

        CampoAberto f1 = new CampoAberto("F1", "Planicie dos Ventos", textos.get("CAMPO_1_DESC"), 1, catalogoMonstros);
        CampoAberto f2 = new CampoAberto("F2", "Bosque Sombrio", textos.get("CAMPO_2_DESC"), 1, catalogoMonstros);
        CampoAberto f3 = new CampoAberto("F3", "Estrada da Serra", textos.get("CAMPO_3_DESC"), 2, catalogoMonstros);
        CampoAberto f4 = new CampoAberto("F4", "Pantano Nebuloso", textos.get("CAMPO_4_DESC"), 2, catalogoMonstros);
        CampoAberto f5 = new CampoAberto("F5", "Vale das Cinzas", textos.get("CAMPO_5_DESC"), 3, catalogoMonstros);

        Item tesouroK1 = catalogoItens.stream().filter(i -> i.getId().equals("W10")).findFirst().orElse(catalogoItens.get(0));
        Item tesouroK2 = catalogoItens.stream().filter(i -> i.getId().equals("W20")).findFirst().orElse(catalogoItens.get(0));

        Caverna k1 = new Caverna("K1", "Caverna dos Ecos", textos.get("CAVERNA_1_DESC"), 2, catalogoMonstros, tesouroK1, 120);
        Caverna k2 = new Caverna("K2", "Abismo de Obsidiana", textos.get("CAVERNA_2_DESC"), 3, catalogoMonstros, tesouroK2, 300);

        conectarBidirecional(c1, f1);
        conectarBidirecional(f1, k1);
        conectarBidirecional(f1, f2);
        conectarBidirecional(f2, c2);
        conectarBidirecional(c2, f3);
        conectarBidirecional(f3, f4);
        conectarBidirecional(f4, c3);
        conectarBidirecional(c3, f5);
        conectarBidirecional(f5, k2);

        Collections.addAll(todosCenarios, c1, c2, c3, f1, f2, f3, f4, f5, k1, k2);
        for (Cenario c : todosCenarios) {
            mapaCenarios.put(c.getId(), c);
        }
    }

    private void conectarBidirecional(Cenario a, Cenario b) {
        a.adicionarConexao(b);
        b.adicionarConexao(a);
    }

    private void criarNovoJogo() {
        construirMundo();
        this.grupo = new Grupo(150);

        List<Quest> todasQuests = new ArrayList<>();
        for (Cenario c : todosCenarios) {
            if (c instanceof Cidade) {
                todasQuests.addAll(((Cidade) c).getTaverna().getQuestsLocais());
            }
        }
        grupo.setQuests(todasQuests);

        for (Item it : catalogoItens) {
            if (it.getId().equals("P01") || it.getId().equals("P03")) {
                grupo.getInventario().adicionar(it);
            }
        }

        List<String> nomesClasses = new ArrayList<>(classesMap.keySet());
        view.exibirTitulo("CRIACAO DO GRUPO");
        int qtdMembros = view.lerInteiro("Quantos personagens terao no grupo (1 a 4)? ", 1, 4);

        for (int i = 1; i <= qtdMembros; i++) {
            view.exibirTexto("\nPersonagem " + i + " de " + qtdMembros + ":");
            String nome = view.lerTexto("Nome do personagem: ");
            for (int c = 0; c < nomesClasses.size(); c++) {
                String cl = nomesClasses.get(c);
                String[] d = classesMap.get(cl);
                view.exibirTexto("  " + (c + 1) + " - " + cl + " (HP:" + d[1] + " MP:" + d[2] + " ATQ:" + d[3] + " DEF:" + d[4] + " VEL:" + d[5] + ")");
            }
            int escolha = view.lerInteiro("Escolha a classe: ", 1, nomesClasses.size());
            Personagem p = parser.criarPersonagemPorClasse(nome, nomesClasses.get(escolha - 1), classesMap);
            grupo.adicionarMembro(p);
        }

        this.cenarioAtual = mapaCenarios.get("C1");
        grupo.registrarCidadeVisitada("C1");
    }

    private void loopPrincipal() {
        while (grupo.estaVivo() && !sairDoJogo) {
            if (cenarioAtual instanceof Cidade) {
                executarCidade((Cidade) cenarioAtual);
            } else if (cenarioAtual instanceof CampoAberto) {
                executarCampo((CampoAberto) cenarioAtual);
            } else if (cenarioAtual instanceof Caverna) {
                executarCaverna((Caverna) cenarioAtual);
            }
        }
        if (!sairDoJogo) {
            view.exibirTexto("Retornando ao menu principal...");
        }
    }

    private void executarCidade(Cidade cidade) {
        grupo.registrarCidadeVisitada(cidade.getId());
        registrarProgressoQuests("VISITAR_CIDADE", cidade.getId());

        view.exibirTitulo("CIDADE: " + cidade.getNome());
        view.exibirTexto(cidade.getDescricao());
        view.exibirTexto("\nO que deseja fazer?");
        view.exibirTexto("1 - Visitar a Taverna (Quests)");
        view.exibirTexto("2 - Descansar / Salvar no INN (" + cidade.getInn().getCustoDescanso() + " ouro)");
        view.exibirTexto("3 - Ir para a Loja");
        view.exibirTexto("4 - Ver Grupo e Inventario / Equipar Itens");
        view.exibirTexto("5 - Ver Quests Aceitas (Diario)");
        view.exibirTexto("6 - Viajar para local conectado");
        view.exibirTexto("7 - Viagem Rapida (Cidades Visitadas)");

        int op = view.lerInteiro("Opcao: ", 1, 7);
        switch (op) {
            case 1:
                menuTaverna(cidade.getTaverna());
                break;
            case 2:
                menuInn(cidade.getInn());
                break;
            case 3:
                menuLoja(cidade.getLoja());
                break;
            case 4:
                menuInventario();
                break;
            case 5:
                exibirQuestsGrupo();
                break;
            case 6:
                viajar();
                break;
            case 7:
                viagemRapida();
                break;
        }
    }

    private void menuTaverna(Taverna taverna) {
        view.exibirTitulo("TAVERNA: " + taverna.getNome());
        List<Quest> locais = taverna.getQuestsLocais();
        for (int i = 0; i < locais.size(); i++) {
            Quest q = locais.get(i);
            view.exibirTexto((i + 1) + " - " + q.getTitulo() + " " + q.getStatusTexto());
            view.exibirTexto("    " + q.getDescricao() + " (Recompensa: " + q.getRecompensaOuro() + " ouro, " + q.getRecompensaXp() + " XP)");
        }
        view.exibirTexto((locais.size() + 1) + " - Ver todas as quests do grupo");
        view.exibirTexto((locais.size() + 2) + " - Salvar e Sair do Jogo");
        view.exibirTexto((locais.size() + 3) + " - Voltar");

        int esc = view.lerInteiro("Escolha: ", 1, locais.size() + 3);
        if (esc <= locais.size()) {
            Quest q = locais.get(esc - 1);
            if (!q.isAceita()) {
                q.setAceita(true);
                view.exibirTexto("Quest aceita: " + q.getTitulo() + "!");
            } else if (q.isConcluida() && !q.isEntregue()) {
                q.setEntregue(true);
                grupo.receberDinheiro(q.getRecompensaOuro());
                for (Personagem p : grupo.getMembros()) {
                    p.ganharXp(q.getRecompensaXp());
                }
                view.exibirTexto("Quest concluida! Voce recebeu " + q.getRecompensaOuro() + " ouro e " + q.getRecompensaXp() + " XP!");
            } else {
                view.exibirTexto("Status atual: " + q.getStatusTexto());
            }
        } else if (esc == locais.size() + 1) {
            for (Quest q : grupo.getQuests()) {
                view.exibirTexto("- " + q.getTitulo() + " " + q.getStatusTexto());
            }
            view.pausar();
        } else if (esc == locais.size() + 2) {
            if (saveManager.salvar(grupo, cenarioAtual.getId(), todosCenarios)) {
                view.exibirTexto("Progresso salvo em save.txt!");
                this.sairDoJogo = true;
            }
        }
    }

    private void menuInn(Inn inn) {
        view.exibirTitulo("INN: " + inn.getNome());
        view.exibirTexto("1 - Descansar e recuperar HP/MP (" + inn.getCustoDescanso() + " ouro)");
        view.exibirTexto("2 - Salvar jogo (criptografado em save.txt)");
        view.exibirTexto("3 - Voltar");

        int op = view.lerInteiro("Escolha: ", 1, 3);
        if (op == 1) {
            if (inn.descansar(grupo)) {
                view.exibirTexto("O grupo descansou e recuperou toda a vida e mana!");
            } else {
                view.exibirTexto("Ouro insuficiente para descansar.");
            }
        } else if (op == 2) {
            if (saveManager.salvar(grupo, cenarioAtual.getId(), todosCenarios)) {
                view.exibirTexto("Progresso salvo e criptografado com sucesso em save.txt!");
            }
        }
    }

    private void menuLoja(Loja loja) {
        while (true) {
            view.exibirTitulo("LOJA: " + loja.getNome() + " | Ouro: " + grupo.getDinheiro());
            view.exibirTexto("1 - Comprar Pocoes");
            view.exibirTexto("2 - Comprar Armas");
            view.exibirTexto("3 - Comprar Armaduras");
            view.exibirTexto("4 - Sair da Loja");

            int cat = view.lerInteiro("Categoria: ", 1, 4);
            if (cat == 4) break;

            String filtro = (cat == 1) ? "POCAO" : (cat == 2) ? "ARMA" : "ARMADURA";
            List<Integer> indicesReais = new ArrayList<>();
            List<Item> catItens = loja.getCatalogo();

            for (int i = 0; i < catItens.size(); i++) {
                if (catItens.get(i).getCategoria().equals(filtro)) {
                    indicesReais.add(i);
                    view.exibirTexto(indicesReais.size() + " - " + catItens.get(i));
                }
            }
            view.exibirTexto((indicesReais.size() + 1) + " - Voltar");

            int esc = view.lerInteiro("Item para comprar: ", 1, indicesReais.size() + 1);
            if (esc <= indicesReais.size()) {
                int idxReal = indicesReais.get(esc - 1);
                if (loja.comprar(grupo, idxReal)) {
                    view.exibirTexto("Item comprado e guardado no inventario!");
                } else {
                    view.exibirTexto("Ouro insuficiente!");
                }
            }
        }
    }

    private void menuInventario() {
        view.exibirStatusGrupo(grupo);
        List<Item> itens = grupo.getInventario().getItens();
        view.exibirTexto("\n--- INVENTARIO ---");
        if (itens.isEmpty()) {
            view.exibirTexto("Inventario vazio.");
            view.pausar();
            return;
        }
        for (int i = 0; i < itens.size(); i++) {
            view.exibirTexto((i + 1) + " - " + itens.get(i));
        }
        view.exibirTexto((itens.size() + 1) + " - Voltar");

        int esc = view.lerInteiro("Escolha um item para usar/equipar: ", 1, itens.size() + 1);
        if (esc <= itens.size()) {
            Item item = itens.get(esc - 1);
            List<Personagem> membros = grupo.getMembros();
            for (int i = 0; i < membros.size(); i++) {
                view.exibirTexto((i + 1) + " - " + membros.get(i).getNome());
            }
            int pIdx = view.lerInteiro("Aplicar em qual personagem: ", 1, membros.size());
            String resultado = item.usar(membros.get(pIdx - 1));
            if (item instanceof Pocao) {
                grupo.getInventario().remover(item);
            }
            view.exibirTexto(resultado);
        }
    }

    private void executarCampo(CampoAberto campo) {
        view.exibirTitulo("CAMPO ABERTO: " + campo.getNome());
        view.exibirTexto(campo.getDescricao());
        view.exibirTexto("\n1 - Explorar e enfrentar monstros");
        view.exibirTexto("2 - Ver Grupo e Inventario");
        view.exibirTexto("3 - Ver Quests Aceitas (Diario)");
        view.exibirTexto("4 - Viajar para local conectado");
        view.exibirTexto("5 - Viagem Rapida (Cidades Visitadas)");

        int op = view.lerInteiro("Opcao: ", 1, 5);
        if (op == 1) {
            List<Monstro> inimigos = campo.gerarEncontro();
            boolean venceu = batalhaController.iniciarBatalha(grupo, inimigos);
            if (venceu) {
                registrarProgressoQuests("BATALHA_CAMPO", campo.getId());
            }
        } else if (op == 2) {
            menuInventario();
        } else if (op == 3) {
            exibirQuestsGrupo();
        } else if (op == 4) {
            viajar();
        } else {
            viagemRapida();
        }
    }

    private void executarCaverna(Caverna caverna) {
        view.exibirTitulo("CAVERNA: " + caverna.getNome());
        view.exibirTexto(caverna.getDescricao());
        view.exibirTexto("\n1 - Enfrentar monstros da caverna");
        view.exibirTexto("2 - Procurar tesouro nas profundezas");
        view.exibirTexto("3 - Ver Grupo e Inventario");
        view.exibirTexto("4 - Ver Quests Aceitas (Diario)");
        view.exibirTexto("5 - Sair da caverna");
        view.exibirTexto("6 - Viagem Rapida (Cidades Visitadas)");

        int op = view.lerInteiro("Opcao: ", 1, 6);
        if (op == 1) {
            List<Monstro> inimigos = caverna.gerarEncontroCaverna();
            batalhaController.iniciarBatalha(grupo, inimigos);
        } else if (op == 2) {
            if (caverna.isTesouroColetado()) {
                view.exibirTexto("O bau desta caverna ja foi aberto.");
            } else {
                view.exibirTexto("Guardioes surgiram diante do bau do tesouro!");
                boolean venceu = batalhaController.iniciarBatalha(grupo, caverna.gerarEncontroCaverna());
                if (venceu) {
                    caverna.setTesouroColetado(true);
                    grupo.receberDinheiro(caverna.getOuroTesouro());
                    grupo.getInventario().adicionar(caverna.getTesouro());
                    view.exibirTexto("Voce abriu o bau e encontrou: " + caverna.getTesouro().getNome() + " e " + caverna.getOuroTesouro() + " de ouro!");
                    registrarProgressoQuests("TESOURO_CAVERNA", caverna.getId());
                }
            }
        } else if (op == 3) {
            menuInventario();
        } else if (op == 4) {
            exibirQuestsGrupo();
        } else if (op == 5) {
            viajar();
        } else {
            viagemRapida();
        }
    }

    private String obterCidadeDaQuest(Quest quest) {
        for (Cenario c : todosCenarios) {
            if (c instanceof Cidade) {
                Cidade cidade = (Cidade) c;
                for (Quest qLocal : cidade.getTaverna().getQuestsLocais()) {
                    if (qLocal.getId().equals(quest.getId())) {
                        return cidade.getNome();
                    }
                }
            }
        }
        return "Desconhecida";
    }

    private void exibirQuestsGrupo() {
        view.exibirTitulo("DIARIO DE QUESTS DO GRUPO");
        boolean temAlguma = false;

        for (Quest q : grupo.getQuests()) {
            if (q.isAceita()) {
                temAlguma = true;
                String cidadeOrigem = obterCidadeDaQuest(q);
                String situacao;
                if (q.isEntregue()) {
                    situacao = "CONCLUIDA E ENTREGUE";
                } else if (q.isConcluida()) {
                    situacao = "CONCLUIDA! (Volte a taverna de " + cidadeOrigem + " para receber a recompensa)";
                } else {
                    situacao = "EM ANDAMENTO (" + q.getProgressoAtual() + "/" + q.getMetaQuantidade() + ")";
                }

                view.exibirTexto("* " + q.getTitulo() + " -> [" + situacao + "]");
                view.exibirTexto("  Cidade de origem: " + cidadeOrigem);
                view.exibirTexto("  O que fazer: " + q.getDescricao());
                view.exibirTexto("  Recompensa: " + q.getRecompensaOuro() + " ouro | " + q.getRecompensaXp() + " XP\n");
            }
        }

        if (!temAlguma) {
            view.exibirTexto("Nenhuma quest foi aceita ainda. Visite a Taverna de uma cidade para aceitar missoes!");
        }
        view.pausar();
    }

    private void viajar() {
        List<Cenario> destinos = cenarioAtual.getConexoes();
        view.exibirTitulo("DESTINOS DISPONIVEIS");
        for (int i = 0; i < destinos.size(); i++) {
            Cenario d = destinos.get(i);
            view.exibirTexto((i + 1) + " - " + d.getNome() + " [" + d.getTipoCenario() + "]");
        }
        view.exibirTexto((destinos.size() + 1) + " - Cancelar");

        int esc = view.lerInteiro("Para onde ir: ", 1, destinos.size() + 1);
        if (esc <= destinos.size()) {
            this.cenarioAtual = destinos.get(esc - 1);
        }
    }

    private void viagemRapida() {
        List<Cidade> disponiveis = new ArrayList<>();
        for (Cenario c : todosCenarios) {
            if (c instanceof Cidade && grupo.getCidadesVisitadas().contains(c.getId())) {
                disponiveis.add((Cidade) c);
            }
        }

        view.exibirTitulo("VIAGEM RAPIDA (CIDADES VISITADAS)");
        view.exibirTexto("0 - Cancelar");
        for (int i = 0; i < disponiveis.size(); i++) {
            Cidade cid = disponiveis.get(i);
            String atual = cid.getId().equals(cenarioAtual.getId()) ? " [Voce esta aqui]" : "";
            view.exibirTexto((i + 1) + " - " + cid.getNome() + atual);
        }

        int esc = view.lerInteiro("Para qual cidade viajar (0 para cancelar): ", 0, disponiveis.size());
        if (esc == 0) {
            return;
        }

        Cidade destino = disponiveis.get(esc - 1);
        if (destino.getId().equals(cenarioAtual.getId())) {
            view.exibirTexto("Voce ja esta em " + destino.getNome() + ".");
            return;
        }

        this.cenarioAtual = destino;
        view.exibirTexto("Viagem rapida realizada para " + destino.getNome() + "!");
    }

    private void registrarProgressoQuests(String tipo, String localId) {
        for (Quest q : grupo.getQuests()) {
            boolean estavaConcluida = q.isConcluida();
            q.registrarEvento(tipo, localId);
            if (!estavaConcluida && q.isConcluida()) {
                view.exibirTexto("\n[QUEST ATUALIZADA] '" + q.getTitulo() + "' esta pronta para ser entregue na taverna de " + obterCidadeDaQuest(q) + "!");
            }
        }
    }
}