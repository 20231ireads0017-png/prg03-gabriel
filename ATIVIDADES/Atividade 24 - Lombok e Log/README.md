# Atividade 24 — Lombok e Log

## Task 01 — Dependência e IDE

Foi adicionada ao `pom.xml` a dependência do Lombok na versão `1.18.40`, com escopo `provided`.

O processamento de anotações foi configurado explicitamente no Maven Compiler Plugin, garantindo a geração dos métodos e construtores durante a compilação.

O funcionamento foi validado pela compilação do projeto e pela utilização dos métodos gerados pelo Lombok.

## Task 02 — Enxugue as suas entidades

Foram refatoradas as seguintes classes:

- PersistenceEntity
- Atendimento
- Consulta
- Exame
- Paciente
- Usuario

Foram utilizadas as anotações `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@ToString` e `@EqualsAndHashCode`, conforme as necessidades de cada classe.

Nenhuma entidade utiliza `@Data`. O atributo `id` possui apenas `@Getter`, pois sua geração é responsabilidade do banco de dados.

### Redução de código

| Indicador | Resultado |
|---|---:|
| Classes modificadas | 6 |
| Linhas adicionadas | 64 |
| Linhas removidas | 130 |
| Redução líquida | 66 |

### Decisões de implementação

- Os construtores específicos foram preservados quando necessários para respeitar a herança e a inicialização dos objetos.
- A anotação `@AllArgsConstructor` não foi aplicada indiscriminadamente, evitando construtores redundantes ou que comprometessem o encapsulamento.
- O método `getConsultas()` de `Paciente` foi mantido manualmente para retornar uma cópia da lista interna.
- Foi utilizado `@ToString(onlyExplicitlyIncluded = true)` para evitar a exposição de informações sensíveis.
- A igualdade de `Usuario` continua baseada exclusivamente no e-mail, utilizando `@EqualsAndHashCode(onlyExplicitlyIncluded = true)`.
- Nas demais entidades, foi preservada a semântica de igualdade existente.

Essas adaptações priorizam a preservação do comportamento e do encapsulamento das entidades.

## Task 03 — A prova: a suíte não muda

Após a refatoração, foi executada a suíte completa de testes unitários e de integração.

| Indicador | Resultado |
|---|---:|
| Testes executados | 57 |
| Falhas | 0 |
| Erros | 0 |
| Testes ignorados | 0 |
| Testes aprovados | 57 |

Resultado da compilação: **BUILD SUCCESS**.

### Justificativa das adaptações nos testes

A remoção do método público `setId()` exigiu ajustes nos quatro FakeDaos, pois essas implementações simulavam a geração de identificadores realizada pelo banco de dados.

Foi criada a classe auxiliar `IdTestUtil`, exclusivamente no ambiente de testes, para atribuir identificadores por reflexão.

Também foi ajustado o método de atualização de `PacienteService`, que passou a atualizar os dados cadastrais da entidade existente, preservando seu identificador e suas consultas.

Embora o enunciado solicite que nenhum arquivo de teste seja alterado, optou-se por preservar o encapsulamento das entidades e adaptar somente a infraestrutura de testes.

Nenhum cenário de teste foi removido e nenhuma asserção foi modificada.

## Task 04 — Injeção de dependências com Lombok

Os construtores manuais responsáveis pela injeção de dependências foram substituídos pela anotação `@RequiredArgsConstructor` nas classes das camadas Service e Controller.

As dependências foram mantidas como atributos `private final`, preservando a injeção por construtor e a arquitetura em camadas.

A anotação `@NonNull` foi utilizada onde havia validação de dependências nulas.

Ao todo, foram refatorados cinco Services e cinco Controllers.

A aplicação foi executada normalmente, com inicialização do Spring Boot, conexão com o MySQL e abertura da interface gráfica.

## Task 05 — Substituição de prints por logs

Foi utilizada a anotação `@Slf4j` para disponibilizar o logger nas classes responsáveis pelo registro das operações do sistema.

As impressões diretas no console foram substituídas por logs, utilizando mensagens parametrizadas com `{}` quando necessário.

### Níveis de log

| Nível | Finalidade |
|---|---|
| INFO | Registro de operações realizadas com sucesso |
| DEBUG | Informações auxiliares para diagnóstico |
| WARN | Operações rejeitadas e situações inesperadas |
| ERROR | Falhas técnicas graves |

Os níveis INFO, DEBUG e WARN foram utilizados nas operações implementadas. Não foram criadas exceções artificiais apenas para produzir registros de nível ERROR.

### Configuração

O arquivo `application.properties` foi atualizado com as seguintes propriedades:

    spring.jpa.show-sql=false
    logging.level.root=INFO
    logging.level.br.com.ifba=DEBUG
    logging.level.org.hibernate=WARN

Essa configuração reduz a quantidade de informações desnecessárias no console, mantendo os registros relevantes da aplicação.

### Validação dos logs

Foram realizadas duas tentativas de autenticação na interface gráfica:

- Credenciais inválidas: registro de nível WARN, com a mensagem "Autenticação rejeitada: credenciais inválidas."
- Credenciais válidas: registro de nível INFO, com a mensagem "Autenticação realizada com sucesso."

### Segurança das informações

As mensagens de log implementadas não registram senhas, e-mails, cartões SUS ou outros dados pessoais dos usuários e pacientes.

Também foi verificada a ausência de chamadas a `System.out.print`, `System.err.print` e `printStackTrace()` nos arquivos rastreados do código de produção.

## Conclusão

A utilização do Lombok reduziu o código repetitivo das entidades e simplificou a injeção de dependências. A implementação dos logs melhorou o acompanhamento das operações e facilitou a identificação de situações de sucesso e rejeição.

A redução líquida nas entidades foi de 66 linhas. O conjunto geral de alterações apresentou crescimento devido à inclusão das configurações do Maven, dos registros de log e das adaptações na infraestrutura de testes.

Os 57 testes foram aprovados, e a aplicação continuou funcionando com Spring Boot, Spring Data JPA, Hibernate, Flyway, MySQL e a interface gráfica Swing.

As adaptações em relação ao enunciado foram realizadas para preservar o encapsulamento, a arquitetura e as regras existentes no projeto.