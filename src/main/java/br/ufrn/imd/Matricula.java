package br.ufrn.imd;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Matricula {

    private final Discente discente;
    private final Turma turma;
    private BigDecimal nota1;
    private BigDecimal nota2;
    private BigDecimal nota3;
    private BigDecimal notaReposicao;
    private Integer frequencia;
    private StatusAprovacao status;

    public Matricula(Discente discente, Turma turma) {
        this.discente = discente;
        this.turma = turma;
    }

    // GETTERS
    public BigDecimal getNota1() {
        return nota1;
    }

    public BigDecimal getNota2() {
        return nota2;
    }

    public BigDecimal getNota3() {
        return nota3;
    }

    public BigDecimal getNotaReposicao() {
        return notaReposicao;
    }

    public Integer getFrequencia() {
        return frequencia;
    }

    public Discente getDiscente() {
        return discente;
    }

    public Turma getTurma() {
        return turma;
    }

    public StatusAprovacao getStatus() {
        return status;
    }

    public void setStatus(StatusAprovacao status) {
        this.status = status;
    }


    // CADASTRO NOTA1
    public void cadastrarNota1(BigDecimal nota1) {
        if (nota1 == null || nota1.compareTo(BigDecimal.ZERO) < 0 || nota1.compareTo(BigDecimal.TEN) > 0) {
            throw new IllegalArgumentException("Nota deve estar entre 0 e 10.");
        }
        this.nota1 = nota1;
    }

    // CADASTRO NOTA2
    public void cadastrarNota2(BigDecimal nota2) {
        if (nota2 == null || nota2.compareTo(BigDecimal.ZERO) < 0 || nota2.compareTo(BigDecimal.TEN) > 0) {
            throw new IllegalArgumentException("Nota deve estar entre 0 e 10.");
        }
        this.nota2 = nota2;
    }

    // ADASTRO NOTA3
    public void cadastrarNota3(BigDecimal nota3) {
        if (nota3 == null || nota3.compareTo(BigDecimal.ZERO) < 0 || nota3.compareTo(BigDecimal.TEN) > 0) {
            throw new IllegalArgumentException("Nota deve estar entre 0 e 10.");
        }
        this.nota3 = nota3;
    }

    // CADASTRO FREQUÊNCIA
    public void cadastrarFrequencia(Integer frequencia) {
        if (frequencia == null || frequencia < 0 || frequencia > 100) {
            throw new IllegalArgumentException("Frequência deve estar entre 0 e 100.");
        }
        this.frequencia = frequencia;
    }

    // CADASTRO NOTA REPOSIÇÃO
    public void cadastrarNotaReposicao(BigDecimal notaReposicao) {
        if (this.status != StatusAprovacao.REC) {
            throw new IllegalStateException("Só é possível cadastrar nota de reposição para alunos em recuperação.");
        }
        if (notaReposicao == null || notaReposicao.compareTo(BigDecimal.ZERO) < 0 || notaReposicao.compareTo(BigDecimal.TEN) > 0) {
            throw new IllegalArgumentException("Nota de reposição deve estar entre 0 e 10.");
        }
        this.notaReposicao = notaReposicao;
    }

    // CALCULO MEDIA PARCIAL ENTRE AS 3 NOTAS
    public BigDecimal calcularMediaParcial() {
        if (nota1 == null || nota2 == null || nota3 == null) {
            throw new IllegalStateException("Todas as notas devem estar cadastradas para calcular a média parcial.");
        }

        BigDecimal soma = nota1.add(nota2).add(nota3);
        return soma.divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);
    }

    // CONSOLIDAÇÃO PARCIAL
    public void consolidarParcialmente() {

        // VERIFICA AS NOTAS E FREQUENCIA CADASTRADAS
        if (nota1 == null || nota2 == null || nota3 == null || frequencia == null) {
            throw new IllegalStateException("Todas as notas e frequência devem ser cadastradas antes da consolidação.");
        }

        BigDecimal media = calcularMediaParcial();                  // DECLARA A MEDIA
        boolean frequenciaMinima = frequencia >= 75;                // VERIFICA SE A FREQUENCIA É MAIOR/IGUAL A 75%
        boolean temNotaBaixa = temAlgumaNotaInferiorAQuatro();      // VERIFICA SE EXISTE ALGUMA NOTA INFERIOR A 4.0


        // REPROVADO POR MEDIA E FALTA (REPMF)
        if (media.compareTo(BigDecimal.valueOf(3.0)) < 0 && !frequenciaMinima) {
            this.status = StatusAprovacao.REPMF;
        }

        // REPROVADO POR FALTA (REPF)
        else if (!frequenciaMinima) {
            this.status = StatusAprovacao.REPF;
        }

        // REPROVADO (REP)
        else if (media.compareTo(BigDecimal.valueOf(3.0)) < 0) {
            this.status = StatusAprovacao.REP;
        }
        // APROVADO (APR)
        else if (media.compareTo(BigDecimal.valueOf(6.0)) >= 0 && !temNotaBaixa && frequenciaMinima) {
            this.status = StatusAprovacao.APR;
        }
        // RECUPERAÇÃO (REC)
        else if (media.compareTo(BigDecimal.valueOf(3.0)) >= 0 && frequenciaMinima) {
            this.status = StatusAprovacao.REC;
        }
    }

    // VERIFICA SE EXISTE ALGUMA NOVA INFERIOR A 4.0
    private boolean temAlgumaNotaInferiorAQuatro() {
        return nota1.compareTo(BigDecimal.valueOf(4.0)) < 0 ||
                nota2.compareTo(BigDecimal.valueOf(4.0)) < 0 ||
                nota3.compareTo(BigDecimal.valueOf(4.0)) < 0;
    }

    // CONSOLIDAÇÃO FINAL (POS-REPOSIÇÃO)
    public void consolidarDefinitivamente() {
        if (status != StatusAprovacao.REC) {
            throw new IllegalStateException("Consolidação definitiva só é permitida para alunos em recuperação.");
        }

        if (notaReposicao == null) {
            throw new IllegalStateException("Nota de reposição deve ser cadastrada antes da consolidação definitiva.");
        }

        // SUBSTITUI MENOR NOTA PELA REPOSIÇÃO
        substituirMenorNota();

        // RECALCULA A MÉDIA FINAL E VERIFICA A APROVAÇÃO
        BigDecimal mediaFinal = calcularMediaParcial();
        boolean temNotaBaixa = temAlgumaNotaInferiorAQuatro();

        // VERIFICA OS CRITÉRIOS APÓS A NOTA DA REPOSIÇÃO
        if (mediaFinal.compareTo(BigDecimal.valueOf(6.0)) >= 0 && !temNotaBaixa) {
            this.status = StatusAprovacao.APR;
        } else {
            this.status = StatusAprovacao.REP;
        }
    }

    // SUBSTITUI MENOR NOTA PELA REPOSIÇÃO
    private void substituirMenorNota() {
        BigDecimal menor = nota1.min(nota2).min(nota3);

        if (nota1.equals(menor)) {
            nota1 = notaReposicao;
        } else if (nota2.equals(menor)) {
            nota2 = notaReposicao;
        } else {
            nota3 = notaReposicao;
        }
    }

    public boolean podeRealizarReposicao() {
        return this.status == StatusAprovacao.REC;
    }

    public boolean possuiNotaReposicao() {
        return this.notaReposicao != null;
    }
}