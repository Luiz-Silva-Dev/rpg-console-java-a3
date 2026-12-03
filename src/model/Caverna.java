package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Caverna extends Cenario {
    private int tierMonstros;
    private List<Monstro> poolMonstros;
    private Item tesouro;
    private int ouroTesouro;
    private boolean tesouroColetado;
    private Random random;

    public Caverna(String id, String nome, String descricao, int tierMonstros, List<Monstro> poolMonstros, Item tesouro, int ouroTesouro) {
        super(id, nome, descricao);
        this.tierMonstros = tierMonstros;
        this.poolMonstros = poolMonstros;
        this.tesouro = tesouro;
        this.ouroTesouro = ouroTesouro;
        this.tesouroColetado = false;
        this.random = new Random();
    }

    @Override
    public String getTipoCenario() {
        return "CAVERNA";
    }

    public List<Monstro> gerarEncontroCaverna() {
        List<Monstro> candidatos = new ArrayList<>();
        for (Monstro m : poolMonstros) {
            if (m.getTier() >= Math.max(1, tierMonstros - 1) && m.getTier() <= tierMonstros) {
                candidatos.add(m);
            }
        }
        List<Monstro> encontro = new ArrayList<>();
        int qtd = 3; // Cavernas sao mais perigosas
        for (int i = 0; i < qtd; i++) {
            Monstro base = candidatos.get(random.nextInt(candidatos.size()));
            Monstro clone = base.clonar();
            clone.setNome(clone.getNome() + " #" + (i + 1));
            encontro.add(clone);
        }
        return encontro;
    }

    public Item getTesouro() { return tesouro; }
    public int getOuroTesouro() { return ouroTesouro; }
    public boolean isTesouroColetado() { return tesouroColetado; }
    public void setTesouroColetado(boolean tesouroColetado) { this.tesouroColetado = tesouroColetado; }
}
