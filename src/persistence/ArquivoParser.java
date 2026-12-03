package persistence;

import model.*;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class ArquivoParser {
    private String pastaDados;

    public ArquivoParser() {
        if (new File("dados").exists()) {
            this.pastaDados = "dados/";
        } else if (new File("../dados").exists()) {
            this.pastaDados = "../dados/";
        } else {
            this.pastaDados = "dados/";
        }
    }

    private List<String> lerLinhasValidas(String nomeArquivo) {
        List<String> linhas = new ArrayList<>();
        File arquivo = new File(pastaDados + nomeArquivo);
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                linha = linha.trim();
                if (!linha.isEmpty() && !linha.startsWith("#")) {
                    linhas.add(linha);
                }
            }
        } catch (Exception e) {
            System.out.println("Erro ao ler arquivo " + arquivo.getPath() + ": " + e.getMessage());
        }
        return linhas;
    }

    public Map<String, String[]> carregarClasses() {
        Map<String, String[]> classesMap = new LinkedHashMap<>();
        for (String linha : lerLinhasValidas("classes.txt")) {
            String[] partes = linha.split(";");
            if (partes.length >= 7) {
                classesMap.put(partes[0].trim(), partes);
            }
        }
        return classesMap;
    }

    public Personagem criarPersonagemPorClasse(String nomeHeroi, String nomeClasse, Map<String, String[]> classesMap) {
        String[] dados = classesMap.get(nomeClasse);
        if (dados == null) {
            throw new IllegalArgumentException("Classe nao encontrada: " + nomeClasse);
        }
        int vida = Integer.parseInt(dados[1].trim());
        int mana = Integer.parseInt(dados[2].trim());
        int ataque = Integer.parseInt(dados[3].trim());
        int defesa = Integer.parseInt(dados[4].trim());
        int velocidade = Integer.parseInt(dados[5].trim());

        List<Habilidade> habilidades = new ArrayList<>();
        String[] habsRaw = dados[6].split("\\|");
        for (String h : habsRaw) {
            String[] hPartes = h.split(":");
            if (hPartes.length >= 4) {
                habilidades.add(new Habilidade(
                        hPartes[0].trim(),
                        Integer.parseInt(hPartes[1].trim()),
                        hPartes[2].trim(),
                        Integer.parseInt(hPartes[3].trim())
                ));
            }
        }
        return new Personagem(nomeHeroi, nomeClasse, vida, mana, ataque, defesa, velocidade, habilidades);
    }

    public List<Item> carregarItems() {
        List<Item> itens = new ArrayList<>();
        for (String linha : lerLinhasValidas("items.txt")) {
            String[] p = linha.split(";");
            if (p.length >= 7) {
                String tipo = p[0].trim().toUpperCase();
                String id = p[1].trim();
                String nome = p[2].trim();
                int valor = Integer.parseInt(p[3].trim());
                int attr1 = Integer.parseInt(p[4].trim());
                int attr2 = Integer.parseInt(p[5].trim());
                String desc = p[6].trim();

                switch (tipo) {
                    case "POCAO":
                        itens.add(new Pocao(id, nome, valor, attr1, attr2, desc));
                        break;
                    case "ARMA":
                        itens.add(new Arma(id, nome, valor, attr1, desc));
                        break;
                    case "ARMADURA":
                        itens.add(new Armadura(id, nome, valor, attr1, desc));
                        break;
                }
            }
        }
        return itens;
    }

    public List<Monstro> carregarMonstros() {
        List<Monstro> monstros = new ArrayList<>();
        for (String linha : lerLinhasValidas("monstros.txt")) {
            String[] p = linha.split(";");
            if (p.length >= 11) {
                monstros.add(new Monstro(
                        p[0].trim(),
                        p[1].trim(),
                        p[2].trim(),
                        Integer.parseInt(p[3].trim()),
                        Integer.parseInt(p[4].trim()),
                        Integer.parseInt(p[5].trim()),
                        Integer.parseInt(p[6].trim()),
                        Integer.parseInt(p[7].trim()),
                        Integer.parseInt(p[8].trim()),
                        Integer.parseInt(p[9].trim()),
                        Integer.parseInt(p[10].trim())
                ));
            }
        }
        return monstros;
    }

    public Map<String, String> carregarTextos() {
        Map<String, String> textos = new HashMap<>();
        for (String linha : lerLinhasValidas("textos.txt")) {
            int idx = linha.indexOf('=');
            if (idx > 0) {
                String chave = linha.substring(0, idx).trim();
                String valor = linha.substring(idx + 1).trim().replace("\\n", System.lineSeparator());
                textos.put(chave, valor);
            }
        }
        return textos;
    }
}
