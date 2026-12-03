package model;

public class Pocao extends Item {
    private int curaVida;
    private int curaMana;

    public Pocao(String id, String nome, int valor, int curaVida, int curaMana, String descricao) {
        super(id, nome, valor, descricao);
        this.curaVida = curaVida;
        this.curaMana = curaMana;
    }

    @Override
    public String getCategoria() {
        return "POCAO";
    }

    @Override
    public String usar(Personagem alvo) {
        if (curaVida > 0) alvo.curarVida(curaVida);
        if (curaMana > 0) alvo.recuperarMana(curaMana);
        return alvo.getNome() + " usou " + getNome() + " (+" + curaVida + " HP, +" + curaMana + " MP).";
    }

    public int getCuraVida() { return curaVida; }
    public int getCuraMana() { return curaMana; }
}
