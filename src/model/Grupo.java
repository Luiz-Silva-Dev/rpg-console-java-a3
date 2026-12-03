package model;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Grupo {
    private List<Personagem> membros;
    private int dinheiro;
    private Inventario inventario;
    private List<Quest> quests;
    private Set<String> cidadesVisitadas;

    public Grupo(int dinheiroInicial) {
        this.membros = new ArrayList<>();
        this.dinheiro = dinheiroInicial;
        this.inventario = new Inventario();
        this.quests = new ArrayList<>();
        this.cidadesVisitadas = new LinkedHashSet<>();
    }

    public void adicionarMembro(Personagem p) {
        if (membros.size() < 4) {
            membros.add(p);
        }
    }

    public boolean gastarDinheiro(int valor) {
        if (dinheiro < valor) {
            return false;
        }
        dinheiro -= valor;
        return true;
    }

    public void receberDinheiro(int valor) {
        dinheiro += valor;
    }

    public boolean estaVivo() {
        for (Personagem p : membros) {
            if (p.estaVivo()) return true;
        }
        return false;
    }

    public void registrarCidadeVisitada(String cidadeId) {
        if (cidadeId != null && !cidadeId.isEmpty()) {
            cidadesVisitadas.add(cidadeId);
        }
    }

    public List<Personagem> getMembros() { return membros; }
    public int getDinheiro() { return dinheiro; }
    public void setDinheiro(int dinheiro) { this.dinheiro = dinheiro; }
    public Inventario getInventario() { return inventario; }
    public List<Quest> getQuests() { return quests; }
    public void setQuests(List<Quest> quests) { this.quests = quests; }
    public Set<String> getCidadesVisitadas() { return cidadesVisitadas; }
    public void setCidadesVisitadas(Set<String> cidadesVisitadas) {
        this.cidadesVisitadas = (cidadesVisitadas != null) ? cidadesVisitadas : new LinkedHashSet<>();
    }
}