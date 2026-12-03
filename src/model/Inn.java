package model;

public class Inn {
    private String nome;
    private int custoDescanso;

    public Inn(String nome, int custoDescanso) {
        this.nome = nome;
        this.custoDescanso = custoDescanso;
    }

    public boolean descansar(Grupo grupo) {
        if (!grupo.gastarDinheiro(custoDescanso)) {
            return false;
        }
        for (Personagem p : grupo.getMembros()) {
            p.setVida(p.getVidaMax());
            p.setMana(p.getManaMax());
        }
        return true;
    }

    public String getNome() { return nome; }
    public int getCustoDescanso() { return custoDescanso; }
}
