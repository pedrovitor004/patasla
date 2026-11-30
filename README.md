# PatasLá

Aplicativo Android para consultar animais disponíveis para adoção, gerenciar cadastros na Swagger Petstore e manter uma lista pessoal de favoritos.

## Objetivo acadêmico

Projeto da disciplina de Programação de Dispositivos Móveis (PDM), do curso de Análise e Desenvolvimento de Sistemas do IFPB — Campus Monteiro. A atividade demonstra operações HTTP com Retrofit, conversão de JSON com Gson, carregamento de imagens com Coil e persistência local com Room.

## Integrantes

- Pedro Vitor Barbosa Florentino
- Lara Bezerra de Menezes
- Igor Costa Alcântara de Macedo

## Funcionalidades

- Listagem com filtros por situação, pesquisa local por nome e opção **Somente animais do PatasLá**.
- Detalhes consultados pelo identificador, com foto, categoria, situação e controle de favoritos.
- Cadastro e edição pelo mesmo formulário, com campos obrigatórios, URL HTTPS e prévia da foto.
- Exclusão com confirmação. A edição e a exclusão exigem a tag `patasla-ifpb`.
- Favoritos persistentes e consultáveis sem internet. As fotos já carregadas dependem do cache padrão do Coil.

## Tecnologias

Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel, StateFlow, Kotlin Coroutines, Retrofit, Gson, Coil 3 com OkHttp, Room e KSP. As dependências são declaradas em [gradle/libs.versions.toml](gradle/libs.versions.toml).

## API

[Swagger Petstore v2](https://petstore.swagger.io/) · [Contrato Swagger em JSON](https://petstore.swagger.io/v2/swagger.json)

URL base: `https://petstore.swagger.io/v2/`.

| Método | Endpoint | Uso |
| --- | --- | --- |
| GET | `/pet/findByStatus` | Buscar por uma ou mais situações |
| GET | `/pet/{petId}` | Consultar um animal pelo ID |
| POST | `/pet` | Cadastrar um animal |
| PUT | `/pet` | Atualizar o cadastro de um animal |
| DELETE | `/pet/{petId}` | Excluir um animal |

Os valores enviados à API são `available` (Disponível para adoção), `pending` (Em processo de adoção) e `sold` (Adotado). O filtro pela tag do PatasLá é aplicado no aplicativo após a consulta por situação.

## Arquitetura

O projeto usa MVVM simplificada e Repository Pattern. `MainActivity` configura as dependências por meio de uma fábrica de ViewModel.

| Pacote | Responsabilidade |
| --- | --- |
| `data.model` e `data.remote` | Modelos do Swagger, chamadas Retrofit suspensas e conversão tolerante de JSON |
| `data.local` | Entidade, DAO e instância única do banco Room |
| `data.repository` | Operações HTTP, verificação da tag antes de editar ou excluir e manutenção dos favoritos |
| `ui.viewmodel` | Estado de tela, coroutines, filtros, envio de formulários e mensagens |
| `ui.navigation`, `ui.screens`, `ui.components` e `ui.theme` | Rotas, telas Compose, componentes compartilhados e identidade visual |

O Room armazena apenas ID, nome, categoria, URL da foto e situação dos favoritos. O DAO expõe um `Flow`, observado pelo ViewModel e coletado pela interface com `collectAsStateWithLifecycle`. A consulta de detalhes continua usando GET. Quando a consulta falha e há um favorito salvo, a tela apresenta os dados locais junto à opção de tentar novamente.

## Como executar

1. Abra a pasta raiz no Android Studio com suporte ao AGP 9.4.
2. Instale o Android SDK 37 e configure o SDK no Android Studio. O wrapper usa Gradle 9.6.0 e a configuração do daemon solicita JDK 25.
3. Sincronize o projeto com o Gradle e aguarde o download das dependências e a geração do código do Room pelo KSP durante a compilação.
4. Selecione `app` e execute em um dispositivo com Android 7.0 (API 24) ou superior.
5. Use uma conexão com internet para consultar a Petstore, enviar alterações e carregar fotografias externas.

## Limitações da API pública

O servidor é compartilhado, pode ficar indisponível e pode retornar registros removidos, incompletos ou com fotos quebradas. O aplicativo usa textos substitutos e um ícone de pata quando necessário. Cadastros novos recebem IDs positivos aleatórios com precisão preservada em clientes JavaScript e a tag `patasla-ifpb`. A tag identifica os registros para filtragem e restringe as alterações iniciadas pelo aplicativo. Qualquer cliente da API pública pode usar essa mesma tag.
