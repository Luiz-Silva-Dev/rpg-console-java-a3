# Projeto RPG em Console (Java - POO / MVC)

Projeto desenvolvido para a Unidade Curricular **Programação de Soluções Computacionais** (A3).

## Estrutura do Projeto

- `dados/`
  - `classes.txt`: 5 classes jogáveis com atributos base e 3 habilidades especiais cada.
  - `items.txt`: 5 poções, 20 armas e 20 armaduras carregadas dinamicamente.
  - `monstros.txt`: 22 inimigos divididos por nível de perigo.
  - `textos.txt`: Descrições de introdução, cidades, campos, cavernas e quests.
  - `save.txt`: Gerado automaticamente ao salvar em um INN (criptografado em AES).
- `src/`
  - `model/`: Classes de domínio (`Entidade`, `Personagem`, `Monstro`, `Cenario`, `Cidade`, `CampoAberto`, `Caverna`, `Item`, `Pocao`, `Arma`, `Armadura`, `Inventario`, `Grupo`, `Quest`, `Inn`, `Loja`, `Taverna`).
  - `persistence/`: `ArquivoParser` (leitura dos `.txt`) e `SaveManager` (criptografia AES).
  - `view/`: `ConsoleView` (entrada e saída em terminal).
  - `controller/`: `JogoController` e `BatalhaController`.

## Como Compilar e Executar pelo Terminal

Na pasta raiz do projeto:

```bash
mkdir -p bin
javac -encoding UTF-8 -d bin src/model/*.java src/persistence/*.java src/view/*.java src/controller/*.java src/Main.java
java -cp bin Main
