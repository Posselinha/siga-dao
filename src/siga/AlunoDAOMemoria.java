package siga;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementação de {@link AlunoDAO} que guarda os alunos em um {@code Map} em
 * memória, usando a matrícula como chave; nada é impresso nem gravado em disco.
 *
 * <p>Ela serve para testar a regra de negócio do {@link ServicoMatricula} sem
 * depender de banco. Cada instância tem o seu próprio {@code Map}, logo os
 * dados somem quando o programa termina e não são compartilhados entre
 * instâncias.</p>
 */
public class AlunoDAOMemoria implements AlunoDAO {

    private final Map<String, Aluno> armazem = new HashMap<>();

    /**
     * Guarda o aluno usando a matrícula como chave.
     *
     * <p>Se já existir um aluno com a mesma matrícula, ele é substituído sem
     * aviso, ou seja, neste DAO {@code inserir} e {@link #atualizar(Aluno)}
     * fazem praticamente a mesma coisa.</p>
     *
     * @param aluno aluno a guardar; não pode ser nulo
     */
    @Override
    public void inserir(Aluno aluno) {
        armazem.put(aluno.getMatricula(), aluno);
    }

    /**
     * Busca o aluno no {@code Map} pela matrícula.
     *
     * @param matricula chave exata usada na inserção
     * @return o aluno guardado, ou {@code null} quando a matrícula não existe
     */
    @Override
    public Aluno buscarPorMatricula(String matricula) {
        return armazem.get(matricula);
    }

    /**
     * Copia os alunos guardados para uma lista nova.
     *
     * @return lista nova, vazia quando não há alunos; a ordem é a do
     *         {@code HashMap}, logo não é garantido que seja a ordem de inserção
     */
    @Override
    public List<Aluno> listarTodos() {
        return new ArrayList<>(armazem.values());
    }

    /**
     * Substitui o aluno que tem a mesma matrícula.
     *
     * <p>Quando a matrícula ainda não existe, o aluno é inserido, visto que o
     * método usa o mesmo {@code put} do {@link #inserir(Aluno)}.</p>
     *
     * @param aluno aluno com os dados novos; não pode ser nulo
     */
    @Override
    public void atualizar(Aluno aluno) {
        armazem.put(aluno.getMatricula(), aluno);
    }

    /**
     * Remove o aluno com a matrícula informada; sem efeito se ela não existir.
     *
     * @param matricula chave do aluno a remover
     */
    @Override
    public void remover(String matricula) {
        armazem.remove(matricula);
    }
}
