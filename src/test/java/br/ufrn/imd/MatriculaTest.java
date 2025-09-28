package br.ufrn.imd;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
// import java.math.RoundingMode;

public class MatriculaTest {

    private Discente discente;
    private Docente docente;
    private Disciplina disciplina;
    private Turma turma;

    @BeforeAll
    public static void iniciandoTeste() {
        System.out.println("Iniciando testes...");
    }

    @AfterAll
    public static void finalizandoTeste() {
        System.out.println("Finalizando testes...");
    }

    @BeforeEach
    @DisplayName("Carrega as informações necessárias para realizar os testes de matrícula.")
    public void carregarDiscenteDocenteDisciplinaTurma() {
        discente = new Discente("Chico Science", 20231234);
        docente = new Docente("Gilberto Gil", 1234567);
        disciplina = new Disciplina("Testes de Software I", "IMD0401");
        turma = new Turma(docente, disciplina);
    }


    /**
     *
     * TESTE PARAMETRIZADO DA CONSOLIDAÇÃO PARCIAL
     */

    @ParameterizedTest
    @DisplayName("Teste parametrizado; Consolidação parcial")
    @CsvSource({
            // frequencia, nota1, nota2, nota3, statusFinal
            "100, 7.0, 8.0, 7.5, APR",       // Aprovado direto - média >= 6, sem notas < 4, freq >= 75%
            "80, 6.0, 6.0, 6.0, APR",        // Aprovado no limite - média = 6
            "75, 7.0, 7.0, 7.0, APR",        // Aprovado com freq mínima
            "80, 7.0, 3.5, 8.0, REC",        // Recuperação - tem nota < 4
            "80, 5.0, 5.0, 5.0, REC",        // Recuperação - média < 6
            "80, 3.0, 3.0, 3.0, REC",        // Recuperação - média = 3
            "80, 2.0, 2.0, 2.0, REP",        // Reprovado - média < 3
            "74, 8.0, 8.0, 8.0, REPF",       // Reprovado por faltas
            "60, 7.0, 7.0, 7.0, REPF",       // Reprovado por faltas
            "60, 2.0, 2.0, 2.0, REPMF",      // Reprovado por média e faltas
            "0, 1.0, 1.0, 1.0, REPMF",       // Reprovado por média e faltas (extremo)
            "0, 3.0, 6.0, 10.0, APR",        // Erro proposital
            "74, 10.0, 5.0, 2.0, REC",      // Erro proposital
            "90, 0.0, 10.0, 11.0, APR",     // Erro proposital
            "80, 20.0, -2.0, 10.0, REC"     // Erro proposital
    })
    public void testeConsolidacaoParcialParametrizada(int frequencia, double n1, double n2, double n3, String statusFinal) {

        // Arrange
        Matricula matricula = new Matricula(discente, turma);
        matricula.cadastrarFrequencia(frequencia);
        matricula.cadastrarNota1(BigDecimal.valueOf(n1));
        matricula.cadastrarNota2(BigDecimal.valueOf(n2));
        matricula.cadastrarNota3(BigDecimal.valueOf(n3));

        // Act
        matricula.consolidarParcialmente();

        // Assert
        StatusAprovacao statusRetornado = matricula.getStatus();
        Assertions.assertEquals(StatusAprovacao.valueOf(statusFinal), statusRetornado);
    }


    /**
     *
     * TESTES DE VALIDAÇÃO DE NOTAS
     */

    @Test
    @DisplayName("Deve lançar exceção para nota1 negativa")
    public void testeNota1Negativa() {
        Matricula matricula = new Matricula(discente, turma);

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            matricula.cadastrarNota1(BigDecimal.valueOf(-1));
        }, "Nota deve estar entre 0 e 10");
    }

    @Test
    @DisplayName("Deve lançar exceção para nota1 maior que 10")
    public void testeNota1MaiorQueDez() {
        Matricula matricula = new Matricula(discente, turma);

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            matricula.cadastrarNota1(BigDecimal.valueOf(10.1));
        }, "Nota deve estar entre 0 e 10");
    }

    @Test
    @DisplayName("Deve lançar exceção para nota2 negativa")
    public void testeNota2Negativa() {
        Matricula matricula = new Matricula(discente, turma);

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            matricula.cadastrarNota2(BigDecimal.valueOf(-0.1));
        }, "Nota deve estar entre 0 e 10");
    }

    @Test
    @DisplayName("Deve lançar exceção para nota3 maior que 10")
    public void testeNota3MaiorQueDez() {
        Matricula matricula = new Matricula(discente, turma);

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            matricula.cadastrarNota3(BigDecimal.valueOf(11));
        }, "Nota deve estar entre 0 e 10");
    }

    @Test
    @DisplayName("Deve lançar exceção para nota null")
    public void testeNotaNull() {
        Matricula matricula = new Matricula(discente, turma);

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            matricula.cadastrarNota1(null);
        }, "Nota deve estar entre 0 e 10");
    }


    /**
     *
     * TESTES DE EXCEÇÃO PARA VALIDAÇÃO DE FREQUÊNCIA
     */

    @Test
    @DisplayName("Deve lançar exceção para frequência negativa")
    public void testeFrequenciaNegativa() {
        Matricula matricula = new Matricula(discente, turma);

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            matricula.cadastrarFrequencia(-1);
        }, "Frequência deve estar entre 0 e 100");
    }

    @Test
    @DisplayName("Deve lançar exceção para frequência maior que 100")
    public void testeFrequenciaMaiorQueCem() {
        Matricula matricula = new Matricula(discente, turma);

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            matricula.cadastrarFrequencia(101);
        }, "Frequência deve estar entre 0 e 100");
    }

    @Test
    @DisplayName("Deve lançar exceção para frequência null")
    public void testeFrequenciaNull() {
        Matricula matricula = new Matricula(discente, turma);

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            matricula.cadastrarFrequencia(null);
        }, "Frequência deve estar entre 0 e 100");
    }


    /**
     *
     * TESTES DE EXCEÇÃO DE CONSOLIDAÇÃO
     */

    @Test
    @DisplayName("Deve lançar exceção ao consolidar sem todas as notas")
    public void testeConsolidarSemNotas() {
        Matricula matricula = new Matricula(discente, turma);
        matricula.cadastrarFrequencia(80);
        matricula.cadastrarNota1(BigDecimal.valueOf(7));
        matricula.cadastrarNota2(BigDecimal.valueOf(8));
        // Não cadastrou nota3

        Assertions.assertThrows(IllegalStateException.class, () -> {
            matricula.consolidarParcialmente();
        }, "Todas as notas e frequência devem ser cadastradas antes da consolidação");
    }

    @Test
    @DisplayName("Deve lançar exceção ao consolidar sem frequência")
    public void testeConsolidarSemFrequencia() {
        Matricula matricula = new Matricula(discente, turma);
        matricula.cadastrarNota1(BigDecimal.valueOf(7));
        matricula.cadastrarNota2(BigDecimal.valueOf(8));
        matricula.cadastrarNota3(BigDecimal.valueOf(7));
        // Não cadastrou frequência

        Assertions.assertThrows(IllegalStateException.class, () -> {
            matricula.consolidarParcialmente();
        }, "Todas as notas e frequência devem ser cadastradas antes da consolidação");
    }


    /**
     *
     * TESTES POR STATUS FINAL
     */

    @Test
    @DisplayName("Teste Individual - Status APR (Aprovado)")
    public void testeStatusAprovado() {
        // Arrange
        Matricula matricula = new Matricula(discente, turma);
        matricula.cadastrarFrequencia(85);
        matricula.cadastrarNota1(BigDecimal.valueOf(7.5));
        matricula.cadastrarNota2(BigDecimal.valueOf(8.0));
        matricula.cadastrarNota3(BigDecimal.valueOf(6.5));

        // Act
        matricula.consolidarParcialmente();

        // Assert
        Assertions.assertEquals(StatusAprovacao.APR, matricula.getStatus());
    }

    @Test
    @DisplayName("Teste Individual - Status REC (Em Recuperação)")
    public void testeStatusRecuperacao() {

        // Arrange
        Matricula matricula = new Matricula(discente, turma);
        matricula.cadastrarFrequencia(80);
        matricula.cadastrarNota1(BigDecimal.valueOf(4.0));
        matricula.cadastrarNota2(BigDecimal.valueOf(5.0));
        matricula.cadastrarNota3(BigDecimal.valueOf(4.0));

        // Act
        matricula.consolidarParcialmente();

        // Assert
        Assertions.assertEquals(StatusAprovacao.REC, matricula.getStatus());
    }

    @Test
    @DisplayName("Teste Individual - Status REP (Reprovado por Média)")
    public void testeStatusReprovadoMedia() {

        // Arrange
        Matricula matricula = new Matricula(discente, turma);
        matricula.cadastrarFrequencia(80);
        matricula.cadastrarNota1(BigDecimal.valueOf(2.0));
        matricula.cadastrarNota2(BigDecimal.valueOf(2.5));
        matricula.cadastrarNota3(BigDecimal.valueOf(2.0));

        // Act
        matricula.consolidarParcialmente();

        // Assert
        Assertions.assertEquals(StatusAprovacao.REP, matricula.getStatus());
    }

    @Test
    @DisplayName("Teste Individual - Status REPF (Reprovado por Faltas)")
    public void testeStatusReprovadoFaltas() {

        // Arrange
        Matricula matricula = new Matricula(discente, turma);
        matricula.cadastrarFrequencia(70);
        matricula.cadastrarNota1(BigDecimal.valueOf(8.0));
        matricula.cadastrarNota2(BigDecimal.valueOf(7.5));
        matricula.cadastrarNota3(BigDecimal.valueOf(8.5));

        // Act
        matricula.consolidarParcialmente();

        // Assert
        Assertions.assertEquals(StatusAprovacao.REPF, matricula.getStatus());
    }

    @Test
    @DisplayName("Teste Individual - Status REPMF (Reprovado por Média e Faltas)")
    public void testeStatusReprovadoMediaFaltas() {
        // Arrange
        Matricula matricula = new Matricula(discente, turma);
        matricula.cadastrarFrequencia(50);
        matricula.cadastrarNota1(BigDecimal.valueOf(2.0));
        matricula.cadastrarNota2(BigDecimal.valueOf(1.5));
        matricula.cadastrarNota3(BigDecimal.valueOf(2.5));

        // Act
        matricula.consolidarParcialmente();

        // Assert
        Assertions.assertEquals(StatusAprovacao.REPMF, matricula.getStatus());
    }


    /**
     *
     * TESTES DE CÁLCULO DA MÉDIA PARCIAL
     */

    @ParameterizedTest
    @DisplayName("Teste calcularMediaParcial - valores normais")
    @CsvSource({
            // nota1, nota2, nota3, mediaFinal
            "6.0, 6.0, 6.0, 6.0",    // média exata
            "10.0, 5.0, 5.0, 6.67",  // média com casas decimais
            "7.5, 8.0, 6.5, 7.33",   // média com arredondamento
            "0.0, 10.0, 10.0, 6.67", // extremos
            "-2.0, 3.0, 10.0, 3.0",  // erro proposital
            "20.0, -0.3, 11.0",      // erro proposital
            "10.0, 9.9, 1.0"
    })
    public void testeCalcularMediaParcial(double n1, double n2, double n3, double mediaFinal) {

        // Arrange
        Matricula matricula = new Matricula(discente, turma);
        matricula.cadastrarNota1(BigDecimal.valueOf(n1));
        matricula.cadastrarNota2(BigDecimal.valueOf(n2));
        matricula.cadastrarNota3(BigDecimal.valueOf(n3));

        // Act
        BigDecimal media = matricula.calcularMediaParcial();

        // Assert
        Assertions.assertEquals(
                // BigDecimal.valueOf(mediaFinal).setScale(2, RoundingMode.HALF_UP), media
                BigDecimal.valueOf(mediaFinal).setScale(2), media
        );
    }

    @Test
    @DisplayName("Deve lançar exceção ao calcular média sem todas as notas")
    public void testeCalcularMediaParcialSemNotas() {
        Matricula matricula = new Matricula(discente, turma);
        matricula.cadastrarNota1(BigDecimal.valueOf(7));
        matricula.cadastrarNota2(BigDecimal.valueOf(8));
        // nota3 não cadastrada

        Assertions.assertThrows(IllegalStateException.class, () -> {
            matricula.calcularMediaParcial();
        },  "Todas as notas e frequência devem ser cadastradas antes da consolidação.");
    }

}