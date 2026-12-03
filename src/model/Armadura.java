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
        return alvo.getNome() + " equipou a armadura " + getNome() + " (+" + bonusDefesa + " DEF).";
    }

    public int getBonusDefesa() { return bonusDefesa; }
}
