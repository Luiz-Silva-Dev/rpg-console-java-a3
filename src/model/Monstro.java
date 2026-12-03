package model;

import java.util.Random;

public class Monstro extends Entidade {
    private String id;
    private String tipo;
    private int xpRecompensa;
    private int ouroRecompensa;
    private int tier;
    private Random random;

    public Monstro(String id, String nome, String tipo, int vida, int mana, int ataque, int defesa, int velocidade, int xpRecompensa, int ouroRecompensa, int tier) {
        super(nome, vida, mana, ataque, defesa, velocidade);
        this.id = id;
        this.tipo = tipo;
        this.xpRecompensa = xpRecompensa;
        this.ouroRecompensa = ouroRecompensa;
        this.tier = tier;
        this.random = new Random();
    }

    public Monstro clonar() {
        return new Monstro(id, getNome(), tipo, getVidaMax(), getManaMax(), getAtaque(), getDefesa(), getVelocidade(), xpRecompensa, ouroRecompensa, tier);
    }

    public int escolherAcao() {
        if (getVida() < getVidaMax() * 0.35 && random.nextInt(100) < 25) {
            return 3;
        }
        if (getMana() >= 15 && random.nextInt(100) < 35) {
            return 2;
        }
        return 1;
    }

    public int ataqueEspecial(Entidade alvo) {
        setDefendendo(false);
        gastarMana(15);
        int danoBruto = (int) (getAtaqueTotal() * 1.4) - (alvo.getDefesaTotal() / 2);
        int danoFinal = Math.max(2, danoBruto);
        alvo.receberDano(danoFinal);
        return danoFinal;
    }

    @Override
    public int getAtaqueTotal() {
        return getAtaque();
    }

    @Override
    public int getDefesaTotal() {
        return getDefesa();
    }

    public String getId() { return id; }
    public String getTipo() { return tipo; }
    public int getXpRecompensa() { return xpRecompensa; }
    public int getOuroRecompensa() { return ouroRecompensa; }
    public int getTier() { return tier; }
}