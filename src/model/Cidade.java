package model;

public class Cidade extends Cenario {
    private Inn inn;
    private Loja loja;
    private Taverna taverna;

    public Cidade(String id, String nome, String descricao, Inn inn, Loja loja, Taverna taverna) {
        super(id, nome, descricao);
        this.inn = inn;
        this.loja = loja;
        this.taverna = taverna;
    }

    @Override
    public String getTipoCenario() {
        return "CIDADE";
    }

    public Inn getInn() { return inn; }
    public Loja getLoja() { return loja; }
    public Taverna getTaverna() { return taverna; }
}
