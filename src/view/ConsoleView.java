package view;

import model.*;

import java.util.List;
import java.util.Scanner;

public class ConsoleView {
    private Scanner scanner;

    public ConsoleView() {
        this.scanner = new Scanner(System.in);
    }

    public void exibirTexto(String texto) {
        System.out.println(texto);
    }

    public void exibirTitulo(String titulo) {
        System.out.println("\n========================================");
        System.out.println(" " + titulo);
        System.out.println("========================================");
    }

    public int lerInteiro(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String entrada = scanner.nextLine().trim();
            try {
                int valor = Integer.parseInt(entrada);
                if (valor >= min && valor <= max) {
                    return valor;
                }
                System.out.println("Opcao fora do intervalo (" + min + " a " + max + "). Tente novamente.");
            } catch (NumberFormatException e) {
                System.out.println("Entrada invalida. Digite apenas numeros.");
            }
        }
    }

    public String lerTexto(String prompt) {
        while (true) {
            System.out.print(prompt);
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("O texto nao pode ficar vazio.");
        }
    }

    public void exibirStatusGrupo(Grupo grupo) {
        System.out.println("\n--- GRUPO (Ouro: " + grupo.getDinheiro() + ") ---");
        List<Personagem> membros = grupo.getMembros();
        for (int i = 0; i < membros.size(); i++) {
            Personagem p = membros.get(i);

            String textoAtq;
            String arma;
            if (p.getArmaEquipada() != null) {
                int bonusAtq = p.getArmaEquipada().getBonusAtaque();
                textoAtq = p.getAtaqueTotal() + " (" + p.getAtaque() + " base + " + bonusAtq + " bonus)";
                arma = p.getArmaEquipada().getNome() + " (+" + bonusAtq + " ATQ)";
            } else {
                textoAtq = String.valueOf(p.getAtaqueTotal());
                arma = "Nenhuma";
            }

            String textoDef;
            String armadura;
            if (p.getArmaduraEquipada() != null) {
                int bonusDef = p.getArmaduraEquipada().getBonusDefesa();
                textoDef = p.getDefesaTotal() + " (" + p.getDefesa() + " base + " + bonusDef + " bonus)";
                armadura = p.getArmaduraEquipada().getNome() + " (+" + bonusDef + " DEF)";
            } else {
                textoDef = String.valueOf(p.getDefesaTotal());
                armadura = "Nenhuma";
            }

            System.out.printf("[%d] %s (%s Nv.%d) | HP: %d/%d | MP: %d/%d | ATQ: %s | DEF: %s | VEL: %d | XP: %d/%d%n",
                    i + 1, p.getNome(), p.getClasseNome(), p.getNivel(),
                    p.getVida(), p.getVidaMax(), p.getMana(), p.getManaMax(),
                    textoAtq, textoDef, p.getVelocidade(),
                    p.getXp(), p.getNivel() * 60);
            System.out.println("    Equipamentos -> Arma: " + arma + " | Armadura: " + armadura);
        }
    }

    public void pausar() {
        System.out.print("\nPressione ENTER para continuar...");
        scanner.nextLine();
    }
}