
# Treinos — Aplicativo Android

Aplicativo mobile desenvolvido em Kotlin e Jetpack Compose para organizar exercícios físicos e planejar a rotina semanal de treinos.

O projeto foi desenvolvido como atividade acadêmica, integrando um aplicativo Android a uma API REST construída com Spring Boot.

## Objetivo

Oferecer uma ferramenta simples para cadastrar exercícios, consultar suas informações e distribuí-los ao longo dos dias da semana, facilitando a organização da rotina de treinos.

## Funcionalidades

- Visualização do catálogo de exercícios.
- Cadastro de novos exercícios.
- Validação dos campos obrigatórios.
- Consulta aos detalhes de cada exercício.
- Organização dos exercícios nos sete dias da semana.
- Remoção de exercícios associados a um dia.
- Persistência dos dados por meio da API e do banco de dados.

## Telas do aplicativo

O aplicativo possui quatro telas principais:

1. **Catálogo:** apresenta os exercícios cadastrados.
2. **Cadastro:** permite adicionar exercícios informando nome, grupo muscular e descrição.
3. **Detalhes:** apresenta as informações do exercício selecionado.
4. **Organização semanal:** permite distribuir os exercícios entre segunda-feira e domingo.

## Tecnologias utilizadas

### Aplicativo Android
- Kotlin
- Android Studio
- Jetpack Compose
- Material 3
- Retrofit 2
- Gson
- Gradle

### Backend
- Java 17
- Spring Boot
- Spring Data JPA
- Spring Security
- MySQL
- API REST

## Arquitetura do projeto

O aplicativo Android consome os serviços disponibilizados pelo backend por meio de requisições HTTP utilizando Retrofit.

O backend é responsável pelas regras de negócio, comunicação com o banco de dados e persistência das informações.

Repositório do backend:

https://github.com/izabelaxavier/treinos-api

## Como executar o projeto

### 1. Pré-requisitos

- Android Studio.
- Emulador Android configurado.
- Java 17.
- MySQL 8 ou compatível.
- Git.

### 2. Configurar o backend

Clone o repositório:

```bash
git clone https://github.com/izabelaxavier/treinos-api.git
```

Abra o projeto no IntelliJ IDEA e configure o banco de dados MySQL.

Configure as variáveis de ambiente exigidas pelo backend:

- `DB_PASSWORD`
- `SECURITY_USERNAME`
- `SECURITY_PASSWORD`

Inicie o serviço MySQL e execute a aplicação Spring Boot pela classe principal `TreinosApiApplication`.

A API deve estar disponível na porta `8080`.

### 3. Configurar o aplicativo Android

Clone este repositório:

```bash
git clone https://github.com/izabelaxavier/treinos-android.git
```

Abra a pasta do projeto no Android Studio.

No arquivo `local.properties`, mantenha a configuração `sdk.dir` já existente e acrescente as propriedades abaixo:

```properties
API_USERNAME=seu_usuario
API_PASSWORD=sua_senha
```

Utilize os mesmos valores configurados nas variáveis de ambiente `SECURITY_USERNAME` e `SECURITY_PASSWORD` do backend.

Não compartilhe essas credenciais em repositórios públicos.

### 4. Executar no emulador

Com o backend iniciado e o emulador Android aberto, execute no PowerShell:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8080 tcp:8080
```

Esse comando configura o encaminhamento da porta 8080 entre o emulador e o computador.

Depois, execute o aplicativo pelo Android Studio.

**Importante:** caso o emulador seja reiniciado e a comunicação com a API deixe de funcionar, execute novamente o comando de encaminhamento.

## Comunicação com a API

O aplicativo utiliza os seguintes endpoints:

| Método | Endpoint | Finalidade |
|---|---|---|
| GET | `/exercicios` | Listar exercícios |
| POST | `/exercicios` | Cadastrar exercício |
| GET | `/exercicios-dia/{diaSemana}` | Consultar exercícios por dia |
| POST | `/exercicios-dia` | Associar exercício a um dia |
| DELETE | `/exercicios-dia/{id}` | Remover associação |

## Protótipo no Figma

O protótipo das interfaces foi desenvolvido no Figma:

[Visualizar protótipo do Treinos](https://www.figma.com/proto/tJl6296QTac8LmalZIQwRo/Treinos-%E2%80%94-Prot%C3%B3tipo-Mobile?node-id=0-1&t=44SCmmsz5dAmSVkZ-1)

## Observações

O aplicativo foi desenvolvido para fins acadêmicos e utiliza um backend executado localmente durante o desenvolvimento.

As credenciais de demonstração devem ser utilizadas exclusivamente nesse ambiente. O armazenamento de credenciais em um aplicativo cliente não deve ser considerado seguro para sistemas de produção.

## Autoria

Projeto desenvolvido por **Izabela Xavier**.

GitHub: https://github.com/izabelaxavier
