package model;

import java.util.ArrayList;
import java.util.List;

public class Loja {
    private String nome;
    private List<Item> catalogo;

    public Loja(String nome, List<Item> catalogo) {
        this.nome = nome;
        this.catalogo = new ArrayList<>(catalogo);
    }

    public boolean comprar(Grupo grupo, int indice) {
        if (indice < 0 || indice >= catalogo.size()) return false;
        Item escolhido = catalogo.get(indice);
        if (!grupo.gastarDinheiro(escolhido.getValor())) {
            return false;
        }
        grupo.getInventario().adicionar(escolhido);
        return true;
    }

    public String getNome() { return nome; }
    public List<Item> getCatalogo() { return catalogo; }
}
