# Projeto final da disciplina de Linguagem de programação II: EcoVira

# EcoVira

Projeto final da disciplina de Linguagem de Programação II (Atividade Unidade 03), UFRN, Instituto Metrópole Digital, Bacharelado em Tecnologia da Informação.

## Identificação do grupo

| Integrante | Matrícula |
|---|---|
| Estevã José Lira da Silva | `PREENCHER` |
| Marcus Vinicius de Oliveira | `PREENCHER` |
| Maria Isabelle Pontes da Paixão | `PREENCHER` |

- **Repositório:** https://github.com/agstbelle/ProjetoFinalLinguagemDeLP-II
- **Professor:** Jerffeson Gomes Dutra

## Sobre o projeto

O EcoVira é um e-commerce sustentável que faz circular produtos usados em bom estado que estão parados nas casas das pessoas, combatendo o consumo excessivo e desnecessário.

- **Comprar e vender:** produtos novos ou seminovos podem ser vendidos.
- **Trocar:** usuários trocam produtos entre si, com o aceite das duas partes.
- **Doar:** produtos usados ou usados com avarias só podem ser doados. O ponto de coleta avalia o produto e define quantas EcoCoins a doação vale.
- **EcoCoins:** moeda própria da plataforma. É acumulada com doações aprovadas e pode ser usada como forma de pagamento (total ou parcial) na loja. Taxa fixa: 1 EcoCoin = R$ 1,00.

## Tecnologias

- Java e Spring Boot (Web, Data JPA, Validation)
- Thymeleaf
- Tailwind CSS v4
- H2 Database
- Maven (wrapper incluso)

## Como executar

Requisito: JDK instalado.

```
cd ecovira
./mvnw spring-boot:run      # Linux/macOS
.\mvnw.cmd spring-boot:run  # Windows
```

A aplicação sobe em `http://localhost:8080`.

### Rotas disponíveis

| Rota | Descrição |
|---|---|
| `/` | Página inicial (proposta de valor, pilares Comprar/Trocar/Doar, como funciona, EcoCoins, produtos, categorias e impacto) |
| `/cadastro` | Formulário web de cadastro |
| `/login` | Formulário web de login |
| `POST /api/usuarios/cadastro` | API REST de cadastro |
| `POST /api/usuarios/login` | API REST de login |
| `/prototipos/index.html` | Protótipos visuais das páginas (3 direções de layout) |

### Regenerar o CSS (opcional)

O CSS já está versionado e a aplicação funciona sem Node. Para alterar estilos:

```
cd ecovira
npm install
npm run css:build
```

## Estado atual do projeto

### Já implementado

- Interface web com Thymeleaf e Tailwind: página inicial, login e cadastro.
- Cadastro e login de usuário (pela interface e pela API REST), com a lógica concentrada em `UsuarioService`.
- Normalização de e-mail/usuário (remoção de espaços e minúsculas) e bloqueio de cadastro duplicado.
- Validação de campos obrigatórios com respostas HTTP adequadas (201, 400, 401 e 409).
- Persistência com JPA e H2.
- Protótipos de três direções visuais para home, login e cadastro.

### Em desenvolvimento / não implementado

O restante do domínio modelado no diagrama de classes (produtos, ecobag, vendas, formas de pagamento, doações, trocas, entregas e pontos de coleta) está **modelado, mas ainda não implementado no código**. Também estão pendentes:

- Autenticação e autorização com Spring Security e 2 perfis. Hoje o login compara a senha diretamente, **sem Spring Security e sem hash**, e a senha é guardada em texto simples.
- Páginas de produto e categoria. Os botões da página inicial apontam apenas para `/login` e `/cadastro`.
- Exceções personalizadas para as regras de negócio do domínio.

## Diagrama de classes (UML)

![Diagrama de classes do EcoVira](docs/diagrama-classes.png)

Principais decisões de modelagem:

- **Polimorfismo 1, pagamento:** a interface `FormaPagamento` (`validar`, `processar`, `estornar`) é implementada por `PagamentoReais`, `PagamentoEcoCoins` e `PagamentoMisto`, cada uma com atributos e comportamentos próprios. `Venda` depende apenas da interface.
- **Polimorfismo 2, entrega:** `Entrega` é especializada por `EntregaDomicilio` e `EntregaPontoColeta`.
- **Estado dinâmico:** `Venda` (`pagar`, `enviar`, `entregar`, `cancelar`), além de `Doacao`, `Troca` e `Entrega`.
- **Ecobag:** funciona como carrinho de compras e gera a `Venda` em `finalizarCompra()`.
- **ProdutoVenda:** item da venda, que guarda o `valorUnitario` do momento da compra.

## Regras de negócio

Marcar com `[x]` as regras implementadas e deixar `[ ]` nas identificadas, mas não implementadas.

### Pontos de coleta e perfis

- [ ] Somente o administrador pode criar pontos de coleta.
- [ ] Somente o administrador pode designar um responsável ao ponto de coleta.
- [ ] Ponto de coleta inativo não recebe doações nem entregas.

### Produtos

- [ ] A venda só é válida para produtos avaliados como novos ou seminovos. Produtos usados ou usados com avarias só podem ser doados, e o ponto de coleta avalia quantas EcoCoins a doação vale.
- [ ] O produto só é publicado com pelo menos uma imagem e em condição aceitável.
- [ ] O mesmo produto não pode entrar duas vezes na ecobag, já que cada item é único.

### Carteira e EcoCoins

- [ ] Saldo insuficiente: o usuário não pode utilizar mais EcoCoins do que a carteira possui.
- [ ] Pessoa inexistente: não permite acessar uma carteira vinculada a uma pessoa que não existe.
- [ ] Carteira inexistente: não permite realizar operações sem uma carteira associada.
- [ ] Existe uma taxa de conversão fixa (1 EcoCoin = R$ 1,00), usada para calcular o equivalente do produto.

### Venda e pagamento

- [ ] Venda cancelada devolve as EcoCoins e libera o produto.
- [ ] `PagamentoReais`: a cobrança gerada expira após um tempo limite, e confirmar depois disso é recusado.
- [ ] `PagamentoEcoCoins`: o `processar()` debita a carteira e o `estornar()` devolve exatamente o mesmo valor.
- [ ] `PagamentoMisto`: `valorReal` + `valorEcoCoin` (convertido) tem de ser igual ao total da venda.
- [ ] No estorno do pagamento misto, cada parte volta pelo seu caminho (reais pela cobrança, EcoCoins para a carteira).
- [ ] O estorno só é possível antes da entrega concluída.

### Doação

- [ ] Só o responsável do ponto de coleta onde o produto foi entregue e os administradores podem aprovar ou rejeitar uma doação.
- [ ] Responsáveis e administradores não podem aprovar uma doação feita por eles mesmos.
- [ ] Doação aprovada ou rejeitada não pode mais ser alterada. A aprovação publica o produto como `DISPONIVEL` e o vincula ao ponto de coleta.

### Troca

- [ ] A troca só se conclui com o aceite das duas partes.
- [ ] Para a troca, os dois produtos precisam estar `DISPONIVEL` e pertencer a pessoas diferentes.

### Outras regras identificadas

- [ ] Limite de itens por ecobag.
- [ ] `finalizarCompra()` com ecobag vazia é recusada.
- [ ] Venda não paga dentro do prazo é cancelada e libera os produtos.
- [ ] Venda só pode ser cancelada enquanto estiver `PENDENTE` ou `PAGA`.
- [ ] Doação gera EcoCoins conforme a condição do produto.
- [ ] Trocas pendentes expiram e liberam os produtos reservados.
- [ ] Entrega em ponto de coleta exige código de retirada.
- [ ] Entrega em domicílio permite um número limitado de tentativas.
- [ ] Conta bloqueada após tentativas de login falhas.
- [ ] Pessoa com entrega ou troca em andamento não pode ser excluída.

## Situações de risco

### 1. Débito concorrente de EcoCoins

- **Situação:** o mesmo usuário finaliza duas compras ao mesmo tempo, ambas pagas com EcoCoins.
- **Problema:** `PagamentoEcoCoins.processar()` lê o saldo da `Carteira`, valida e só depois debita. Entre a verificação e a gravação, a segunda requisição também passa na validação.
- **Impacto:** o saldo fica negativo e as duas vendas são confirmadas com mais EcoCoins do que o usuário possuía.
- **Mitigação:** lock otimista (`@Version`) na `Carteira` e débito dentro de uma transação. A segunda gravação é recusada com `SaldoInsuficienteException`.
- **Classes:** `Carteira`, `PagamentoEcoCoins`.

### 2. Doação aprovada duas vezes

- **Situação:** dois responsáveis do ponto de coleta (ou um duplo clique) aprovam a mesma doação.
- **Problema:** `Doacao.aprovar()` não é idempotente e credita as EcoCoins a cada chamada.
- **Impacto:** o doador recebe EcoCoins em duplicidade, o que infla a moeda e permite comprar produtos sem equivalente real.
- **Mitigação:** a transição só é permitida a partir do estado `PENDENTE`. Uma segunda aprovação lança `TransicaoInvalidaException`, e o crédito é registrado com referência única à doação.
- **Classes:** `Doacao`, `Carteira`.

### 3. Aprovação da própria doação

- **Situação:** um responsável de ponto de coleta (ou administrador) doa um produto e aprova a própria doação.
- **Problema:** `Doacao.aprovar()` não compara quem aprova com quem doou.
- **Impacto:** as EcoCoins são geradas sem avaliação independente do produto, abrindo espaço para fraude.
- **Mitigação:** a aprovação é recusada com `AprovacaoNaoPermitidaException` quando aprovador e doador são a mesma pessoa. Outro responsável ou administrador precisa avaliar.
- **Classes:** `Doacao`, `Pessoa`, `PontoDeColeta`.

### 4. Compra paga e entrega que nunca acontece

- **Situação:** o cliente paga a venda, mas o produto não chega.
- **Problema:** `Venda.pagar()` muda o estado para pago e nada exige a confirmação de `Entrega`. A venda pode ficar parada indefinidamente.
- **Impacto:** o cliente perde dinheiro ou EcoCoins sem receber o produto, e o estorno depende de intervenção manual.
- **Mitigação:** a `Venda` só passa para `ENTREGUE` após a `Entrega` ser confirmada. Enquanto isso, `cancelar()` e o estorno do pagamento são permitidos, devolvendo reais e EcoCoins.
- **Classes:** `Venda`, `Entrega`, `FormaPagamento`.

### 5. Dois usuários finalizam a compra do mesmo produto único

- **Situação:** dois usuários têm o mesmo produto na ecobag e finalizam a compra ao mesmo tempo.
- **Problema:** `Ecobag.finalizarCompra()` verifica a disponibilidade e depois grava. Entre as duas etapas, a segunda requisição também passa na verificação.
- **Impacto:** venda duplicada do mesmo item, e um dos clientes paga por um produto que não pode receber.
- **Mitigação:** lock otimista com `@Version` em `Produto`. A segunda gravação é recusada com `ProdutoIndisponivelException`.
- **Classes:** `Ecobag`, `Produto`, `Venda`.

## Estrutura do projeto

```
ecovira/
  src/main/java/.../
    model/        entidades JPA (Usuario)
    repository/   UsuarioRepository
    service/      UsuarioService
    controller/   UsuarioController (API) e UsuarioWebController (páginas)
    dto/          CadastroUsuarioDto e LoginDto
  src/main/resources/
    templates/    páginas Thymeleaf (layout, index, login, cadastro)
    static/       CSS gerado e protótipos
  src/main/frontend/app.css   entrada do Tailwind
  prototipos/                 protótipos visuais independentes
```

## Exemplos de uso da API

```
# Cadastro (201)
curl -i -X POST http://localhost:8080/api/usuarios/cadastro \
  -H "Content-Type: application/json" \
  -d '{"nome":"Ana","usuario":"ana@ecovira.com","senha":"123456"}'

# Login (200 em caso de sucesso, 401 se as credenciais estiverem erradas)
curl -i -X POST http://localhost:8080/api/usuarios/login \
  -H "Content-Type: application/json" \
  -d '{"usuario":"ana@ecovira.com","senha":"123456"}'
```
