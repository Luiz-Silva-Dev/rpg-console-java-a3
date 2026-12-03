package persistence;

import model.*;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

public class SaveManager {
    private static final String CHAVE_SECRETA = "RpgValenA3Key123"; // 16 bytes (AES-128)
    private String caminhoSave;

    public SaveManager() {
        if (new File("dados").exists()) {
            this.caminhoSave = "dados/save.txt";
        } else if (new File("../dados").exists()) {
            this.caminhoSave = "../dados/save.txt";
        } else {
            this.caminhoSave = "save.txt";
        }
    }

    private String criptografar(String textoPlano) throws Exception {
        SecretKeySpec key = new SecretKeySpec(CHAVE_SECRETA.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] criptografado = cipher.doFinal(textoPlano.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(criptografado);
    }

    private String descriptografar(String textoBase64) throws Exception {
        SecretKeySpec key = new SecretKeySpec(CHAVE_SECRETA.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] decodificado = Base64.getDecoder().decode(textoBase64.trim());
        return new String(cipher.doFinal(decodificado), StandardCharsets.UTF_8);
    }

    public boolean existeSave() {
        File f = new File(caminhoSave);
        return f.exists() && f.length() > 0;
    }

    public boolean salvar(Grupo grupo, String cenarioAtualId, List<Cenario> todosCenarios) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("CENARIO=").append(cenarioAtualId).append("\n");
            sb.append("DINHEIRO=").append(grupo.getDinheiro()).append("\n");

            // Inventario
            List<String> itemIds = new ArrayList<>();
            for (Item it : grupo.getInventario().getItens()) {
                itemIds.add(it.getId());
            }
            sb.append("INVENTARIO=").append(String.join(",", itemIds)).append("\n");

            // Cavernas tesouros
            List<String> cavernasAbertas = new ArrayList<>();
            for (Cenario c : todosCenarios) {
                if (c instanceof Caverna && ((Caverna) c).isTesouroColetado()) {
                    cavernasAbertas.add(c.getId());
                }
            }
            sb.append("CAVERNAS=").append(String.join(",", cavernasAbertas)).append("\n");

            // Cidades visitadas
            sb.append("CIDADES_VISITADAS=").append(String.join(",", grupo.getCidadesVisitadas())).append("\n");

            // Quests
            for (Quest q : grupo.getQuests()) {
                sb.append("QUEST=").append(q.getId()).append(";")
                        .append(q.isAceita()).append(";")
                        .append(q.isConcluida()).append(";")
                        .append(q.isEntregue()).append(";")
                        .append(q.getProgressoAtual()).append("\n");
            }

            // Personagens
            for (Personagem p : grupo.getMembros()) {
                String armaId = (p.getArmaEquipada() != null) ? p.getArmaEquipada().getId() : "NONE";
                String armaduraId = (p.getArmaduraEquipada() != null) ? p.getArmaduraEquipada().getId() : "NONE";
                sb.append("HEROI=").append(p.getNome()).append(";")
                        .append(p.getClasseNome()).append(";")
                        .append(p.getNivel()).append(";")
                        .append(p.getXp()).append(";")
                        .append(p.getVida()).append(";")
                        .append(p.getVidaMax()).append(";")
                        .append(p.getMana()).append(";")
                        .append(p.getManaMax()).append(";")
                        .append(p.getAtaque()).append(";")
                        .append(p.getDefesa()).append(";")
                        .append(p.getVelocidade()).append(";")
                        .append(armaId).append(";")
                        .append(armaduraId).append("\n");
            }

            String conteudoCriptografado = criptografar(sb.toString());
            Files.write(new File(caminhoSave).toPath(), conteudoCriptografado.getBytes(StandardCharsets.UTF_8));
            return true;
        } catch (Exception e) {
            System.out.println("Falha ao salvar jogo criptografado: " + e.getMessage());
            return false;
        }
    }

    public String carregar(Grupo grupo, ArquivoParser parser, Map<String, String[]> classesMap, List<Item> catalogoItens, List<Quest> questsBase, List<Cenario> todosCenarios) {
        try {
            String conteudoCriptografado = new String(Files.readAllBytes(new File(caminhoSave).toPath()), StandardCharsets.UTF_8);
            String plano = descriptografar(conteudoCriptografado);

            Map<String, Item> mapaItens = new HashMap<>();
            for (Item i : catalogoItens) {
                mapaItens.put(i.getId(), i);
            }

            Map<String, Quest> mapaQuests = new HashMap<>();
            for (Quest q : questsBase) {
                mapaQuests.put(q.getId(), q);
            }

            grupo.getMembros().clear();
            grupo.getInventario().getItens().clear();
            grupo.setQuests(questsBase);
            grupo.getCidadesVisitadas().clear();
            grupo.registrarCidadeVisitada("C1");

            String cenarioId = "C1";
            for (String linha : plano.split("\n")) {
                linha = linha.trim();
                if (linha.isEmpty()) continue;

                if (linha.startsWith("CENARIO=")) {
                    cenarioId = linha.substring("CENARIO=".length());
                } else if (linha.startsWith("DINHEIRO=")) {
                    grupo.setDinheiro(Integer.parseInt(linha.substring("DINHEIRO=".length())));
                } else if (linha.startsWith("INVENTARIO=")) {
                    String raw = linha.substring("INVENTARIO=".length());
                    if (!raw.isEmpty()) {
                        for (String id : raw.split(",")) {
                            Item item = mapaItens.get(id);
                            if (item != null) grupo.getInventario().adicionar(item);
                        }
                    }
                } else if (linha.startsWith("CAVERNAS=")) {
                    String raw = linha.substring("CAVERNAS=".length());
                    if (!raw.isEmpty()) {
                        Set<String> abertas = new HashSet<>(Arrays.asList(raw.split(",")));
                        for (Cenario c : todosCenarios) {
                            if (c instanceof Caverna && abertas.contains(c.getId())) {
                                ((Caverna) c).setTesouroColetado(true);
                            }
                        }
                    }
                } else if (linha.startsWith("CIDADES_VISITADAS=")) {
                    String raw = linha.substring("CIDADES_VISITADAS=".length());
                    if (!raw.isEmpty()) {
                        for (String id : raw.split(",")) {
                            grupo.registrarCidadeVisitada(id);
                        }
                    }
                } else if (linha.startsWith("QUEST=")) {
                    String[] p = linha.substring("QUEST=".length()).split(";");
                    Quest q = mapaQuests.get(p[0]);
                    if (q != null && p.length >= 5) {
                        q.setAceita(Boolean.parseBoolean(p[1]));
                        q.setConcluida(Boolean.parseBoolean(p[2]));
                        q.setEntregue(Boolean.parseBoolean(p[3]));
                        q.setProgressoAtual(Integer.parseInt(p[4]));
                    }
                } else if (linha.startsWith("HEROI=")) {
                    String[] p = linha.substring("HEROI=".length()).split(";");
                    Personagem heroi = parser.criarPersonagemPorClasse(p[0], p[1], classesMap);
                    heroi.setNivel(Integer.parseInt(p[2]));
                    heroi.setXp(Integer.parseInt(p[3]));
                    heroi.setVidaMax(Integer.parseInt(p[5]));
                    heroi.setVida(Integer.parseInt(p[4]));
                    heroi.setManaMax(Integer.parseInt(p[7]));
                    heroi.setMana(Integer.parseInt(p[6]));
                    heroi.setAtaque(Integer.parseInt(p[8]));
                    heroi.setDefesa(Integer.parseInt(p[9]));
                    heroi.setVelocidade(Integer.parseInt(p[10]));

                    if (!"NONE".equals(p[11]) && mapaItens.get(p[11]) instanceof Arma) {
                        heroi.equiparArma((Arma) mapaItens.get(p[11]));
                    }
                    if (!"NONE".equals(p[12]) && mapaItens.get(p[12]) instanceof Armadura) {
                        heroi.equiparArmadura((Armadura) mapaItens.get(p[12]));
                    }
                    grupo.adicionarMembro(heroi);
                }
            }

            if (cenarioId.startsWith("C")) {
                grupo.registrarCidadeVisitada(cenarioId);
            }

            return cenarioId;
        } catch (Exception e) {
            System.out.println("Erro ao carregar save: " + e.getMessage());
            return null;
        }
    }
}