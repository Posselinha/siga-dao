# SIGA — Atividade de Persistência e padrão DAO

## 1. O que é isto

Projeto na qual eu separei a regra de negócio do acesso aos dados, sendo ele responsável por matricular os alunos (recusando médias fora de 0 a 10) e mostrar um relatório com os alunos matriculados.

## 2. Como eu executo?

Requer **JDK 17 ou superior**. Nada além disso: sem Maven, sem internet.

```bash
javac -encoding UTF-8 -d bin src/siga/*.java
java -cp bin siga.Main
```

Saída esperada:

```
=== SIGA - Atividade de Persistência e DAO (código inicial) ===

[SQL] INSERT INTO aluno (nome, matricula, media) VALUES (?, ?, ?)
[SQL] INSERT INTO aluno (nome, matricula, media) VALUES (?, ?, ?)

[SQL] SELECT nome, matricula, media FROM aluno
=== Relatório de Alunos ===
2026001 - Maria Silva (média 8.5)
2026002 - João Souza (média 6.0)

Regra de negócio funcionou: Média inválida: -1.0
```

Para gerar a documentação navegável:

```bash
javadoc -d docs/api -sourcepath src -encoding UTF-8 siga
```

## 3. Como está organizado?

```
siga-dao/
├── .gitignore                  ignora as pastas geradas (bin/ e docs/api/)
├── README.md                   este documento (explica o projeto e como rodar)
├── atividade.md                enunciado com os problemas propositais e as etapas
├── analise.md                  minha resposta da etapa 1 sobre as violações do código
├── docs/adr/                   registros das duas decisões principais da refatoração
└── src/siga/
    ├── Aluno.java              entidade com os dados do aluno (não foi alvo da refatoração)
    ├── ServicoMatricula.java   regra de negócio; valida a média e monta o relatório
    ├── AlunoDAO.java           interface com as operações do domínio, sem SQL
    ├── AlunoDAOBanco.java      DAO que monta o SQL e usa o banco simulado
    ├── AlunoDAOMemoria.java    DAO que guarda os alunos em um Map, sem banco
    ├── BancoSimulado.java      simula o banco (só imprime o SQL e guarda em uma lista)
    └── Main.java               demonstração que matricula, lista e testa a média inválida
```

O que o `ServicoMatricula` depende hoje, e onde o SQL ficou depois que saiu dele?

```mermaid
classDiagram
    class ServicoMatricula {
        -AlunoDAO dao
        +matricular(Aluno) void
        +gerarRelatorio() void
    }
    class AlunoDAO {
        <<interface>>
        +inserir(Aluno) void
        +buscarPorMatricula(String) Aluno
        +listarTodos() List~Aluno~
        +atualizar(Aluno) void
        +remover(String) void
    }
    Main ..> ServicoMatricula : cria passando o DAO
    Main ..> AlunoDAOBanco : escolhe a implementação
    ServicoMatricula ..> AlunoDAO : recebe pelo construtor
    AlunoDAO <|.. AlunoDAOBanco
    AlunoDAO <|.. AlunoDAOMemoria
    AlunoDAOBanco ..> BancoSimulado : monta e executa o SQL
```

## 4. Quais decisões de projeto foram tomadas?

| Decisão | Por quê | Registro |
|---|---|---|
| Acesso aos dados pela interface `AlunoDAO`, com o SQL só no `AlunoDAOBanco` | o `ServicoMatricula` montava SQL e repetia a mesma busca em dois métodos, logo tinha dois motivos para mudar | [ADR 0001](docs/adr/0001-acesso-a-dados-pela-interface-alunodao.md) |
| `ServicoMatricula` recebe o `AlunoDAO` pelo construtor | assim quem escolhe o banco ou a memória é o `Main`, sem alterar a regra de negócio | [ADR 0002](docs/adr/0002-dao-recebido-pelo-construtor-do-servico.md) |
| Lista do `BancoSimulado` trocada de `List<String>` para `List<Aluno>` | eu precisava que o banco fictício já devolvesse os valores como alunos para o `listarTodos` | commit `9399ba2` |
| `atualizar`, `remover` e `buscarPorMatricula` do `AlunoDAOBanco` deixados como esboço | a interface exige os cinco métodos, mas o serviço só usa `inserir` e `listarTodos` | commit `0afdd08` |

## 5. O que ainda não está pronto?

Honestamente, tem algumas coisas que ficaram de fora de propósito e outras que ficaram pendentes:

- A etapa 5 (demonstrar a troca de implementação) ainda não aparece na execução, visto que o `Main` usa somente o `AlunoDAOBanco`; o `AlunoDAOMemoria` está pronto mas nenhum código cria ele.
- No `AlunoDAOBanco` o `atualizar` e o `remover` não fazem nada e o `buscarPorMatricula` devolve sempre um "Aluno Teste" com média 10, fugindo do contrato da interface (registrado no ADR 0001).
- Não tem persistência real. O `BancoSimulado` só imprime o SQL e guarda em uma lista estática, sendo que qualquer comando passado para o `executar` (até um `UPDATE` ou `DELETE`) acaba acrescentando o aluno na lista.
- Não existe controle de matrícula repetida: no banco simulado ela vira um registro duplicado e na memória substitui o aluno anterior.
- Uma média `NaN` passa pela validação do `matricular`, pois as comparações com `NaN` sempre dão `false`.
- O construtor do `ServicoMatricula` não confere se o DAO é nulo, então o erro só aparece na primeira chamada.

## 6. Sobre os seis avisos do Javadoc

- construtor do `Aluno` (só copia os parâmetros para os atributos)
- `getNome`, `getMatricula` e `getMedia` do `Aluno` (só devolvem o valor)
- classe `Main` e o método `main` (são a demonstração que roda tudo em sequência)
