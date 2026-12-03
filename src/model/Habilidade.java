package model;

public class Habilidade {
    private String nome;
    private int custoMana;
    private String tipo; // DANO ou CURA
    private int valorBase;

    public Habilidade(String nome, int custoMana, String tipo, int valorBase) {
        this.nome = nome;
        this.custoMana = custoMana;
        this.tipo = tipo;
        this.valorBase = valorBase;
    }

    public int executar(Personagem origem, Entidade alvo) {
        origem.setDefendendo(false);
        if ("CURA".equalsIgnoreCase(tipo)) {
            int cura = valorBase + (origem.getAtaqueTotal() / 2);
            alvo.curarVida(cura);
            return cura;
        } else {
            int danoBruto = valorBase + (origem.getAtaqueTotal() / 2) - (alvo.getDefesaTotal() / 3);
            int danoFinal = Math.max(2, danoBruto);
            alvo.receberDano(danoFinal);
            return danoFinal;
        }
    }

    public String getNome() { return nome; }
    public int getCustoMana() { return custoMana; }
    public String getTipo() { return tipo; }
    public int getValorBase() { return valorBase; }

    @Override
    public String toString() {
        return nome + " (Mana: " + custoMana + " | " + tipo + ": " + valorBase + ")";
    }
}
