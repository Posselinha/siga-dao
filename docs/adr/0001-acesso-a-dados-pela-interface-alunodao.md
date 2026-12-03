# ADR 0001 — Acesso aos dados dos alunos pela interface `AlunoDAO`

## Contexto

Referente à versão inicial, o `ServicoMatricula` montava o SQL e chamava o `BancoSimulado` direto dentro do `matricular()` e do `gerarRelatorio()`, sendo que o mesmo bloco de busca aparecia nos dois métodos. Nisso a classe tinha dois motivos para mudar (a regra acadêmica e a estrutura da tabela), dependia da tecnologia de persistência em vez de uma abstração e, de forma irônica, para testar um simples `if` da média seria preciso ter um banco disponível. Essas violações (SRP, DIP e a duplicação) estão registradas no `analise.md`.

## Decisão

Eu criei a interface `AlunoDAO` com as cinco operações que a atividade pede (`inserir`, `buscarPorMatricula`, `listarTodos`, `atualizar` e `remover`), usando somente o vocabulário do domínio, visto que a ideia é que quem usa a interface não saiba que existe tabela, coluna ou `INSERT` por trás. Depois implementei ela de duas formas:

- `AlunoDAOBanco` (monta o SQL e repassa para o `BancoSimulado`, sendo a única classe que ainda conhece SQL)
- `AlunoDAOMemoria` (guarda os alunos em um `Map<String, Aluno>` com a matrícula como chave)

Para o `AlunoDAOBanco` funcionar eu também troquei a lista do `BancoSimulado` de `List<String>` para `List<Aluno>`, pois precisava que o banco fictício já devolvesse os valores como alunos.

## Consequências

Primeiro, todo o SQL saiu do `ServicoMatricula` e ficou concentrado no `AlunoDAOBanco`, logo uma mudança na tabela mexe em um lugar só e a duplicação da busca deixou de existir. Segundo, com o `AlunoDAOMemoria` a regra da média pode ser testada sem banco nenhum, algo que antes não dava.

Quanto ao custo, são três arquivos a mais e o `AlunoDAOBanco` precisou ter os cinco métodos mesmo usando só dois; infelizmente o `atualizar` e o `remover` dele não fazem nada e o `buscarPorMatricula` devolve sempre um aluno fictício, fugindo do contrato da interface (que diz para devolver `null` quando não encontra). Outra questão é que o contrato não define o que acontece com matrícula repetida, sendo que a versão em memória substitui o aluno e a do banco grava um registro duplicado; creio que isso vale ser definido na interface se o projeto crescer.

## Alternativa descartada

De começo, eu pensei em somente tirar o SQL de dentro dos dois métodos e colocar ele em métodos privados do próprio `ServicoMatricula` (algo como um `buscarAlunos()`). Em tese isso resolveria a duplicação, porém não resolveria o principal, pois a classe continuaria montando SQL e dependendo direto do `BancoSimulado`; ou seja, ainda teria dois motivos para mudar e ainda precisaria do banco para testar a regra.
