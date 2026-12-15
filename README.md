# Visualizador de Árvores Binárias

Aplicação desktop em Java (Swing) para criação, visualização gráfica e análise de árvores binárias, com suporte a **Árvore Binária de Busca (BST)**, **Árvore AVL** e **Árvore Rubro-Negra (Red-Black)**.

## Funcionalidades

- **Tipos de árvore**:
  - **Árvore Binária de Busca (BST)**
  - **Árvore AVL**: balanceamento automático com rotações simples (LL, RR) e duplas (LR, RL), animação passo a passo e histórico do fator de balanceamento.
  - **Árvore Rubro-Negra**: inserção com recoloração e rotações, exibição das cores dos nós, animação passo a passo e histórico explicativo das correções.
- **Percursos**: exibição dos caminhos **LNR** (Em-ordem), **NLR** (Pré-ordem) e **LRN** (Pós-ordem).
- **Análise**:
  - **Nó**: profundidade, nível, grau (número de filhos) e altura.
  - **Árvore**: altura, nível, profundidade máxima, quantidade total de nós e classificação (*Cheia*, *Completa* ou *Incompleta*).
- **Operações extras**:
  - Desfazer e Refazer (*Undo/Redo*).
  - Inverter subárvores (espelhamento).
  - Salvar a árvore como imagem (`.png`), em formato de parênteses alinhados (`.txt`) e exportar o histórico de balanceamento (`.txt`).
  - Carregar uma árvore previamente salva a partir de um arquivo `.txt`.

## Estrutura do Projeto

```text
src/main/java/org/example/
├── Main.java             # Ponto de entrada da aplicação
├── MainFrame.java        # Interface gráfica, controles, animações e importação/exportação
├── TreePanel.java        # Desenho gráfico da árvore
├── Tree.java             # Operações da árvore, percursos, rotações e parser de parênteses
├── No.java               # Modelo do nó (valor, filhos, pai, altura e cor)
├── AVLService.java       # Inserção e balanceamento passo a passo da árvore AVL
└── RedBlackService.java  # Inserção e balanceamento passo a passo da árvore Rubro-Negra
```

## Pré-requisitos

- **Java 17** ou superior (JDK)
- **Maven** *(opcional)*

## Como executar

### Com `javac` e `java`
```bash
javac -d out src/main/java/org/example/*.java
java -cp out org.example.Main
```

### Com Maven
```bash
mvn compile exec:java -Dexec.mainClass="org.example.Main"
```
