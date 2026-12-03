# ADR 0002 — `ServicoMatricula` recebe o `AlunoDAO` pelo construtor

## Contexto

Depois de criar a interface `AlunoDAO` (ADR 0001), ainda faltava decidir quem escolhe qual implementação o `ServicoMatricula` vai usar. Se a própria classe criasse o DAO com `new AlunoDAOBanco()`, ela continuaria presa a uma implementação concreta, fazendo com que trocar para a memória (etapa 5 da atividade) exigisse alterar justamente a regra de negócio que a gente queria deixar intacta.

## Decisão

Eu acrescentei um construtor `ServicoMatricula(AlunoDAO dao)` e guardei o DAO em um atributo `final`, sendo que os métodos `matricular()` e `gerarRelatorio()` passaram a acessar os dados somente por `dao.inserir` e `dao.listarTodos`. Com isso quem escolhe a implementação é o `Main`, que hoje cria o serviço com `new ServicoMatricula(new AlunoDAOBanco())`.

## Consequências

Primeiro, trocar a persistência passou a ser trocar o objeto passado no `Main`, sem alterar uma linha do `ServicoMatricula`. Segundo, como o atributo é `final`, o DAO não muda depois que o serviço foi criado, logo não tem como alguém trocar o DAO no meio do uso.

Quanto ao custo, quem cria o serviço agora precisa saber qual DAO passar. Fora isso, o construtor não confere se o DAO é nulo, então um `null` só vai dar erro na primeira chamada de um dos métodos e não na criação. Algo que também vale notar é que o `Main` ainda usa somente o `AlunoDAOBanco`, ou seja, a troca para o `AlunoDAOMemoria` é possível mas não está demonstrada em execução.

## Alternativa descartada

Eu considerei deixar o `ServicoMatricula` com um construtor sem parâmetro que cria o `AlunoDAOBanco` por padrão e somente um método `setDao()` para trocar quando precisasse. Possivelmente isso deixaria o `Main` mais curto, mas a classe voltaria a conhecer uma implementação concreta (o `new AlunoDAOBanco()` continuaria lá dentro) e o DAO poderia ser trocado no meio do uso, então não resolveria a dependência que a atividade pede para inverter.
