package model;

import java.util.ArrayList;
import java.util.List;

public abstract class Cenario {
    private String id;
    private String nome;
    private String descricao;
    private List<Cenario> conexoes;

    public Cenario(String id, String nome, String descricao) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.conexoes = new ArrayList<>();
    }

    public void adicionarConexao(Cenario destino) {
        if (!conexoes.contains(destino)) {
            conexoes.add(destino);
        }
    }

    public abstract String getTipoCenario();

    public String getId() { return id; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public List<Cenario> getConexoes() { return conexoes; }
}
