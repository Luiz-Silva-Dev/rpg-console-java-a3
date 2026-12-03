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
        return alvo.getNome() + " equipou a arma " + getNome() + " (+" + bonusAtaque + " ATQ).";
    }

    public int getBonusAtaque() { return bonusAtaque; }
}
