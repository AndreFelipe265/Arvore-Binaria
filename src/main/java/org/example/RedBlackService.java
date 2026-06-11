package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

public class RedBlackService {

    private final Tree arvore;
    private final List<PassoRB> passos;

    public RedBlackService(Tree arvore) {
        this.arvore = arvore;
        this.passos = new ArrayList<>();
    }

    public void inserir(Long valor) {
        inserirComPassos(valor);
    }

    public ResultadoInsercao inserirComPassos(Long valor) {
        passos.clear();
        List<Long> caminho = new ArrayList<>();
        List<No> caminhoNos = new ArrayList<>();

        if (arvore.root == null) {
            No novo = new No(valor);
            novo.cor = No.Cor.PRETO;
            novo.pai = null;
            arvore.root = novo;
            caminho.add(valor);

            String caminhoTexto = formatarCaminho(caminho);
            String posicaoInsercao = "raiz, profundidade 0";
            adicionarPasso(
                    "Inserção como raiz",
                    valor,
                    caminhoTexto,
                    posicaoInsercao,
                    novo,
                    null,
                    null,
                    null,
                    "raiz",
                    "nenhuma",
                    "raiz PRETO"
            );

            return new ResultadoInsercao(passos, criarLinhaHistorico(valor, posicaoInsercao, List.of("raiz PRETO"), novo));
        }

        No atual = arvore.root;
        No pai = null;

        while (atual != null) {
            pai = atual;
            caminhoNos.add(atual);
            caminho.add(atual.item);

            if (valor < atual.item) {
                atual = atual.esq;
            } else {
                atual = atual.dir;
            }
        }

        No novo = new No(valor);
        novo.pai = pai;

        int profundidadeInsercao = caminho.size();
        String posicaoInsercao;
        if (novo.item < pai.item) {
            pai.esq = novo;
            posicaoInsercao = "lado esquerdo, profundidade " + profundidadeInsercao;
        } else {
            pai.dir = novo;
            posicaoInsercao = "lado direito, profundidade " + profundidadeInsercao;
        }

        caminho.add(valor);
        String caminhoTexto = formatarCaminho(caminho);

        adicionarPasso(
                "Inserção BST",
                valor,
                caminhoTexto,
                posicaoInsercao,
                novo,
                pai,
                getAvo(novo),
                getTio(novo),
                "inserido como VERMELHO",
                "nenhuma",
                "nenhuma"
        );

        List<String> operacoes = new ArrayList<>();
        corrigirInsercaoComPassos(novo, valor, caminhoTexto, posicaoInsercao, operacoes);

        if (arvore.root != null && arvore.root.cor != No.Cor.PRETO) {
            arvore.root.cor = No.Cor.PRETO;
            operacoes.add("raiz PRETO");
            adicionarPasso(
                    "Raiz fica preta",
                    valor,
                    caminhoTexto,
                    posicaoInsercao,
                    arvore.root,
                    arvore.root.pai,
                    null,
                    null,
                    "ajuste final",
                    "nenhuma",
                    "raiz PRETO"
            );
        }

        return new ResultadoInsercao(passos, criarLinhaHistorico(valor, posicaoInsercao, operacoes, novo));
    }

    private void corrigirInsercaoComPassos(No no,
                                          Long valorInserido,
                                          String caminho,
                                          String posicaoInsercao,
                                          List<String> operacoes) {
        while (no != arvore.root && no.pai != null && no.pai.cor == No.Cor.VERMELHO) {
            No pai = no.pai;
            No avo = getAvo(no);
            No tio = getTio(no);

            if (avo == null) {
                break;
            }

            if (tio != null && tio.cor == No.Cor.VERMELHO) {
                adicionarPasso(
                        "Caso 1: tio vermelho",
                        valorInserido,
                        caminho,
                        posicaoInsercao,
                        no,
                        pai,
                        avo,
                        tio,
                        "recoloração",
                        "nenhuma",
                        "pai PRETO, tio PRETO, avô VERMELHO"
                );

                pai.cor = No.Cor.PRETO;
                tio.cor = No.Cor.PRETO;
                avo.cor = No.Cor.VERMELHO;
                operacoes.add("recoloriu pai " + pai.item + ", tio " + tio.item + " e avô " + avo.item);

                adicionarPasso(
                        "Recoloração aplicada",
                        valorInserido,
                        caminho,
                        posicaoInsercao,
                        no,
                        pai,
                        avo,
                        tio,
                        "subiu para o avô",
                        "nenhuma",
                        "pai PRETO, tio PRETO, avô VERMELHO"
                );

                no = avo;
            } else if (tio == null || tio.cor == No.Cor.PRETO) {
                if (no == no.pai.esq && no.pai == avo.esq) {
                    String rotacoes = "rotação simples direita em " + avo.item;
                    String recoloracoes = "pai PRETO, avô VERMELHO";
                    adicionarPasso(
                            "Caso 3: linha (LL)",
                            valorInserido,
                            caminho,
                            posicaoInsercao,
                            no,
                            pai,
                            avo,
                            tio,
                            "rotação + recoloração",
                            rotacoes,
                            recoloracoes
                    );

                    arvore.rotacaoSimplesDireitaRB(avo);
                    pai.cor = No.Cor.PRETO;
                    avo.cor = No.Cor.VERMELHO;
                    operacoes.add(rotacoes);
                    operacoes.add("recoloriu " + pai.item + " e " + avo.item);

                    adicionarPasso(
                            "Rotação aplicada",
                            valorInserido,
                            caminho,
                            posicaoInsercao,
                            pai,
                            pai.pai,
                            null,
                            null,
                            "subárvore balanceada",
                            rotacoes,
                            recoloracoes
                    );

                    break;
                } else if (no == no.pai.dir && no.pai == avo.dir) {
                    String rotacoes = "rotação simples esquerda em " + avo.item;
                    String recoloracoes = "pai PRETO, avô VERMELHO";
                    adicionarPasso(
                            "Caso 3: linha (RR)",
                            valorInserido,
                            caminho,
                            posicaoInsercao,
                            no,
                            pai,
                            avo,
                            tio,
                            "rotação + recoloração",
                            rotacoes,
                            recoloracoes
                    );

                    arvore.rotacaoSimplesEsquerdaRB(avo);
                    pai.cor = No.Cor.PRETO;
                    avo.cor = No.Cor.VERMELHO;
                    operacoes.add(rotacoes);
                    operacoes.add("recoloriu " + pai.item + " e " + avo.item);

                    adicionarPasso(
                            "Rotação aplicada",
                            valorInserido,
                            caminho,
                            posicaoInsercao,
                            pai,
                            pai.pai,
                            null,
                            null,
                            "subárvore balanceada",
                            rotacoes,
                            recoloracoes
                    );

                    break;
                } else if (no == no.pai.esq && no.pai == avo.dir) {
                    String rotacao1 = "rotação simples direita em " + pai.item;
                    adicionarPasso(
                            "Caso 2: triângulo (RL)",
                            valorInserido,
                            caminho,
                            posicaoInsercao,
                            no,
                            pai,
                            avo,
                            tio,
                            "preparação",
                            rotacao1,
                            "nenhuma"
                    );

                    arvore.rotacaoSimplesDireitaRB(pai);
                    operacoes.add(rotacao1);

                    String rotacao2 = "rotação simples esquerda em " + avo.item;
                    String recoloracoes = "nó " + no.item + " PRETO, avô " + avo.item + " VERMELHO";
                    adicionarPasso(
                            "Caso 3: linha (RL)",
                            valorInserido,
                            caminho,
                            posicaoInsercao,
                            no,
                            no.pai,
                            avo,
                            tio,
                            "rotação + recoloração",
                            rotacao2,
                            recoloracoes
                    );

                    arvore.rotacaoSimplesEsquerdaRB(avo);
                    no.cor = No.Cor.PRETO;
                    avo.cor = No.Cor.VERMELHO;
                    operacoes.add(rotacao2);
                    operacoes.add("recoloriu " + no.item + " e " + avo.item);

                    adicionarPasso(
                            "Rotação aplicada",
                            valorInserido,
                            caminho,
                            posicaoInsercao,
                            no,
                            no.pai,
                            null,
                            null,
                            "subárvore balanceada",
                            rotacao1 + "; " + rotacao2,
                            recoloracoes
                    );

                    break;
                } else if (no == no.pai.dir && no.pai == avo.esq) {
                    String rotacao1 = "rotação simples esquerda em " + pai.item;
                    adicionarPasso(
                            "Caso 2: triângulo (LR)",
                            valorInserido,
                            caminho,
                            posicaoInsercao,
                            no,
                            pai,
                            avo,
                            tio,
                            "preparação",
                            rotacao1,
                            "nenhuma"
                    );

                    arvore.rotacaoSimplesEsquerdaRB(pai);
                    operacoes.add(rotacao1);

                    String rotacao2 = "rotação simples direita em " + avo.item;
                    String recoloracoes = "nó " + no.item + " PRETO, avô " + avo.item + " VERMELHO";
                    adicionarPasso(
                            "Caso 3: linha (LR)",
                            valorInserido,
                            caminho,
                            posicaoInsercao,
                            no,
                            no.pai,
                            avo,
                            tio,
                            "rotação + recoloração",
                            rotacao2,
                            recoloracoes
                    );

                    arvore.rotacaoSimplesDireitaRB(avo);
                    no.cor = No.Cor.PRETO;
                    avo.cor = No.Cor.VERMELHO;
                    operacoes.add(rotacao2);
                    operacoes.add("recoloriu " + no.item + " e " + avo.item);

                    adicionarPasso(
                            "Rotação aplicada",
                            valorInserido,
                            caminho,
                            posicaoInsercao,
                            no,
                            no.pai,
                            null,
                            null,
                            "subárvore balanceada",
                            rotacao1 + "; " + rotacao2,
                            recoloracoes
                    );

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

    private void adicionarPasso(String titulo,
                                Long valorInserido,
                                String caminho,
                                String posicaoInsercao,
                                No noAtual,
                                No pai,
                                No avo,
                                No tio,
                                String caso,
                                String rotacoes,
                                String recoloracoes) {
        passos.add(new PassoRB(
                arvore.copiar(arvore.root),
                titulo,
                valorInserido,
                caminho,
                posicaoInsercao,
                formatarFamilia(noAtual, pai, avo, tio),
                caso,
                rotacoes,
                recoloracoes,
                formatarCorNo(noAtual)
        ));
    }

    private String formatarCaminho(List<Long> caminho) {
        StringJoiner joiner = new StringJoiner(" -> ");
        for (Long valor : caminho) {
            joiner.add(String.valueOf(valor));
        }
        return joiner.toString();
    }

    private String formatarFamilia(No no, No pai, No avo, No tio) {
        return "Nó: " + formatarNo(no)
                + " | Pai: " + formatarNo(pai)
                + " | Avô: " + formatarNo(avo)
                + " | Tio: " + formatarNo(tio);
    }

    private String formatarNo(No no) {
        if (no == null) {
            return "-";
        }
        return no.item + " (" + (no.cor == No.Cor.PRETO ? "PRETO" : "VERMELHO") + ")";
    }

    private String formatarCorNo(No no) {
        if (no == null) {
            return "-";
        }
        return no.cor == No.Cor.PRETO ? "PRETO" : "VERMELHO";
    }

    private String criarLinhaHistorico(Long valor, String posicaoInsercao, List<String> operacoes, No noInserido) {
        StringBuilder sb = new StringBuilder();
        sb.append("Nó ").append(valor).append(" inserido.\n");
        sb.append("Posição de inserção: ").append(posicaoInsercao).append(".\n");
        
        // Incluir cor do pai e do tio (se existir)
        if (noInserido.pai != null) {
            String corPai = noInserido.pai.cor == No.Cor.PRETO ? "Preto" : "Vermelho";
            sb.append("Cor do pai (").append(noInserido.pai.item).append("): ").append(corPai).append(".\n");
            
            No tio = getTio(noInserido);
            if (tio != null) {
                String corTio = tio.cor == No.Cor.PRETO ? "Preto" : "Vermelho";
                sb.append("Cor do tio (").append(tio.item).append("): ").append(corTio).append(".\n");
            } else {
                sb.append("Tio: não existe (considerado Preto).\n");
            }
        }

        if (operacoes == null || operacoes.isEmpty()) {
            sb.append("\nExplicação: Nenhuma correção necessária, pois o pai é Preto. As propriedades da árvore Rubro-Negra são mantidas.");
            return sb.toString();
        }

        sb.append("\nExplicação das correções:\n");
        for (int i = 0; i < operacoes.size(); i++) {
            String operacao = operacoes.get(i);
            sb.append("- ").append(operacao);
            
            // Adicionar explicação para cada tipo de operação
            if (operacao.contains("recoloriu")) {
                sb.append(" (Recoloração aplicada porque o pai e o tio são Vermelhos, violando a propriedade que não permite dois nós Vermelhos consecutivos).");
            } else if (operacao.contains("rotação")) {
                sb.append(" (Rotação aplicada porque o pai é Vermelho e o tio é Preto, para reestabelecer o balanceamento da árvore).");
            }
            
            if (i < operacoes.size() - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    public static class ResultadoInsercao {
        private final List<PassoRB> passos;
        private final String linhaHistorico;

        private ResultadoInsercao(List<PassoRB> passos, String linhaHistorico) {
            this.passos = new ArrayList<>(passos);
            this.linhaHistorico = linhaHistorico;
        }

        public List<PassoRB> getPassos() {
            return passos;
        }

        public String getLinhaHistorico() {
            return linhaHistorico;
        }
    }

    public static class PassoRB {
        private final No root;
        private final String titulo;
        private final Long valorInserido;
        private final String caminho;
        private final String posicaoInsercao;
        private final String familia;
        private final String caso;
        private final String rotacoes;
        private final String recoloracoes;
        private final String corNoAtual;

        private PassoRB(No root,
                        String titulo,
                        Long valorInserido,
                        String caminho,
                        String posicaoInsercao,
                        String familia,
                        String caso,
                        String rotacoes,
                        String recoloracoes,
                        String corNoAtual) {
            this.root = root;
            this.titulo = titulo;
            this.valorInserido = valorInserido;
            this.caminho = caminho;
            this.posicaoInsercao = posicaoInsercao;
            this.familia = familia;
            this.caso = caso;
            this.rotacoes = rotacoes;
            this.recoloracoes = recoloracoes;
            this.corNoAtual = corNoAtual;
        }

        public No getRoot() {
            return root;
        }

        public String getTitulo() {
            return titulo;
        }

        public Long getValorInserido() {
            return valorInserido;
        }

        public String getCaminho() {
            return caminho;
        }

        public String getPosicaoInsercao() {
            return posicaoInsercao;
        }

        public String getFamilia() {
            return familia;
        }

        public String getCaso() {
            return caso;
        }

        public String getRotacoes() {
            return rotacoes;
        }

        public String getRecoloracoes() {
            return recoloracoes;
        }

        public String getCorNoAtual() {
            return corNoAtual;
        }
    }

}
