package siga;

import java.util.ArrayList;
import java.util.List;

/**
 * Simula o banco de dados (faz o papel do driver), guardando os alunos em uma
 * lista estática e só imprimindo o SQL na tela.
 *
 * <p>Nada é gravado em disco e o SQL não é interpretado, servindo somente para
 * mostrar qual comando seria executado. Como a lista é estática, ela é
 * compartilhada pelo programa inteiro e só é esvaziada quando ele termina.</p>
 */
public class BancoSimulado {

    private static final List<Aluno> ALUNOS = new ArrayList<>();

    /**
     * Simula a execução de um comando de escrita ({@code INSERT},
     * {@code UPDATE} ou {@code DELETE}).
     *
     * <p>Atenção: qualquer que seja o comando, o efeito é sempre o de um
     * {@code INSERT}, visto que o SQL só é impresso e uma cópia do aluno é
     * acrescentada no fim da lista.</p>
     *
     * @param sql   comando que seria executado; só aparece na tela com o
     *              prefixo {@code "[SQL] "}
     * @param aluno aluno cujos dados são copiados para a lista; não pode ser
     *              nulo
     * @throws NullPointerException se {@code aluno} for nulo
     */
    public static void executar(String sql, Aluno aluno) {
        System.out.println("[SQL] " + sql);
        ALUNOS.add(new Aluno(aluno.getNome(), aluno.getMatricula(), aluno.getMedia()));
    }

    /**
     * Simula a execução de uma consulta, devolvendo as linhas gravadas.
     *
     * @param sql consulta que seria executada; só aparece na tela com o prefixo
     *            {@code "[SQL] "}, logo nenhum filtro dela é aplicado
     * @return cópia de todos os alunos gravados, na ordem de inserção; alterar
     *         essa lista não altera o banco
     */
    public static List<Aluno> consultar(String sql) {
        System.out.println("[SQL] " + sql);
        return new ArrayList<>(ALUNOS);
    }
}
