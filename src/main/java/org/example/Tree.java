package org.example;

import java.util.LinkedList;
import java.util.Queue;

public class Tree {
    public No root;

    public String caminhoLNR(No raiz) {
        StringBuilder caminho = new StringBuilder();

        if (raiz != null) {
            caminho.append(caminhoLNR(raiz.esq));
            caminho.append(raiz.item).append(" ");
            caminho.append(caminhoLNR(raiz.dir));
        }

        return caminho.toString();
    }

    public String caminhoNLR(No raiz) {
        StringBuilder caminho = new StringBuilder();

        if (raiz != null) {
            caminho.append(raiz.item).append(" ");
            caminho.append(caminhoNLR(raiz.esq));
            caminho.append(caminhoNLR(raiz.dir));
        }

        return caminho.toString();
    }

    public String caminhoLRN(No raiz) {
        StringBuilder caminho = new StringBuilder();

        if (raiz != null) {
            caminho.append(caminhoLRN(raiz.esq));
            caminho.append(caminhoLRN(raiz.dir));
            caminho.append(raiz.item).append(" ");
        }

        return caminho.toString();
    }

    public void inserir(Long v) {
        No novo = new No();
        novo.item = v;
        novo.dir = null;
        novo.esq = null;

        if (root == null) {
            root = novo;
        } else {
            No atual = root;
            No anterior;

            while (true) {
                anterior = atual;

                if (v.equals(atual.item)) {
                    throw new RuntimeException("Numero ja existe na arvore: " + v);
                }

                if (v < atual.item) {
                    atual = atual.esq;
                    if (atual == null) {
                        anterior.esq = novo;
                        return;
                    }
                } else {
                    atual = atual.dir;
                    if (atual == null) {
                        anterior.dir = novo;
                        return;
                    }
                }
            }
        }
    }

    public No buscar(Long valor) {
        No atual = root;

        while (atual != null) {
            if (valor.equals(atual.item)) {
                return atual;
            }

            if (valor < atual.item) {
                atual = atual.esq;
            } else {
                atual = atual.dir;
            }
        }

        return null;
    }

    public int calcProfundidade(Long valor) {
        No atual = root;
        int profundidade = 0;

        while (atual != null) {
            if (valor.equals(atual.item)) {
                return profundidade;
            }

            if (valor < atual.item) {
                atual = atual.esq;
            } else {
                atual = atual.dir;
            }

            profundidade++;
        }

        return -1;
    }

    public int calcAltura(No no) {
        if (no == null) return -1;

        int alturaEsq = calcAltura(no.esq);
        int alturaDir = calcAltura(no.dir);

        return 1 + Math.max(alturaEsq, alturaDir);
    }

    public int contarNos(No no) {
        if (no == null) return 0;
        return 1 + contarNos(no.esq) + contarNos(no.dir);
    }

    private boolean isCheia(No no) {
        if (no == null) return true;

        int altura = calcAltura(no);
        return isCheia(no, 0, altura);
    }

    private boolean isCheia(No no, int nivel, int altura) {
        if (no == null) return true;

        if (no.esq == null && no.dir == null) {
            return nivel == altura;
        }

        if (no.esq == null || no.dir == null) {
            return false;
        }

        return isCheia(no.esq, nivel + 1, altura) && isCheia(no.dir, nivel + 1, altura);
    }

    private boolean isCompleta(No no) {
        if (no == null) return true;

        Queue<No> fila = new LinkedList<>();
        fila.add(no);
        boolean encontrouEspacoVazio = false;

        while (!fila.isEmpty()) {
            No atual = fila.poll();

            if (atual.esq != null) {
                if (encontrouEspacoVazio) return false;
                fila.add(atual.esq);
            } else {
                encontrouEspacoVazio = true;
            }

            if (atual.dir != null) {
                if (encontrouEspacoVazio) return false;
                fila.add(atual.dir);
            } else {
                encontrouEspacoVazio = true;
            }
        }

        return true;
    }

    public String obterTipoArvore() {
        if (root == null) return "Arvore vazia";

        if (isCheia(root)) return "Cheia";
        if (isCompleta(root)) return "Completa";
        return "Incompleta";
    }

    public void limpar() {
        root = null;
    }

    public void inverterSubarvores() {
        inverterSubarvores(root);
    }

    private void inverterSubarvores(No no) {
        if (no == null) {
            return;
        }

        No temp = no.esq;
        no.esq = no.dir;
        no.dir = temp;

        inverterSubarvores(no.esq);
        inverterSubarvores(no.dir);
    }

    public void imprimirArvore() {
        System.out.println("Caminho LNR: " + caminhoLNR(root));
        System.out.println("Caminho NLR: " + caminhoNLR(root));
        System.out.println("Caminho LRN: " + caminhoLRN(root));
    }

    public void carregarParenteses(String conteudo) {
        conteudo = conteudo.trim();
        if (conteudo.isEmpty() || conteudo.equals("()")) {
            root = null;
            return;
        }
        root = new ParserParenteses(conteudo).parse();
    }

    public String gerarParenteses() {
        return gerarParenteses(root);
    }

    private String gerarParenteses(No no) {
        if (no == null) {
            return "()";
        }

        String cor = (no.cor == null || no.cor == No.Cor.PRETO) ? "B" : "R";
        return "("
                + no.item + " " + cor + " "
                + gerarParenteses(no.esq) + " "
                + gerarParenteses(no.dir)
                + ")";
    }

    private static class ParserParenteses {
        private final String conteudo;
        private int i;

        private ParserParenteses(String conteudo) {
            this.conteudo = conteudo;
        }

        private No parse() {
            i = 0;
            No raiz = parseNo(null);
            return raiz;
        }

        private No parseNo(No pai) {
            pularEspacos();
            if (i >= conteudo.length()) {
                return null;
            }

            if (conteudo.charAt(i) != '(') {
                throw new IllegalArgumentException("Formato inválido: esperado '(' na posição " + i);
            }
            i++;

            pularEspacos();
            if (i < conteudo.length() && conteudo.charAt(i) == ')') {
                i++;
                return null;
            }

            long valor = lerLong();
            No no = new No();
            no.item = valor;
            no.pai = pai;
            no.cor = No.Cor.PRETO;

            pularEspacos();
            if (i < conteudo.length()) {
                char c = conteudo.charAt(i);
                if ((c == 'R' || c == 'B') && (i + 1 >= conteudo.length() || isSeparador(conteudo.charAt(i + 1)))) {
                    i++;
                    no.cor = (c == 'B') ? No.Cor.PRETO : No.Cor.VERMELHO;
                }
            }

            no.esq = parseNo(no);
            no.dir = parseNo(no);

            pularEspacos();
            if (i >= conteudo.length() || conteudo.charAt(i) != ')') {
                throw new IllegalArgumentException("Formato inválido: esperado ')' na posição " + i);
            }
            i++;
            return no;
        }

        private boolean isSeparador(char c) {
            return c == ' ' || c == '(' || c == ')' || c == '\n' || c == '\r' || c == '\t';
        }

        private void pularEspacos() {
            while (i < conteudo.length()) {
                char c = conteudo.charAt(i);
                if (c == ' ' || c == '\n' || c == '\r' || c == '\t') {
                    i++;
                } else {
                    break;
                }
            }
        }

        private long lerLong() {
            pularEspacos();
            if (i >= conteudo.length()) {
                throw new IllegalArgumentException("Formato inválido: esperado número na posição " + i);
            }

            int inicio = i;
            if (conteudo.charAt(i) == '-') {
                i++;
            }

            boolean leuDigito = false;
            while (i < conteudo.length()) {
                char c = conteudo.charAt(i);
                if (c >= '0' && c <= '9') {
                    leuDigito = true;
                    i++;
                } else {
                    break;
                }
            }

            if (!leuDigito) {
                throw new IllegalArgumentException("Formato inválido: número inválido na posição " + inicio);
            }

            return Long.parseLong(conteudo.substring(inicio, i));
        }
    }

    public Tree copiar() {
        Tree nova = new Tree();
        nova.root = copiar(this.root);
        return nova;
    }

    private No copiarNo(No no) {
        if (no == null) return null;

        No novo = new No();
        novo.item = no.item;
        novo.esq = copiarNo(no.esq);
        novo.dir = copiarNo(no.dir);

        return novo;
    }

    public int altura(No no) {
        return (no == null) ? 0 : no.altura;
    }

    public int fatorBalanceamento(No no) {
        return (no == null) ? 0 : altura(no.esq) - altura(no.dir);
    }

    public int max(int a, int b) {
        return Math.max(a, b);
    }

    public No rotacaoSimplesDireita(No y) {
        No x = y.esq;
        No T2 = x.dir;

        x.dir = y;
        y.esq = T2;

        y.altura = max(altura(y.esq), altura(y.dir)) + 1;
        x.altura = max(altura(x.esq), altura(x.dir)) + 1;

        return x;
    }

    public No rotacaoSimplesEsquerda(No x) {
        No y = x.dir;
        No T2 = y.esq;

        y.esq = x;
        x.dir = T2;

        x.altura = max(altura(x.esq), altura(x.dir)) + 1;
        y.altura = max(altura(y.esq), altura(y.dir)) + 1;

        return y;
    }

    public No rotacaoDuplaParaDireita(No no) {
        no.esq = rotacaoSimplesEsquerda(no.esq);
        return rotacaoSimplesDireita(no);
    }

    public No rotacaoDuplaParaEsquerda(No no) {
        no.dir = rotacaoSimplesDireita(no.dir);
        return rotacaoSimplesEsquerda(no);
    }

    public No inserirAVL(No no, Long valor) {
        if (no == null) {
            No novo = new No();
            novo.item = valor;
            novo.altura = 1;
            return novo;
        }

        if (valor < no.item)
            no.esq = inserirAVL(no.esq, valor);
        else if (valor > no.item)
            no.dir = inserirAVL(no.dir, valor);
        else
            return no;

        no.altura = 1 + max(altura(no.esq), altura(no.dir));

        int fb = fatorBalanceamento(no);


        if (fb > 1 && valor < no.esq.item)
            return rotacaoSimplesDireita(no);


        if (fb < -1 && valor > no.dir.item)
            return rotacaoSimplesEsquerda(no);


        if (fb > 1 && valor > no.esq.item)
            return rotacaoDuplaParaDireita(no);


        if (fb < -1 && valor < no.dir.item)
            return rotacaoDuplaParaEsquerda(no);

        return no;
    }

    public No copiar(No no) {
        return copiar(no, null);
    }

    public No copiar(No no, No pai) {
        if (no == null) return null;

        No novo = new No();
        novo.item = no.item;
        novo.altura = no.altura;
        novo.cor = no.cor;
        novo.pai = pai;

        novo.esq = copiar(no.esq, novo);
        novo.dir = copiar(no.dir, novo);

        return novo;
    }

    // Métodos de rotações que serão usados para a árvore Red-Black
    public void rotacaoSimplesEsquerdaRB (No x) {
        No y = x.dir;
        No t2 = y.esq;

        y.esq = x;
        x.dir = t2;

        if (t2 != null) {
            t2.pai = x;
        }

        y.pai = x.pai;

        if (x.pai == null) {
            root = y;
        } else if (x == x.pai.esq) {
            x.pai.esq = y;
        } else {
            x.pai.dir = y;
        }

        x.pai = y;

    }

    public void rotacaoSimplesDireitaRB(No y) {
        No x = y.esq;
        No t2 = x.dir;

        x.dir = y;
        y.esq = t2;

        if (t2 != null) {
            t2.pai = y;
        }

        x.pai = y.pai;

        if (y.pai == null) {
            root = x;
        } else if (y == y.pai.esq) {
            y.pai.esq = x;
        } else {
            y.pai.dir = x;
        }

        y.pai = x;
    }

}
