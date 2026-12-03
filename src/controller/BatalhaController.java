package controller;

import model.*;
import view.ConsoleView;

import java.util.*;

public class BatalhaController {
    private ConsoleView view;
    private Random random;

    public BatalhaController(ConsoleView view) {
        this.view = view;
        this.random = new Random();
    }

    public boolean iniciarBatalha(Grupo grupo, List<Monstro> inimigos) {
        view.exibirTitulo("COMBATE INICIADO!");
        int turno = 1;

        while (grupo.estaVivo() && existemInimigosVivos(inimigos)) {
            view.exibirTexto("\n>>> TURNO " + turno + " <<<");
            exibirEstadoCombate(grupo, inimigos);

            List<Entidade> ordem = new ArrayList<>();
            ordem.addAll(grupo.getMembros());
            ordem.addAll(inimigos);
            ordem.sort((a, b) -> Integer.compare(b.getVelocidade(), a.getVelocidade()));

            for (Entidade ator : ordem) {
                if (!ator.estaVivo()) continue;
                if (!grupo.estaVivo() || !existemInimigosVivos(inimigos)) break;

                if (ator instanceof Personagem) {
                    boolean fugiu = turnoJogador(grupo, (Personagem) ator, inimigos);
                    if (fugiu) {
                        view.exibirTexto("O grupo recuou da batalha!");
                        return false;
                    }
                } else if (ator instanceof Monstro) {
                    turnoMonstro(grupo, (Monstro) ator);
                }
            }
            turno++;
        }

        if (grupo.estaVivo()) {
            int totalXp = 0;
            int totalOuro = 0;
            for (Monstro m : inimigos) {
                totalXp += m.getXpRecompensa();
                totalOuro += m.getOuroRecompensa();
            }
            grupo.receberDinheiro(totalOuro);
            view.exibirTitulo("VITORIA!");
            view.exibirTexto("Recompensas: +" + totalOuro + " de ouro e +" + totalXp + " XP para cada sobrevivente.");
            for (Personagem p : grupo.getMembros()) {
                if (p.estaVivo()) {
                    boolean subiu = p.ganharXp(totalXp);
                    if (subiu) {
                        view.exibirTexto("* " + p.getNome() + " subiu para o nivel " + p.getNivel() + "!");
                    }
                }
            }
            view.pausar();
            return true;
        } else {
            view.exibirTitulo("DERROTA! Todos os herois cairam...");
            view.pausar();
            return false;
        }
    }

    private boolean turnoJogador(Grupo grupo, Personagem heroi, List<Monstro> inimigos) {
        view.exibirTexto("\nVez de " + heroi.getNome() + " (" + heroi.getClasseNome() + " | HP: " + heroi.getVida() + "/" + heroi.getVidaMax() + " | MP: " + heroi.getMana() + "/" + heroi.getManaMax() + ")");
        view.exibirTexto("1 - Atacar");
        view.exibirTexto("2 - Defender");
        view.exibirTexto("3 - Habilidade Especial");
        view.exibirTexto("4 - Usar Pocao");
        view.exibirTexto("5 - Fugir");

        int acao = view.lerInteiro("Escolha a acao: ", 1, 5);

        switch (acao) {
            case 1: {
                Monstro alvo = escolherInimigo(inimigos);
                if (alvo == null) {
                    return turnoJogador(grupo, heroi, inimigos);
                }
                int dano = heroi.atacar(alvo);
                view.exibirTexto(heroi.getNome() + " atacou " + alvo.getNome() + " e causou " + dano + " de dano!");
                if (!alvo.estaVivo()) view.exibirTexto(alvo.getNome() + " foi derrotado!");
                return false;
            }
            case 2: {
                heroi.defender();
                view.exibirTexto(heroi.getNome() + " assumiu postura defensiva neste turno.");
                return false;
            }
            case 3: {
                List<Habilidade> habs = heroi.getEspeciais();
                view.exibirTexto("0 - Cancelar");
                for (int i = 0; i < habs.size(); i++) {
                    view.exibirTexto((i + 1) + " - " + habs.get(i));
                }
                int escolha = view.lerInteiro("Escolha o especial (0 para cancelar): ", 0, habs.size());
                if (escolha == 0) {
                    return turnoJogador(grupo, heroi, inimigos);
                }
                Habilidade hab = habs.get(escolha - 1);
                if (heroi.getMana() < hab.getCustoMana()) {
                    view.exibirTexto("Mana insuficiente! Escolha outra acao.");
                    return turnoJogador(grupo, heroi, inimigos);
                }
                if ("CURA".equalsIgnoreCase(hab.getTipo())) {
                    Personagem aliado = escolherAliado(grupo);
                    if (aliado == null) {
                        return turnoJogador(grupo, heroi, inimigos);
                    }
                    heroi.gastarMana(hab.getCustoMana());
                    int curado = hab.executar(heroi, aliado);
                    view.exibirTexto(heroi.getNome() + " usou " + hab.getNome() + " em " + aliado.getNome() + " (+" + curado + " HP)!");
                } else {
                    Monstro alvo = escolherInimigo(inimigos);
                    if (alvo == null) {
                        return turnoJogador(grupo, heroi, inimigos);
                    }
                    heroi.gastarMana(hab.getCustoMana());
                    int dano = hab.executar(heroi, alvo);
                    view.exibirTexto(heroi.getNome() + " usou " + hab.getNome() + " em " + alvo.getNome() + " causando " + dano + " de dano!");
                    if (!alvo.estaVivo()) view.exibirTexto(alvo.getNome() + " foi derrotado!");
                }
                return false;
            }
            case 4: {
                List<Pocao> pocoes = grupo.getInventario().getPocoes();
                if (pocoes.isEmpty()) {
                    view.exibirTexto("Nenhuma pocao no inventario!");
                    return turnoJogador(grupo, heroi, inimigos);
                }
                view.exibirTexto("0 - Cancelar");
                for (int i = 0; i < pocoes.size(); i++) {
                    view.exibirTexto((i + 1) + " - " + pocoes.get(i).getNome() + " (" + pocoes.get(i).getDescricao() + ")");
                }
                int esc = view.lerInteiro("Escolha a pocao (0 para cancelar): ", 0, pocoes.size());
                if (esc == 0) {
                    return turnoJogador(grupo, heroi, inimigos);
                }
                Pocao p = pocoes.get(esc - 1);
                Personagem aliado = escolherAliado(grupo);
                if (aliado == null) {
                    return turnoJogador(grupo, heroi, inimigos);
                }
                String msg = p.usar(aliado);
                grupo.getInventario().remover(p);
                view.exibirTexto(msg);
                return false;
            }
            case 5: {
                if (random.nextInt(100) < 60) {
                    return true;
                } else {
                    view.exibirTexto("Falha ao tentar fugir!");
                    return false;
                }
            }
            default:
                return false;
        }
    }

    private void turnoMonstro(Grupo grupo, Monstro monstro) {
        List<Personagem> vivos = new ArrayList<>();
        for (Personagem p : grupo.getMembros()) {
            if (p.estaVivo()) vivos.add(p);
        }
        if (vivos.isEmpty()) return;

        int acao = monstro.escolherAcao();
        Personagem alvo = vivos.get(random.nextInt(vivos.size()));

        if (acao == 3) {
            monstro.defender();
            view.exibirTexto("\n[TURNO INIMIGO] " + monstro.getNome() + " assumiu postura defensiva!");
        } else if (acao == 2) {
            int dano = monstro.ataqueEspecial(alvo);
            view.exibirTexto("\n[TURNO INIMIGO] " + monstro.getNome() + " usou um ATAQUE ESPECIAL em " + alvo.getNome() + " causando " + dano + " de dano!");
        } else {
            int dano = monstro.atacar(alvo);
            view.exibirTexto("\n[TURNO INIMIGO] " + monstro.getNome() + " atacou " + alvo.getNome() + " causando " + dano + " de dano!");
        }

        if (!alvo.estaVivo()) {
            view.exibirTexto(">> " + alvo.getNome() + " caiu em combate!");
        }
        pausarBreve();
    }

    private void pausarBreve() {
        try {
            Thread.sleep(700);
        } catch (InterruptedException ignored) {
        }
    }

    private Monstro escolherInimigo(List<Monstro> inimigos) {
        List<Monstro> vivos = new ArrayList<>();
        for (Monstro m : inimigos) {
            if (m.estaVivo()) vivos.add(m);
        }
        view.exibirTexto("  [0] Cancelar");
        for (int i = 0; i < vivos.size(); i++) {
            Monstro m = vivos.get(i);
            view.exibirTexto("  [" + (i + 1) + "] " + m.getNome() + " (HP: " + m.getVida() + "/" + m.getVidaMax() + ")");
        }
        int idx = view.lerInteiro("Alvo (0 para cancelar): ", 0, vivos.size());
        if (idx == 0) return null;
        return vivos.get(idx - 1);
    }

    private Personagem escolherAliado(Grupo grupo) {
        List<Personagem> membros = grupo.getMembros();
        view.exibirTexto("  [0] Cancelar");
        for (int i = 0; i < membros.size(); i++) {
            Personagem p = membros.get(i);
            view.exibirTexto("  [" + (i + 1) + "] " + p.getNome() + " (HP: " + p.getVida() + "/" + p.getVidaMax() + ")");
        }
        int idx = view.lerInteiro("Escolha o personagem (0 para cancelar): ", 0, membros.size());
        if (idx == 0) return null;
        return membros.get(idx - 1);
    }

    private boolean existemInimigosVivos(List<Monstro> inimigos) {
        for (Monstro m : inimigos) {
            if (m.estaVivo()) return true;
        }
        return false;
    }

    private void exibirEstadoCombate(Grupo grupo, List<Monstro> inimigos) {
        view.exibirTexto("Herois:");
        for (Personagem p : grupo.getMembros()) {
            view.exibirTexto("  - " + p.getNome() + ": " + p.getVida() + "/" + p.getVidaMax() + " HP | " + p.getMana() + "/" + p.getManaMax() + " MP");
        }
        view.exibirTexto("Inimigos:");
        for (Monstro m : inimigos) {
            if (m.estaVivo()) {
                view.exibirTexto("  - " + m.getNome() + " [" + m.getTipo() + "]: " + m.getVida() + "/" + m.getVidaMax() + " HP");
            }
        }
    }
}