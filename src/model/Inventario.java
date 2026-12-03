package model;

import java.util.ArrayList;
import java.util.List;

public class Inventario {
    private List<Item> itens;

    public Inventario() {
        this.itens = new ArrayList<>();
    }

    public void adicionar(Item item) {
        itens.add(item);
    }

    public boolean remover(Item item) {
        return itens.remove(item);
    }

    public List<Item> getItens() {
        return itens;
    }

    public List<Pocao> getPocoes() {
        List<Pocao> lista = new ArrayList<>();
        for (Item item : itens) {
            if (item instanceof Pocao) {
                lista.add((Pocao) item);
            }
        }
        return lista;
    }
}
