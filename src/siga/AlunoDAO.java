package siga;

import java.util.List;

/**
 * Contrato de acesso aos dados dos alunos, escrito somente com o vocabulário do
 * domínio (aluno e matrícula), sem nenhuma menção a tabela, coluna ou SQL.
 *
 * <p>Referente ao uso, o {@link ServicoMatricula} depende apenas desta
 * interface, logo trocar o meio de persistência consiste em criar outra
 * implementação e passar ela pelo construtor do serviço, sem alterar a regra de
 * negócio (veja o ADR 0001). Hoje existem duas implementações:
 * {@link AlunoDAOBanco} (SQL sobre o {@link BancoSimulado}) e
 * {@link AlunoDAOMemoria} (um {@code Map} em memória).</p>
 *
 * <p>Algo importante a se notar: a interface não valida nada, visto que a
 * validação da média é responsabilidade do {@link ServicoMatricula}; ou seja,
 * quem chamar o DAO diretamente consegue gravar um aluno com média inválida.</p>
 */
public interface AlunoDAO {

    /**
     * Guarda um aluno novo.
     *
     * <p>O contrato não define o que acontece quando já existe um aluno com a
     * mesma matrícula, sendo que cada implementação trata isso de um jeito: a
     * {@link AlunoDAOMemoria} substitui o anterior e a {@link AlunoDAOBanco}
     * grava um registro a mais (duplicado).</p>
     *
     * @param aluno aluno já validado pelo serviço; não pode ser nulo, pois as
     *              implementações leem os dados dele sem conferir
     */
    void inserir(Aluno aluno);

    /**
     * Procura o aluno pela matrícula.
     *
     * @param matricula código da matrícula exatamente como foi gravado (ex.:
     *                  {@code "2026001"}), comparado sem ignorar espaços nem
     *                  maiúsculas
     * @return o aluno com essa matrícula, ou {@code null} quando não existe
     *         nenhum; a {@link AlunoDAOBanco} ainda não segue essa regra, visto
     *         que a busca dela é só um esboço
     */
    Aluno buscarPorMatricula(String matricula);

    /**
     * Lista todos os alunos guardados.
     *
     * @return uma lista nova a cada chamada (alterar ela não altera o que está
     *         guardado); vazia quando não há nenhum aluno, nunca {@code null}.
     *         A ordem dos alunos não faz parte do contrato
     */
    List<Aluno> listarTodos();

    /**
     * Substitui os dados do aluno que tem a mesma matrícula.
     *
     * @param aluno aluno com os dados novos; a matrícula dele é o que identifica
     *              qual registro será substituído, logo não pode ser nulo
     */
    void atualizar(Aluno aluno);

    /**
     * Remove o aluno com a matrícula informada.
     *
     * @param matricula código da matrícula a remover; quando não existe nenhum
     *                  aluno com ela, nada acontece e nenhuma exceção é lançada
     */
    void remover(String matricula);
}
