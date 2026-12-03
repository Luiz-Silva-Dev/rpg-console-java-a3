package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CampoAberto extends Cenario {
    private int tierMonstros;
    private List<Monstro> poolMonstros;
    private Random random;

    public CampoAberto(String id, String nome, String descricao, int tierMonstros, List<Monstro> poolMonstros) {
        super(id, nome, descricao);
        this.tierMonstros = tierMonstros;
        this.poolMonstros = poolMonstros;
        this.random = new Random();
    }

    @Override
    public String getTipoCenario() {
        return "CAMPO_ABERTO";
    }

    public List<Monstro> gerarEncontro() {
        List<Monstro> candidatos = new ArrayList<>();
        for (Monstro m : poolMonstros) {
            if (m.getTier() <= tierMonstros) {
                candidatos.add(m);
            }
        }
        List<Monstro> encontro = new ArrayList<>();
        int qtd = 2 + random.nextInt(2); // 2 a 3 inimigos
        for (int i = 0; i < qtd; i++) {
            Monstro base = candidatos.get(random.nextInt(candidatos.size()));
            Monstro clone = base.clonar();
            clone.setNome(clone.getNome() + " #" + (i + 1));
            encontro.add(clone);
        }
        return encontro;
    }

    public int getTierMonstros() { return tierMonstros; }
}
