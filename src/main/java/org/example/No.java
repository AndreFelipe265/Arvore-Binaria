package org.example;

public class No {
    public long item;
    public No dir;
    public No esq;
    public int altura;
    public Cor cor;
    public No pai;

    public No() {
        altura = 1;
        cor = Cor.VERMELHO;
    }

    public No(long valor) {
        item = valor;
        altura = 1;
        cor = Cor.VERMELHO;
    }

    public enum Cor {
        VERMELHO,
        PRETO
    }

    public No getEsquerda() {
        return esq;
    }

    public No getDireita() {
        return dir;
    }

}
