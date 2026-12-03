# Projeto RPG em Console (Java - POO / MVC)

Projeto desenvolvido para a Unidade Curricular **Programacao de Solucoes Computacionais** (A3).

## Estrutura do Projeto

- `dados/`
  - `classes.txt`: 5 classes jogaveis com atributos base e 3 habilidades especiais cada.
  - `items.txt`: 5 pocoes, 20 armas e 20 armaduras carregadas dinamicamente.
  - `monstros.txt`: 22 inimigos divididos por nivel de perigo.
  - `textos.txt`: Descricoes de introducao, cidades, campos, cavernas e quests.
  - `save.txt`: Gerado automaticamente ao salvar em um INN (criptografado em AES).
- `src/`
  - `model/`: Classes de dominio (`Entidade`, `Personagem`, `Monstro`, `Cenario`, `Cidade`, `CampoAberto`, `Caverna`, `Item`, `Pocao`, `Arma`, `Armadura`, `Inventario`, `Grupo`, `Quest`, `Inn`, `Loja`, `Taverna`).
  - `persistence/`: `ArquivoParser` (leitura dos `.txt`) e `SaveManager` (criptografia AES).
  - `view/`: `ConsoleView` (entrada e saida em terminal).
  - `controller/`: `JogoController` e `BatalhaController`.

## Como Compilar e Executar pelo Terminal

Na pasta raiz `ProjetoRPG`:

```bash
mkdir -p bin
javac -encoding UTF-8 -d bin src/model/*.java src/persistence/*.java src/view/*.java src/controller/*.java src/Main.java
java -cp bin Main
```
