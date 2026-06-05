package org.example;

public class RedBlackService {

    private final Tree arvore;

    public RedBlackService(Tree arvore) {
        this.arvore = arvore;
    }

    public void inserir(Long valor) {
        No novo = new No(valor);

        if (arvore.root == null) {
            novo.cor = No.Cor.PRETO;
            arvore.root = novo;
            return;
        }

        inserirBST(novo);
        arvore.root.cor = No.Cor.PRETO;
    }

    private void inserirBST(No novo) {
        No atual = arvore.root;
        No pai = null;

        while (atual != null) {
            pai = atual;

            if (novo.item < atual.item) {
                atual = atual.esq;
            } else {
                atual = atual.dir;
            }
        }

        novo.pai = pai;

        if (novo.item < pai.item) {
            pai.esq = novo;
        } else {
            pai.dir = novo;
        }

        corrigirInsercao(novo);
    }

    private void corrigirInsercao(No no) {
        while (no != arvore.root && no.pai != null && no.pai.cor == No.Cor.VERMELHO) {
            No tio = getTio(no);
            No avo = getAvo(no);

            if (avo == null) {
                break;
            }

            if (tio != null && tio.cor == No.Cor.VERMELHO) {
                trocarCor(no.pai);
                trocarCor(tio);
                trocarCor(avo);

                no = avo;
            } else if (tio == null || tio.cor == No.Cor.PRETO) {
                if (no == no.pai.esq && no.pai == avo.esq) {
                    No pai = no.pai;

                    arvore.rotacaoSimplesDireitaRB(avo);
                    trocarCor(pai);
                    trocarCor(avo);

                    break;
                } else if (no == no.pai.dir && no.pai == avo.dir) {
                    No pai = no.pai;

                    arvore.rotacaoSimplesEsquerdaRB(avo);
                    trocarCor(pai);
                    trocarCor(avo);

                    break;
                } else if (no == no.pai.esq && no.pai == avo.dir) {
                    arvore.rotacaoSimplesDireitaRB(no.pai);
                    arvore.rotacaoSimplesEsquerdaRB(avo);
                    trocarCor(no);
                    trocarCor(avo);

                    break;
                } else if (no == no.pai.dir && no.pai == avo.esq) {
                    arvore.rotacaoSimplesEsquerdaRB(no.pai);
                    arvore.rotacaoSimplesDireitaRB(avo);
                    trocarCor(no);
                    trocarCor(avo);

                    break;
                }

            }
        }
    }

    private No getAvo(No no) {
        if (no.pai != null && no.pai.pai != null) {
            return no.pai.pai;
        }

        return null;
    }

    private No getTio(No no) {
        No avo = getAvo(no);

        if (avo != null) {
            if (avo.dir == no.pai) {
                return avo.esq;
            } else {
                return avo.dir;
            }

        }

        return null;
    }

    private void trocarCor(No no) {
        if (no.cor == No.Cor.VERMELHO) {
            no.cor = No.Cor.PRETO;
        } else {
            no.cor = No.Cor.VERMELHO;
        }
    }

}
