# Biblioteca — Front-end

Front-end simples (HTML, CSS e JavaScript puro) para demonstrar os microsserviços da AV3 de Sistemas Distribuídos: **ms-livro**, **ms-emprestimo** e **ms-gateway**.

Todas as requisições vão para o **gateway** em `http://localhost:8080`, que redireciona para o ms-livro (8081) e o ms-emprestimo (8082).

## O que dá para fazer

**Livros**
- Listar, cadastrar, editar e excluir livros
- Ver se cada livro está disponível ou emprestado

**Empréstimos**
- Listar, cadastrar, editar e excluir (devolver) empréstimos
- Ao cadastrar ou editar, o ms-emprestimo consulta o ms-livro via OpenFeign; se o livro já estiver emprestado, a mensagem de erro do back-end aparece na tela

## Como usar

1. Suba os bancos e os três microsserviços (ver o repositório do back-end).
2. O gateway precisa estar com o **CORS liberado**: acrescente no `application.properties` do `ms-gateway`:

   ```properties
   spring.cloud.gateway.server.webflux.globalcors.add-to-simple-url-handler-mapping=true
   spring.cloud.gateway.server.webflux.globalcors.cors-configurations.[/**].allowed-origins=*
   spring.cloud.gateway.server.webflux.globalcors.cors-configurations.[/**].allowed-methods=GET,POST,PUT,DELETE,OPTIONS
   spring.cloud.gateway.server.webflux.globalcors.cors-configurations.[/**].allowed-headers=*
   ```

3. Abra o arquivo `index.html` no navegador (dois cliques). Não precisa instalar nada.
