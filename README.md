# Gerenciador de Pedidos

Aplicação para registrar e acompanhar pedidos em restaurantes, bares e lanchonetes.
O garçom registra o pedido de uma mesa com um ou mais produtos do cardápio, e o pedido aparece no mural
com o status **Pendente**. O status pode ser alterado para **Em produção**, **Pronto** e **Retirado**.
Pedidos retirados ou cancelados saem do mural e ficam disponíveis na consulta.

## Tecnologias

Java 21, Spring Boot 3.4.5, Spring Web, Spring Data JPA, Bean Validation, Thymeleaf, H2, Lombok,
JUnit 5, Mockito e GitHub Actions.

## Como executar (VSCode)

1. Instale o JDK 21.
2. No VSCode, instale as extensões **Extension Pack for Java** e **Spring Boot Extension Pack**.
3. Abra a pasta do projeto e aguarde o VSCode carregar as dependências do Maven.
4. Abra `PedidosApplication.java` e clique em **Run**.

Ou pelo terminal, com Maven instalado:

```bash
mvn spring-boot:run
```

Para rodar os testes: aba **Testing** do VSCode ou `mvn test`.

## Telas

- Mural de pedidos e consulta: http://localhost:8080/pedidos
- Novo pedido: http://localhost:8080/pedidos/novo

O mural é atualizado automaticamente a cada 10 segundos.

## Banco de dados

H2 em memória (os dados são apagados ao encerrar a aplicação). Os produtos são cadastrados
automaticamente ao iniciar.

Console: http://localhost:8080/h2-console
JDBC URL: `jdbc:h2:mem:pedidosdb` | usuário: `sa` | senha: vazia

## Modelagem

- **Produto**: id, nome
- **Pedido**: id, mesa, status, dataHora, itens
- **ItemPedido**: id, pedido, produto, descrição, quantidade
- **StatusPedido**: PENDENTE, EM_PRODUCAO, PRONTO, RETIRADO, CANCELADO

Relacionamentos:

- Pedido 1:N ItemPedido (`@OneToMany(mappedBy = "pedido")` em Pedido e `@ManyToOne` em ItemPedido)
- ItemPedido N:1 Produto (`@ManyToOne` em ItemPedido)

## API REST

| Método | Endpoint | Descrição | Status |
|---|---|---|---|
| GET | /api/produtos | Lista os produtos | 200 |
| GET | /api/pedidos | Lista os pedidos do mural | 200 |
| GET | /api/pedidos/{id} | Busca um pedido | 200 / 404 |
| GET | /api/pedidos/historico?status=&mesa=&data= | Consulta retirados e cancelados | 200 |
| POST | /api/pedidos | Cria um pedido | 201 / 400 / 404 |
| PATCH | /api/pedidos/{id}/status | Altera o status | 200 / 400 / 404 / 409 |
| DELETE | /api/pedidos/{id} | Cancela o pedido | 204 / 404 / 409 |

### Exemplos

POST `/api/pedidos`

```json
{
  "mesa": 5,
  "itens": [
    { "produtoId": 1, "descricao": "Sem cebola", "quantidade": 2 },
    { "produtoId": 6, "quantidade": 2 }
  ]
}
```

PATCH `/api/pedidos/1/status`

```json
{
  "status": "EM_PRODUCAO"
}
```

GET `/api/pedidos/historico?status=RETIRADO&mesa=5&data=2026-11-27`

Resposta de erro de validação (400):

```json
{
  "status": 400,
  "detail": "Entrada inválida",
  "campos": {
    "itens[0].quantidade": "A quantidade deve ser maior que zero"
  }
}
```

## Regras de negócio

- Todo pedido é criado com status Pendente e com a data/hora do registro.
- Mesa é obrigatória e maior que zero; o pedido precisa ter pelo menos um item.
- Em cada item, produto e quantidade são obrigatórios; quantidade deve ser maior que zero.
- O status é do pedido inteiro (todos os itens da mesa mudam juntos).
- O status pode avançar, pular etapas ou voltar.
- Pedidos retirados ou cancelados não podem mais ser alterados (409).
- Cancelar não apaga o pedido, apenas muda o status para Cancelado.

## Testes

`PedidoServiceTest` testa as regras do `PedidoService` com JUnit 5 e Mockito
(`@Mock`, `@InjectMocks`, `when`, `verify` e `assertThrows`).

## Integração contínua

O workflow `.github/workflows/ci.yml` roda em push e pull request na branch main:
configura o Java 21 com cache do Maven, executa `mvn clean verify` (compila e roda os testes)
e publica o JAR como artefato.
