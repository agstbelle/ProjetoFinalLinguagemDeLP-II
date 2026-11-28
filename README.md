# Projeto final da disciplina de Linguagem de programação II: EcoVira

## Executando

```bash
cd ecovira
./mvnw spring-boot:run      # Linux/macOS
.\mvnw.cmd spring-boot:run  # Windows
```

Páginas e rotas disponíveis:

- `/` — página inicial (Thymeleaf + Tailwind CSS);
- `/ola` — endpoint de teste (`@RestController`).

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
