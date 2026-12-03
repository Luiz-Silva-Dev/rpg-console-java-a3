package model;

import java.util.ArrayList;
import java.util.List;

public class Taverna {
    private String nome;
    private List<Quest> questsLocais;

    public Taverna(String nome, List<Quest> questsLocais) {
        this.nome = nome;
        this.questsLocais = new ArrayList<>(questsLocais);
    }

    public String getNome() { return nome; }
    public List<Quest> getQuestsLocais() { return questsLocais; }
}
