package siga;

import java.util.List;

/**
 * Regra de negócio da matrícula: valida a média do aluno antes de guardar e
 * monta o relatório da turma.
 *
 * <p>Referente à versão inicial (descrita em {@code atividade.md} e
 * {@code analise.md}), esta classe montava e executava o SQL ela mesma e
 * dependia direto do {@link BancoSimulado}. Hoje ela não tem mais nenhum SQL e
 * só conhece a interface {@link AlunoDAO}, que chega pelo construtor; logo a
 * mesma regra funciona com o banco ou com a memória sem alterar uma linha daqui
 * (veja os ADRs 0001 e 0002).</p>
 */
public class ServicoMatricula {

    private final AlunoDAO dao;

    /**
     * Cria o serviço usando o DAO informado para guardar e listar os alunos.
     *
     * @param dao implementação de {@link AlunoDAO} escolhida por quem cria o
     *            serviço (no projeto, o {@link Main}); o construtor não confere
     *            se é nulo, então passar {@code null} só vai dar erro na
     *            primeira chamada de {@link #matricular(Aluno)} ou
     *            {@link #gerarRelatorio()}
     */
    public ServicoMatricula(AlunoDAO dao) {
        this.dao = dao;
    }

    /**
     * Valida a média do aluno e, se ela estiver certa, guarda o aluno pelo DAO.
     *
     * <p>A média aceita vai de {@code 0} a {@code 10}, com os dois extremos
     * inclusos; ou seja, {@code 0.0} e {@code 10.0} são válidos e {@code -0.1}
     * ou {@code 10.1} não são. Quando a média é recusada o DAO não é chamado,
     * logo nada é guardado. Não existe controle de matrícula repetida, então
     * chamar duas vezes com o mesmo aluno chama o {@link AlunoDAO#inserir(Aluno)}
     * duas vezes.</p>
     *
     * <p>Algo interessante a se notar é que uma média {@code NaN} passa pela
     * validação, visto que qualquer comparação com {@code NaN} dá
     * {@code false}; logo ela é guardada normalmente.</p>
     *
     * @param aluno aluno a matricular; não pode ser nulo
     * @throws IllegalArgumentException se a média for menor que {@code 0} ou
     *                                  maior que {@code 10}, com a mensagem
     *                                  {@code "Média inválida: "} seguida do valor
     * @throws NullPointerException     se {@code aluno} for nulo
     */
    public void matricular(Aluno aluno) {
        // --- regra de negócio (é o que esta classe deveria fazer) ---
        if (aluno.getMedia() < 0 || aluno.getMedia() > 10) {
            throw new IllegalArgumentException("Média inválida: " + aluno.getMedia());
        }

        this.dao.inserir(aluno);
    }

    /**
     * Imprime na tela o relatório com todos os alunos que o DAO devolve.
     *
     * <p>Primeiro imprime o cabeçalho {@code "=== Relatório de Alunos ==="} e
     * depois uma linha por aluno no formato do {@link Aluno#toString()}, na
     * ordem em que o {@link AlunoDAO#listarTodos()} devolveu. Sem nenhum aluno
     * guardado, sai somente o cabeçalho. O relatório não é devolvido como texto,
     * visto que ele vai direto para o {@code System.out}.</p>
     */
    public void gerarRelatorio() {
        // Duplicação: o mesmo acesso a dados aparece aqui de novo.
        List<Aluno> alunos = this.dao.listarTodos();

        System.out.println("=== Relatório de Alunos ===");
        for (Aluno aluno : alunos) {
            System.out.println(aluno);
        }
    }
}
