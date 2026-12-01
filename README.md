# Projeto final da disciplina de Linguagem de programação II: EcoVira

## Executando

```bash
cd ecovira
./mvnw spring-boot:run      # Linux/macOS
.\mvnw.cmd spring-boot:run  # Windows
```

Páginas e rotas disponíveis:

- `/` — página inicial editorial (Thymeleaf + Tailwind CSS): proposta de valor, pilares Comprar/Trocar/Doar, como funciona, EcoCoins, produtos, categorias, impacto e CTA;

- `/cadastro` — formulário web de cadastro;
- `/login` — formulário web de login;
- `/ola` — endpoint de teste (`@RestController`);
- `POST /api/usuarios/cadastro` e `POST /api/usuarios/login` — API REST de cadastro e login.

## Interface com Tailwind CSS

A interface usa **Thymeleaf** e **Tailwind CSS v4**. O CSS é compilado localmente e servido pelo Spring Boot em `/css/tailwind.css`, sem depender de CDN em tempo de execução.

### Estrutura

- `ecovira/src/main/frontend/app.css` — entrada do Tailwind (`@import "tailwindcss"` e `@source` dos templates e classes Java);
- `ecovira/src/main/resources/static/css/tailwind.css` — CSS gerado e versionado, para a aplicação funcionar sem Node;
- `ecovira/src/main/resources/templates/layout.html` — layout base com o fragmento `layout(titulo, conteudo)`;
- `ecovira/src/main/resources/templates/index.html` — página inicial de exemplo.

### Gerando o CSS

```bash
cd ecovira
npm install
npm run css:build   # gera o CSS minificado
npm run css:watch   # recompila automaticamente ao editar os templates
```

Sempre que forem usadas classes novas nos templates, rode `npm run css:build` e comite o CSS gerado. Classes montadas dinamicamente (por exemplo, `"bg-" + cor`) não são detectadas pelo Tailwind; nesse caso, declare-as explicitamente com `@source inline("...")` em `app.css`.

### Usando o layout em uma nova página

Aplique o fragmento no elemento raiz da página e defina um fragmento `conteudo`:

```html
<html xmlns:th="http://www.thymeleaf.org" lang="pt-BR"
      th:replace="~{layout :: layout('Título', ~{::conteudo})}">
<body>
    <div th:fragment="conteudo">
        <!-- Conteúdo da página com classes Tailwind -->
    </div>
</body>
</html>
```

Veja `ecovira/src/main/resources/templates/index.html` como exemplo.

## Cadastro e login

### Pela interface web

Com a aplicação rodando, acesse:

- `http://localhost:8080/cadastro` — preencha nome, e-mail/usuário e senha. Após cadastrar, você é levado ao login com uma mensagem de sucesso;
- `http://localhost:8080/login` — entre com e-mail/usuário e senha. No sucesso vai para a página inicial; se errar, volta ao formulário com uma mensagem de erro.

Há links para as duas páginas na tela inicial. O controller web (`UsuarioWebController`) chama o **mesmo** `UsuarioService` usado pela API, então as regras não estão duplicadas.

Antes de salvar ou buscar, o serviço remove espaços nas pontas e converte o e-mail/usuário para minúsculas. Assim, `" Ana@Ecovira.com "` e `"ana@ecovira.com"` são a mesma conta (também no cadastro duplicado). A senha é aparada, mas continua sensível a maiúsculas/minúsculas.

### Página inicial

A home usa o `HomeController` para entregar os dados de exemplo (produtos, categorias, métricas e depoimento). Quando existir cadastro de produtos no banco, basta trocar essas listas: os `th:each` do template não mudam.

A direção visual escolhida foi o **protótipo A (editorial)**. As três versões comparadas ficam em `ecovira/prototipos/` e também são publicadas em `/prototipos/` para comparação rápida.

Enquanto não existem páginas de produto/categoria, os CTAs da home apontam apenas para rotas reais: navegação e visualização ("Explorar produtos", "Ver todos os produtos", "Ver" e categorias) vão para `/login`; ações de doar/trocar vão para `/cadastro`. No cabeçalho, "Entrar" vai para `/login` e "Cadastrar" para `/cadastro`.

### Login

A página `/login` segue a direção C (impacto): fundo verde escuro, cartão de vidro e formulário enxuto. Não há depoimento nem métricas de exemplo; o conteúdo se limita ao formulário e à explicação dos pilares do EcoVira. O botão "Mostrar" alterna a visibilidade da senha sem enviar o formulário.

### Cadastro

A página `/cadastro` também segue a direção C (impacto): mesmo fundo verde escuro e cartão de vidro do login, com os três campos reais (`nome`, `usuario`, `senha`), mensagens de erro/sucesso e botão de mostrar/ocultar senha. A página é independente do `layout.html`, como o login.

As três direções de cadastro usam os mesmos campos do formulário real. Todas têm botão de mostrar/ocultar senha, mensagens condicionais comentadas no padrão Thymeleaf e `action="/cadastro"`.

### Protótipos

Os protótipos são arquivos HTML independentes, com o CSS do Tailwind embutido. O seletor flutuante (ou as setas do teclado) alterna entre as três direções.

Com a aplicação rodando, abra **http://localhost:8080/prototipos/index.html**. Sem o Spring, abra `ecovira/prototipos/index.html` direto no navegador.

- **Home:** `prototipo-home-editorial.html`, `prototipo-home-marketplace.html`, `prototipo-home-impacto.html`.
- **Login:** `prototipo-login-editorial.html`, `prototipo-login-marketplace.html`, `prototipo-login-impacto.html`.
- **Cadastro:** `prototipo-cadastro-editorial.html`, `prototipo-cadastro-marketplace.html`, `prototipo-cadastro-impacto.html`.

Os originais ficam em `ecovira/prototipos/`. As cópias publicadas pela aplicação ficam em `src/main/resources/static/prototipos/`; ao editar um protótipo, copie o arquivo para lá (e para `target/classes/static/prototipos/` se a aplicação estiver em execução).

### Pela API REST

Implementação didática sem Spring Security: o serviço busca o usuário no H2 e compara a senha. As regras ficam em `UsuarioService`; o controller apenas traduz o resultado em status HTTP.

```text
model/Usuario.java              entidade JPA (tabela usuarios)
repository/UsuarioRepository.java  consulta findByUsuario(...) gerada pelo Spring
service/UsuarioService.java     cadastrar(...) e login(...)
controller/UsuarioController.java     API: POST /api/usuarios/cadastro e /login
controller/UsuarioWebController.java  páginas: GET/POST /cadastro e /login
dto/CadastroUsuarioDto.java     nome, usuario e senha (obrigatórios)
dto/LoginDto.java               usuario e senha (obrigatórios)
```

Exemplos com curl:

```bash
# Cadastro com sucesso -> 201 "Usuário cadastrado com sucesso."
curl -i -X POST http://localhost:8080/api/usuarios/cadastro ^
  -H "Content-Type: application/json" ^
  -d "{\"nome\":\"Ana\",\"usuario\":\"ana@ecovira.com\",\"senha\":\"123456\"}"

# E-mail/usuário repetido -> 409 "Já existe um usuário com esse e-mail/usuário."
curl -i -X POST http://localhost:8080/api/usuarios/cadastro ^
  -H "Content-Type: application/json" ^
  -d "{\"nome\":\"Ana\",\"usuario\":\"ana@ecovira.com\",\"senha\":\"123456\"}"

# Login com sucesso -> 200 "Login realizado com sucesso."
curl -i -X POST http://localhost:8080/api/usuarios/login ^
  -H "Content-Type: application/json" ^
  -d "{\"usuario\":\"ana@ecovira.com\",\"senha\":\"123456\"}"

# Senha ou usuário errados -> 401 "Usuário ou senha incorretos."
curl -i -X POST http://localhost:8080/api/usuarios/login ^
  -H "Content-Type: application/json" ^
  -d "{\"usuario\":\"ana@ecovira.com\",\"senha\":\"errada\"}"

# Campo obrigatório vazio -> 400 "Preencha todos os campos obrigatórios."
curl -i -X POST http://localhost:8080/api/usuarios/login ^
  -H "Content-Type: application/json" ^
  -d "{\"usuario\":\"\",\"senha\":\"123456\"}"
```

Nenhuma dependência nova foi necessária: JPA, Validation, Web e H2 já estavam no `pom.xml`. Em um sistema real a senha deveria ser armazenada com hash; aqui ela fica em texto simples para manter o exemplo didático.
