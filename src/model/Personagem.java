package model;

import java.util.ArrayList;
import java.util.List;

public class Personagem extends Entidade {
    private String classeNome;
    private int xp;
    private int nivel;
    private Arma armaEquipada;
    private Armadura armaduraEquipada;
    private List<Habilidade> especiais;

    public Personagem(String nome, String classeNome, int vida, int mana, int ataque, int defesa, int velocidade, List<Habilidade> especiais) {
        super(nome, vida, mana, ataque, defesa, velocidade);
        this.classeNome = classeNome;
        this.xp = 0;
        this.nivel = 1;
        this.especiais = new ArrayList<>(especiais);
    }

    @Override
    public int getAtaqueTotal() {
        int bonus = (armaEquipada != null) ? armaEquipada.getBonusAtaque() : 0;
        return getAtaque() + bonus;
    }

    @Override
    public int getDefesaTotal() {
        int bonus = (armaduraEquipada != null) ? armaduraEquipada.getBonusDefesa() : 0;
        return getDefesa() + bonus;
    }

    public void equiparArma(Arma novaArma) {
        this.armaEquipada = novaArma;
    }

    public void equiparArmadura(Armadura novaArmadura) {
        this.armaduraEquipada = novaArmadura;
    }

    public boolean ganharXp(int quantidade) {
        this.xp += quantidade;
        int xpNecessario = this.nivel * 60;
        if (this.xp >= xpNecessario) {
            this.xp -= xpNecessario;
            this.nivel++;
            setVidaMax(getVidaMax() + 18);
            setVida(getVidaMax());
            setManaMax(getManaMax() + 10);
            setMana(getManaMax());
            setAtaque(getAtaque() + 4);
            setDefesa(getDefesa() + 3);
            setVelocidade(getVelocidade() + 1);
            return true;
        }
        return false;
    }

    public String getClasseNome() { return classeNome; }
    public int getXp() { return xp; }
    public void setXp(int xp) { this.xp = xp; }
    public int getNivel() { return nivel; }
    public void setNivel(int nivel) { this.nivel = nivel; }
    public Arma getArmaEquipada() { return armaEquipada; }
    public Armadura getArmaduraEquipada() { return armaduraEquipada; }
    public List<Habilidade> getEspeciais() { return especiais; }
}
