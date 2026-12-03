package model;

import java.util.ArrayList;
import java.util.List;

public class Grupo {
    private List<Personagem> membros;
    private int dinheiro;
    private Inventario inventario;
    private List<Quest> quests;

    public Grupo(int dinheiroInicial) {
        this.membros = new ArrayList<>();
        this.dinheiro = dinheiroInicial;
        this.inventario = new Inventario();
        this.quests = new ArrayList<>();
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

    public List<Personagem> getMembros() { return membros; }
    public int getDinheiro() { return dinheiro; }
    public void setDinheiro(int dinheiro) { this.dinheiro = dinheiro; }
    public Inventario getInventario() { return inventario; }
    public List<Quest> getQuests() { return quests; }
    public void setQuests(List<Quest> quests) { this.quests = quests; }
}
