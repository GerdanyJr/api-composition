# API Composition Pattern

Este repositório foi feito com intuito de reforçar os meus estudos em padrões arquitetônicos e microsserviços, o
repositório em questão busca descrever e aplicar o padrão **API Composition**.

## Introdução

Antes de começarmos a falar de API Composition é necessário compreender o problema que justifica a sua criação, ele não
é apenas uma moda, se trata de uma solução para problemas reais que aparecem em arquituras modernas e distribuídas.

Quando falamos em microsserviços é comum que cada serviço seja responsável por uma parte do domínio, tanto em parte
lógica quanto em parte de persistência de dados, falando mais especificamente da persistência de dados, é comum que
cada serviço possua o seu próprio banco de dados, esse padrão é conhecido por **Database Per Service**.

Isso significa que:

- Um serviço não acessa diretamente o banco de dados de outro, toda interação entre serviços ocorre via **APIs, eventos
  ou mensagens;**
- Cada serviço pode escolher a tecnologia de persistência mais adequada, por exemplo: um serviço usando **PostgreSQL**,
  outro **MongoDB**, outro **Redis**.

Mas quais são as vantagens em trabalhar com essa abordagem?

- Evitar acoplamento entre times e serviços;
- Evolução e escalabilidade independente de cada serviço;
- Reduz riscos de falhas em cascata, pois se porventura um banco corromper ele afetará apenas o seu respectivo serviço.

Embora pareça um padrão perfeito, existem diversos problemas em trabalhar com essa abordagem, pois uma vez que não temos
as informações centralizadas no mesmo banco existe um desafio em garantir a consistência dos dados. Por exemplo: numa
arquitetura monolítica uma consulta complexa que unifica dados de diferentes tabelas tende a ser simples de ser feita
graças a recursos como um JOIN, mas como isso seria feito em uma aplicação onde todos os sistemas possuem seu próprio
banco de dados? esse problema é conhecido por **Cross-Service Query.**

## Cross Service Query

Quando cada serviço tem o seu próprio banco de dados, não temos mais a possibilidade de fazer consultas complexos com
JOINs diretos entre tabelas de diferentes MS. Vamos pensar em um minimundo de uma **loja** com 2 serviços: Pedidos e
Produtos**:**

- Serviço **Pedidos** sabe nome do comprador, data da compra e IDs de produtos.
- Serviço **Produtos** sabe nome, preço, categoria.

Se porventura precisarmos visualizar todos os pedidos com nome do cliente e detalhes do produto, em um modelo monolítico
isso envolve 1 ou 2 JOINs, porém no padrão Database per Service, isso exige uma coordenação de dados de múltiplos
serviços, o que pode reduzir performance e aumentar complexidade.

Existem alguns padrões arquiteturais que lidam diretamente com esse problema, os dois mais conhecidos são **API
Composition** e **Command Query Responsability Segregation(CQRS).**

### API Composition

É a abordagem mais simples e deve ser utilizada sempre que possível, funciona atribuindo a responsabilidade do cliente
em invocar os serviços que possuem os dados e combiná-los posteriormente.

Existem dois principais protagonistas nesse padrão:

- **API Composer**: responsável por orquestrar a consulta interagindo com com múltiplos serviços e unificando os
  resultados;
- **Provider Service**: fornece os dados solicitados pelo Composer.

Agora que conhece os componentes será necessário decidir quem será que vai atuar como API Composer, normalmente a
escolha é feita com base em uma dessas 3 opções:

- O Frontend da aplicação;
- O API Gateway;
- Um serviço independente apenas para consulta, por exemplo um **Backend For Frontend**.

A opção mais recomendada é utilizar o API Gateway como Composer. Embora a abordagem com o frontend seja uma das opções
ela é contraindicada devido a necessidade da exposição de cada serviço individualmente, quando na verdade o ideal seria
existir um gateway que centraliza as operações.

## Desvantagens e Cuidados:

- **Possibilidade de geração de uma alta latência em casos com múltiplos serviços;**
- **Gargalo no Composer**: como todas as requisições passam pelo Composer, o mesmo pode se tornar um ponto único de
  falha ou de sobrecarga, devido a essa questão é **recomendado** que as rotas expostas pelo Gateway sejam **reativas**
  e **não bloqueantes**;
- **Escalabilidade:** O Composer deve escalar proporcionalmente à quantidade de chamadas, em casos como alta demanda
  analítica é necessário considerar alternativas como **CQRS com Projeções** ou um **Data Warehouse**.

# Exemplo a ser implementado

Vale ressaltar que por questões de simplicidade estarei atendo este exemplo de complexidades adicionais tais como
documentações, código desacoplado, etc, pois embora se tratem de boas práticas o meu intuito aqui é explicar e
exemplificar o padrão apresentado.

Pegando o gancho do anterior, vamos trabalhar com duas API's simples, sendo uma para produtos e uma para
pedidos, e vamos trabalhar com um caso bastante simples, preciso que obter o resumo completo de um pedido, contendo as
informações do pedido e dos respectivos produtos. Teremos um banco de dados para produtos e um para pedidos, assim como
demonstrado abaixo:

````mermaid
---
title: Banco de Dados de Produtos
---
erDiagram
    Products {
        INTEGER id PK
        VARCHAR name
        VARCHAR description
    }
````

````mermaid
---
title: Banco de Dados de Pedidos
---
erDiagram
    Orders {
        INTEGER id PK
        VARCHAR customerName
        DATE orderDate
    }

    OrdemItem {
        INTEGER id PK
        INTEGER productId
        INTEGER orderId
    }

    Orders ||--o{ OrdemItem: "Possui"
````

E cada serviço terá dois endpoints, sendo um para cadastrar sua entidade principal e outro para recuperá-la, e no centro
de tudo existirá um **API Gateway** que receberá todos as chamadas de API e atuará como um **proxy reverso**
redirecionando cada chamada a seu respectivo serviço, o middleware em questão será implementado
com [Spring Cloud Gateway](https://docs.spring.io/spring-cloud-gateway/reference/index.html):

```mermaid
architecture-beta

group api(cloud)[API]
service client(internet)[Client]
service gateway(internet)[API Gateway] in api
service product_db(database)[Banco de dados de Produtos] in api
service product_api(server)[API de Produtos] in api
service order_db(database)[Banco de dados de Pedidos] in api
service order_api(server)[API de Pedidos] in api


client:B -- T:gateway
product_db:T -- B:product_api
order_db:T -- B: order_api
order_api:R -- L: gateway
product_api:L -- R: gateway
```

# Endpoints

## 🛠 API - Products Service

### **1. Criar produto**

* **Método:** `POST`
* **URL:** `/api/v1/products`
* **Request Body:**

```json
{
  "name": "Nome do Produto",
  "description": "Descrição do Produto"
}
```

* **Response:** `201 Created`

```json
{
  "id": 1,
  "name": "Nome do Produto",
  "description": "Descrição do Produto"
}
```

---

### **2. Recuperar produtos por IDs**

* **Método:** `GET`
* **URL:** `/api/v1/products?ids=1,2,3`
* **Query Parameters:**

    * `ids` → lista de IDs de produtos separados por vírgula
* **Response:** `200 OK`

```json
[
  {
    "id": 1,
    "name": "Produto 1",
    "description": "Descrição 1"
  },
  {
    "id": 2,
    "name": "Produto 2",
    "description": "Descrição 2"
  }
]
```

---

## 🛠 API - Orders Service

### **1. Criar pedido**

* **Método:** `POST`
* **URL:** `/api/v1/orders`
* **Request Body:**

```json
{
  "customerName": "Cliente Exemplo",
  "orderDate": "2025-08-31T19:00:00",
  "itens": [
    {
      "productId": 1,
      "quantity": 2
    }
  ]
}
```

* **Response:** `201 Created`

```json
{
  "id": 1,
  "customerName": "Cliente Exemplo",
  "orderDate": "2025-08-31T19:00:00",
  "itens": [
    {
      "id": 1,
      "productId": 1,
      "orderId": 1
    }
  ]
}
```

---

### **2. Recuperar pedido por ID**

* **Método:** `GET`
* **URL:** `/api/v1/orders/{id}`
* **Path Parameter:**

    * `id` → ID do pedido a ser recuperado
* **Response:** `200 OK`

```json
{
  "id": 1,
  "customerName": "Cliente Exemplo",
  "orderDate": "2025-08-31T19:00:00",
  "itens": [
    {
      "id": 1,
      "productId": 1,
      "orderId": 1
    }
  ]
}
```

Porém precisamos criar um terceiro endpoint que irá retornar as informações dos pedidos unficando-as com as informações
de produtos, como fazer isso?

### **Endpoint proposto**

* **Método:** `GET`

* **URL:** `/api/v1/order-summary/{orderId}`

* **Path Parameter:**
    * `orderId` → ID do pedido que se deseja consultar

* **Descrição:**
  Retorna as informações do pedido, incluindo os dados do cliente, data do pedido e detalhes de todos os produtos
  relacionados aos itens do pedido. Este endpoint **unifica dados dos serviços Orders e Products** em uma única
  resposta.

* **Response:** `200 OK`

```json
{
  "id": 1,
  "customerName": "Cliente Exemplo",
  "orderDate": "2025-08-31T19:00:00",
  "itens": [
    {
      "id": 1,
      "name": "Produto 1",
      "description": "Descrição do Produto 1"
    },
    {
      "id": 2,
      "name": "Produto 2",
      "description": "Descrição do Produto 2"
    }
  ]
}
```

Para implementar o endpoint de **Order Summary**, utilizaremos um **API Composer**, responsável por chamar cada API
individualmente e compor uma resposta única, unificando os dados de pedidos e produtos.

Como o **API Gateway centraliza todas as chamadas**, é fundamental que ele **não bloqueie a thread principal**, evitando
latência desnecessária. Por isso, todo o fluxo será implementado de forma **reativa**
com [Spring WebFlux](https://docs.spring.vmware.com/spring-framework/reference/web/webflux.html).

### **Benefícios da abordagem reativa**

* **Não bloqueia o gateway:** as threads não ficam aguardando respostas síncronas.
* **Escalável:** várias requisições podem ser processadas simultaneamente sem sobrecarregar o servidor.
* **Baixa latência:** o gateway responde assim que todos os serviços envolvidos retornam os dados.
* **Código limpo e modular:** o Controller apenas delega a composição ao Composer, mantendo responsabilidades separadas.

## **1️⃣ Cliente faz a requisição**

* Um cliente quer o resumo de um pedido.
* Ele envia um **GET** para:

```
/api/v1/order-summary/{orderId}
```

* O `orderId` é o ID do pedido que deseja consultar.

---

## **2️⃣ Entrada no Controller**

```java

@GetMapping("/{orderId}")
public Mono<OrderResponse> getOrderSummary(@PathVariable Long orderId) {
    return orderSummaryComposer.getOrderSummary(orderId);
}
```

* O **`OrderSummaryController`** recebe a requisição.
* Ele **não faz lógica de negócio** — apenas delega ao **composer**.
* Retorna um `Mono<OrderResponse>` (resposta reativa).

---

## **3️⃣ Composer monta a resposta agregada**

Classe: `OrderSummaryComposer`

Fluxo:

1. Chama o **Orders Service** para obter o pedido:

```java
orderSummaryClient.getOrder(orderId);
```

* Retorna um `Mono<OrderDTO>` com informações do pedido e IDs de produtos.

2. Extrai os `productId`s de cada item do pedido:

```java
List<Long> productIds = orderDTO.itens().stream()
        .map(OrderDTO.Item::productId)
        .toList();
```

3. Chama o **Products Service** para obter detalhes dos produtos:

```java
orderSummaryClient.getProducts(productIds)
```

* Retorna um `Flux<ProductDTO>` (vários produtos de forma reativa).

4. Combina tudo em um **OrderResponse**:

```java
new OrderResponse(orderId, orderDTO.customerName(), orderDTO.orderDate(), productsList)
```

---

## **4️⃣ Cliente recebe a resposta agregada**

* O cliente recebe um JSON como:

```json
{
  "id": 1,
  "customerName": "Cliente Exemplo",
  "orderDate": "2025-08-31T19:00:00",
  "itens": [
    {
      "id": 1,
      "name": "Produto 1",
      "description": "Descrição Produto 1"
    },
    {
      "id": 2,
      "name": "Produto 2",
      "description": "Descrição Produto 2"
    }
  ]
}
```
* Contém **informações do pedido e detalhes completos dos produtos**.
## **5️⃣ Resumo visual do fluxo**

```mermaid
sequenceDiagram
    actor Cliente
    participant API Gateway
    participant OrdersService as Orders Service
    participant ProductsService as Products Service
    Cliente ->> API Gateway: 1. GET /order-summary/{id}
    activate API Gateway
    API Gateway ->> OrdersService: 2. Buscar dados do pedido
    activate OrdersService
    OrdersService -->> API Gateway: 3. Dados do pedido
    deactivate OrdersService
    API Gateway ->> ProductsService: 4. Buscar dados dos produtos
    activate ProductsService
    ProductsService -->> API Gateway: 5. Dados dos produtos
    deactivate ProductsService
    Note right of API Gateway: 6. Lógica de composição (Composer)<br>executa internamente no Gateway
    API Gateway -->> Cliente: 7. 200 OK (JSON com o resumo)
    deactivate API Gateway
```
