package model;

public abstract class Item {
    private String id;
    private String nome;
    private int valor;
    private String descricao;

    public Item(String id, String nome, int valor, String descricao) {
        this.id = id;
        this.nome = nome;
        this.valor = valor;
        this.descricao = descricao;
    }

    public abstract String getCategoria();
    public abstract String usar(Personagem alvo);

    public String getId() { return id; }
    public String getNome() { return nome; }
    public int getValor() { return valor; }
    public String getDescricao() { return descricao; }

    @Override
    public String toString() {
        return "[" + getCategoria() + "] " + nome + " (" + valor + " ouro) - " + descricao;
    }
}
