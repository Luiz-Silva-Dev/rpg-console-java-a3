package model;

public abstract class Entidade {
    private String nome;
    private int vida;
    private int vidaMax;
    private int mana;
    private int manaMax;
    private int ataque;
    private int defesa;
    private int velocidade;
    private boolean defendendo;

    public Entidade(String nome, int vida, int mana, int ataque, int defesa, int velocidade) {
        this.nome = nome;
        this.vida = vida;
        this.vidaMax = vida;
        this.mana = mana;
        this.manaMax = mana;
        this.ataque = ataque;
        this.defesa = defesa;
        this.velocidade = velocidade;
        this.defendendo = false;
    }

    public abstract int getAtaqueTotal();
    public abstract int getDefesaTotal();

    public int atacar(Entidade alvo) {
        this.defendendo = false;
        int danoBruto = getAtaqueTotal() - (alvo.getDefesaTotal() / 2);
        int danoFinal = Math.max(1, danoBruto);
        alvo.receberDano(danoFinal);
        return danoFinal;
    }

    public void defender() {
        this.defendendo = true;
    }

    public void receberDano(int dano) {
        int danoAplicado = defendendo ? Math.max(1, dano / 2) : dano;
        this.defendendo = false;
        this.vida = Math.max(0, this.vida - danoAplicado);
    }

    public void curarVida(int quantidade) {
        this.vida = Math.min(this.vidaMax, this.vida + quantidade);
    }

    public void recuperarMana(int quantidade) {
        this.mana = Math.min(this.manaMax, this.mana + quantidade);
    }

    public boolean gastarMana(int custo) {
        if (this.mana < custo) {
            return false;
        }
        this.mana -= custo;
        return true;
    }

    public boolean estaVivo() {
        return this.vida > 0;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public int getVida() { return vida; }
    public void setVida(int vida) { this.vida = Math.max(0, Math.min(vidaMax, vida)); }
    public int getVidaMax() { return vidaMax; }
    public void setVidaMax(int vidaMax) { this.vidaMax = vidaMax; }
    public int getMana() { return mana; }
    public void setMana(int mana) { this.mana = Math.max(0, Math.min(manaMax, mana)); }
    public int getManaMax() { return manaMax; }
    public void setManaMax(int manaMax) { this.manaMax = manaMax; }
    public int getAtaque() { return ataque; }
    public void setAtaque(int ataque) { this.ataque = ataque; }
    public int getDefesa() { return defesa; }
    public void setDefesa(int defesa) { this.defesa = defesa; }
    public int getVelocidade() { return velocidade; }
    public void setVelocidade(int velocidade) { this.velocidade = velocidade; }
    public boolean isDefendendo() { return defendendo; }
    public void setDefendendo(boolean defendendo) { this.defendendo = defendendo; }
}
