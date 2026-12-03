package model;

public class Armadura extends Item {
    private int bonusDefesa;

    public Armadura(String id, String nome, int valor, int bonusDefesa, String descricao) {
        super(id, nome, valor, descricao);
        this.bonusDefesa = bonusDefesa;
    }

    @Override
    public String getCategoria() {
        return "ARMADURA";
    }

    @Override
    public String usar(Personagem alvo) {
        alvo.equiparArmadura(this);
        int defesaTotal = alvo.getDefesa() + bonusDefesa;
        return alvo.getNome() + " equipou " + getNome() + "! DEF total: " + defesaTotal + " (" + alvo.getDefesa() + " defesa base + " + bonusDefesa + " bonus da armadura).";
    }

    @Override
    public String toString() {
        return getNome() + " [ARMADURA] - Defesa base + " + bonusDefesa + " bonus | " + getDescricao() + " (" + getValor() + " ouro)";
    }

    public int getBonusDefesa() {
        return bonusDefesa;
    }
}