package model;

public class Arma extends Item {
    private int bonusAtaque;

    public Arma(String id, String nome, int valor, int bonusAtaque, String descricao) {
        super(id, nome, valor, descricao);
        this.bonusAtaque = bonusAtaque;
    }

    @Override
    public String getCategoria() {
        return "ARMA";
    }

    @Override
    public String usar(Personagem alvo) {
        alvo.equiparArma(this);
        int ataqueTotal = alvo.getAtaque() + bonusAtaque;
        return alvo.getNome() + " equipou " + getNome() + "! ATQ total: " + ataqueTotal + " (" + alvo.getAtaque() + " ataque base + " + bonusAtaque + " bonus da arma).";
    }

    @Override
    public String toString() {
        return getNome() + " [ARMA] - Ataque base + " + bonusAtaque + " bonus | " + getDescricao() + " (" + getValor() + " ouro)";
    }

    public int getBonusAtaque() {
        return bonusAtaque;
    }
}