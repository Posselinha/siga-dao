package siga;

import java.util.List;

/**
 * Implementação de {@link AlunoDAO} que monta o SQL e repassa ele para o
 * {@link BancoSimulado}, sendo esta a única classe do projeto que conhece SQL.
 *
 * <p>Somente {@link #inserir(Aluno)} e {@link #listarTodos()} estão de fato
 * implementados, visto que são os dois que o {@link ServicoMatricula} usa. Os
 * outros três existem só para cumprir a interface e não seguem o contrato dela
 * (veja cada um).</p>
 */
public class AlunoDAOBanco implements AlunoDAO {

    /**
     * Executa um {@code INSERT} no {@link BancoSimulado}, que imprime o SQL na
     * tela e guarda uma cópia do aluno.
     *
     * <p>Cada chamada grava um registro novo, mesmo com uma matrícula que já
     * existe; ou seja, não há controle de duplicidade.</p>
     *
     * @param aluno aluno a gravar; não pode ser nulo
     */
    @Override
    public void inserir(Aluno aluno) {
        // Aqui — e somente aqui — mora o SQL.
        String sql = "INSERT INTO aluno (nome, matricula, media) VALUES (?, ?, ?)";

        BancoSimulado.executar(sql, aluno);

    }

    /**
     * Executa um {@code SELECT} no {@link BancoSimulado} e devolve o que foi
     * gravado até agora.
     *
     * @return cópia da lista do banco, na ordem em que os alunos foram
     *         inseridos; como o banco é estático, ela inclui o que qualquer
     *         instância desta classe tiver gravado
     */
    @Override
    public List<Aluno> listarTodos() {
        String sql = "SELECT nome, matricula, media FROM aluno";
        List<Aluno> linhas = BancoSimulado.consultar(sql);

        return linhas;
    }

    /**
     * Ainda não implementado: não faz nada e não imprime nenhum SQL.
     *
     * @param matricula ignorada
     */
    @Override
    public void remover(String matricula) {
        // Não será utilizado, apenas adicionando por conta 
        // da interface
    }

    /**
     * Ainda não implementado: não faz nada e não imprime nenhum SQL.
     *
     * @param aluno ignorado
     */
    @Override
    public void atualizar(Aluno aluno) {
        // Não será utilizado, apenas adicionando por conta 
        // da interface
    }

    /**
     * Ainda não implementado de verdade: não consulta o banco e devolve sempre
     * um aluno fictício chamado {@code "Aluno Teste"}, com média {@code 10} e a
     * matrícula que foi pedida.
     *
     * <p>Atenção: isso foge do contrato de {@link AlunoDAO}, visto que nunca
     * devolve {@code null}, mesmo para uma matrícula que não foi gravada.</p>
     *
     * @param matricula matrícula que é copiada para o aluno fictício
     * @return um aluno novo a cada chamada, nunca {@code null}
     */
    @Override
    public Aluno buscarPorMatricula(String matricula) {
        // Não será utilizado, apenas adicionando por conta 
        // da interface
        return new Aluno("Aluno Teste", matricula, 10);
    }

    // demais operações...
}
