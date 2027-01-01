# DUOARA
## Documentação Técnica e Funcional do Projecto

**Versão:** 1.0  
**Ano:** 2027  
**Categoria:** Plataforma privada de armazenamento e partilha de memórias digitais.

---

# 1. Visão geral

## 1.1. O que é o DUOARA?

DUOARA é uma plataforma digital privada que permite a duas ou mais pessoas guardar, organizar, partilhar e reviver momentos importantes das suas vidas.

A plataforma funciona como um arquivo digital partilhado, onde os participantes podem publicar fotografias, vídeos, documentos e outros conteúdos, transformando esses ficheiros em memórias organizadas.

Ao contrário de uma galeria convencional, o DUOARA procura associar os conteúdos digitais às histórias e acontecimentos que representam.

**Conceito central:**

Duas perspectivas, uma memória.

Por exemplo, duas pessoas participam numa viagem. Cada uma publica fotografias e vídeos capturados durante a experiência. No DUOARA, esses conteúdos podem ser reunidos numa única memória, permitindo preservar diferentes perspectivas do mesmo acontecimento.

## 1.2. Problema identificado

Actualmente, muitas pessoas guardam fotografias e vídeos em diferentes plataformas:

- Galeria do telemóvel.
- Google Photos.
- WhatsApp.
- Google Drive.
- Redes sociais.

Estes conteúdos acabam dispersos, dificultando a organização e a recuperação de momentos específicos.

Além disso, as plataformas convencionais concentram-se principalmente no armazenamento e na partilha de ficheiros, não necessariamente na construção de uma história partilhada.

O DUOARA pretende reunir estes elementos num único espaço privado.

## 1.3. Objectivos

- Criar um espaço digital privado e partilhado.
- Permitir o armazenamento de fotografias e vídeos.
- Organizar conteúdos em álbuns e memórias.
- Permitir que diferentes participantes contribuam para o mesmo acontecimento.
- Preservar histórias, datas, notas e recordações.
- Facilitar a recuperação de memórias antigas.
- Proporcionar uma experiência simples, segura e intuitiva.

# 2. Público-alvo

O DUOARA poderá ser utilizado por:

- Casais.
- Famílias.
- Amigos.
- Pessoas que desejam manter um arquivo privado partilhado.
- Pessoas que vivem em cidades ou países diferentes.

O primeiro cenário de implementação será um espaço privado com dois participantes.

A arquitectura deverá permitir a expansão para espaços com mais participantes.

# 3. Funcionalidades do sistema

## 3.1. Autenticação e gestão de utilizadores

O sistema deverá permitir:

- Registo de utilizadores.
- Autenticação por e-mail e palavra-passe.
- Recuperação de palavra-passe.
- Actualização dos dados pessoais.
- Actualização da fotografia de perfil.
- Gestão de sessões.
- Encerramento de sessão.

Cada utilizador terá uma conta individual.

## 3.2. Espaços partilhados

Um espaço representa um ambiente privado onde os participantes partilham conteúdos e memórias.

Funcionalidades:

- Criar um espaço.
- Definir o nome e a descrição do espaço.
- Convidar participantes.
- Aceitar ou rejeitar convites.
- Visualizar os membros.
- Remover participantes, respeitando as regras de propriedade e administração.
- Consultar as actividades realizadas no espaço.

Cada espaço terá os seus próprios conteúdos, álbuns e memórias.

## 3.3. Library — Biblioteca digital

É o repositório principal de conteúdos.

Os utilizadores poderão:

- Publicar fotografias.
- Publicar vídeos.
- Carregar documentos.
- Visualizar ficheiros.
- Descarregar conteúdos.
- Eliminar as suas publicações.
- Editar informações dos conteúdos.
- Adicionar descrições.
- Marcar conteúdos como favoritos.
- Filtrar por tipo de ficheiro.
- Pesquisar conteúdos.

Cada ficheiro deverá possuir metadados como:

- Nome original.
- Tipo MIME.
- Tamanho.
- URL ou chave de armazenamento.
- Utilizador responsável pela publicação.
- Data de publicação.
- Data em que o conteúdo foi capturado, quando disponível.
- Descrição.
- Espaço ao qual pertence.

## 3.4. Our Memories — Memórias partilhadas

Esta será uma das funcionalidades centrais do DUOARA.

Uma memória representa um acontecimento ou experiência que pode reunir conteúdos de diferentes participantes.

Exemplo:

**Memória: A nossa viagem à praia**

- Data: 15 de Janeiro de 2027.
- Fotografias publicadas pelo participante A.
- Fotografias publicadas pelo participante B.
- Vídeos.
- Descrição da experiência.
- Notas pessoais.
- Localização, quando fornecida.

Funcionalidades:

- Criar memórias.
- Editar memórias.
- Adicionar fotografias e vídeos.
- Adicionar notas.
- Definir data e localização.
- Visualizar os participantes que contribuíram.
- Consultar todos os conteúdos associados.
- Eliminar ou arquivar memórias, respeitando as permissões.

Uma publicação poderá existir na biblioteca sem estar associada a uma memória.

## 3.5. Álbuns

Os participantes poderão organizar os conteúdos em álbuns temáticos.

Exemplos:

- Viagens.
- Aniversários.
- Momentos especiais.
- Fotografias favoritas.
- 2027.
- Momentos espontâneos.

Funcionalidades:

- Criar álbuns.
- Editar informações.
- Adicionar e remover conteúdos.
- Definir imagem de capa.
- Consultar conteúdos do álbum.

## 3.6. Time Capsules — Cápsulas do tempo

Funcionalidade destinada a preservar conteúdos para serem descobertos no futuro.

O utilizador poderá criar uma cápsula contendo:

- Texto ou carta.
- Fotografias.
- Vídeos.
- Data de abertura.
- Participantes autorizados.

A cápsula ficará bloqueada até à data definida.

O backend deverá validar a data de abertura, impedindo o acesso antecipado aos conteúdos.

## 3.7. Our Story — A nossa história

Uma área dedicada à visualização cronológica das memórias.

Funcionalidades:

- Linha temporal de acontecimentos.
- Organização por datas.
- Visualização de memórias antigas.
- Destaque de datas importantes.
- Consulta de memórias por ano.
- Retrospectivas anuais.

## 3.8. Favoritos

Permitir que cada utilizador marque conteúdos como favoritos.

Os favoritos serão individuais, mesmo quando o conteúdo for partilhado.

## 3.9. Comentários e notas

Os participantes poderão comentar fotografias, vídeos e memórias.

Cada comentário deverá identificar:

- Autor.
- Conteúdo associado.
- Mensagem.
- Data de criação.

# 4. Requisitos funcionais

| Código | Requisito |
|---|---|
| RF01 | O sistema deve permitir registo de utilizadores. |
| RF02 | O sistema deve permitir autenticação. |
| RF03 | O sistema deve permitir criar espaços privados. |
| RF04 | O sistema deve permitir convidar participantes. |
| RF05 | O sistema deve permitir carregar ficheiros. |
| RF06 | O sistema deve permitir visualizar e descarregar conteúdos. |
| RF07 | O sistema deve permitir criar memórias. |
| RF08 | O sistema deve permitir associar vários ficheiros a uma memória. |
| RF09 | O sistema deve permitir criar álbuns. |
| RF10 | O sistema deve permitir adicionar comentários. |
| RF11 | O sistema deve permitir marcar conteúdos como favoritos. |
| RF12 | O sistema deve permitir criar cápsulas do tempo. |
| RF13 | O sistema deve permitir consultar uma linha temporal. |
| RF14 | O sistema deve permitir pesquisar conteúdos. |
| RF15 | O sistema deve garantir o isolamento dos espaços privados. |

# 5. Requisitos não funcionais

## Segurança

- Utilizar HTTPS.
- Armazenar palavras-passe com BCrypt ou Argon2.
- Implementar Spring Security.
- Implementar autenticação baseada em tokens.
- Utilizar refresh tokens com mecanismos seguros de armazenamento.
- Proteger os ficheiros através de armazenamento privado.
- Implementar controlo de acesso por espaço.
- Validar permissões no backend.
- Impedir acesso a conteúdos de espaços não autorizados.

## Desempenho

- Implementar paginação nas listagens.
- Permitir carregamento progressivo de conteúdos.
- Gerar miniaturas para fotografias e vídeos.
- Evitar carregar ficheiros completos quando apenas é necessária uma pré-visualização.
- Considerar uploads directos para armazenamento externo.

## Disponibilidade

- Implementar tratamento de erros.
- Garantir integridade dos dados.
- Implementar backups da base de dados.
- Definir estratégias de recuperação de ficheiros.

## Compatibilidade

- Interface responsiva.
- Compatibilidade com navegadores modernos.
- Suporte para computadores e dispositivos móveis.
- Considerar ligações de Internet lentas.

# 6. Tecnologias

## Backend

| Tecnologia | Responsabilidade |
|---|---|
| Java 21+ | Linguagem principal |
| Spring Boot | Framework backend |
| Spring Security | Segurança e autenticação |
| Spring Data JPA | Persistência |
| Hibernate | ORM |
| PostgreSQL | Base de dados |
| Maven | Gestão de dependências |
| Bean Validation | Validação dos dados |
| JUnit 5 | Testes unitários |
| Mockito | Testes com dependências simuladas |

## Frontend

| Tecnologia | Responsabilidade |
|---|---|
| React | Interface |
| TypeScript | Tipagem estática |
| Vite | Ferramenta de desenvolvimento |
| Tailwind CSS | Estilização |
| Axios | Comunicação com a API |

## Armazenamento

**Supabase Storage**

Será utilizado para armazenar fotografias, vídeos e documentos.

A base de dados PostgreSQL guardará os metadados, enquanto os ficheiros serão armazenados no serviço de armazenamento.

O bucket deverá ser privado.

## Hospedagem

Arquitectura inicial proposta:

- Backend: Render.
- Frontend: Vercel.
- Base de dados: PostgreSQL gerido.
- Armazenamento: Supabase Storage.

Os custos e limites dos planos gratuitos deverão ser verificados antes da publicação.

# 7. Arquitectura do sistema

O DUOARA utilizará uma arquitectura cliente-servidor com API REST.

### Fluxo geral

Frontend React → API REST → Spring Boot → PostgreSQL

O armazenamento dos ficheiros será realizado através de um serviço externo.

### Responsabilidades

**Frontend**

- Apresentar a interface.
- Recolher dados.
- Gerir a navegação.
- Apresentar fotografias e vídeos.
- Consumir os endpoints da API.

**Backend**

- Autenticar utilizadores.
- Validar dados.
- Controlar permissões.
- Gerir espaços e participantes.
- Gerir memórias e álbuns.
- Processar operações relacionadas com ficheiros.
- Comunicar com o armazenamento externo.

**Base de dados**

- Armazenar utilizadores.
- Armazenar espaços e membros.
- Armazenar metadados dos ficheiros.
- Armazenar memórias.
- Armazenar relações e comentários.

# 8. Estrutura do backend

A organização deverá seguir uma arquitectura em camadas, separando responsabilidades.

```text
duoara-backend/
│
├── src/main/java/com/duoara/
│   │
│   ├── config/
│   ├── security/
│   ├── exception/
│   ├── common/
│   │
│   ├── auth/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── dto/
│   │   └── model/
│   │
│   ├── user/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── entity/
│   │   └── dto/
│   │
│   ├── space/
│   ├── invitation/
│   ├── media/
│   ├── album/
│   ├── memory/
│   ├── capsule/
│   ├── comment/
│   ├── favorite/
│   └── timeline/
│
├── src/main/resources/
│   ├── application.yml
│   └── db/migration/
│
└── pom.xml
```

Cada módulo deverá possuir responsabilidades bem definidas.

A título de exemplo, o módulo `media` será responsável pela gestão dos ficheiros e dos respectivos metadados.

# 9. Modelo de dados

A base de dados deverá utilizar PostgreSQL.

## 9.1. Tabelas principais

### users

| Campo | Tipo |
|---|---|
| id | UUID |
| name | VARCHAR |
| email | VARCHAR |
| password_hash | VARCHAR |
| profile_picture | VARCHAR |
| created_at | TIMESTAMP |
| updated_at | TIMESTAMP |

### spaces

| Campo | Tipo |
|---|---|
| id | UUID |
| name | VARCHAR |
| description | TEXT |
| owner_id | UUID |
| created_at | TIMESTAMP |

### space_members

| Campo | Tipo |
|---|---|
| id | UUID |
| space_id | UUID |
| user_id | UUID |
| role | VARCHAR |
| joined_at | TIMESTAMP |

### invitations

| Campo | Tipo |
|---|---|
| id | UUID |
| space_id | UUID |
| invited_email | VARCHAR |
| token_hash | VARCHAR |
| status | VARCHAR |
| expires_at | TIMESTAMP |
| created_at | TIMESTAMP |

### media

| Campo | Tipo |
|---|---|
| id | UUID |
| space_id | UUID |
| uploaded_by | UUID |
| original_name | VARCHAR |
| storage_key | VARCHAR |
| mime_type | VARCHAR |
| file_size | BIGINT |
| description | TEXT |
| captured_at | TIMESTAMP |
| created_at | TIMESTAMP |

### albums

| Campo | Tipo |
|---|---|
| id | UUID |
| space_id | UUID |
| created_by | UUID |
| title | VARCHAR |
| description | TEXT |
| cover_media_id | UUID |
| created_at | TIMESTAMP |

### album_media

| Campo | Tipo |
|---|---|
| id | UUID |
| album_id | UUID |
| media_id | UUID |
| added_at | TIMESTAMP |

### memories

| Campo | Tipo |
|---|---|
| id | UUID |
| space_id | UUID |
| created_by | UUID |
| title | VARCHAR |
| description | TEXT |
| event_date | DATE |
| location_name | VARCHAR |
| latitude | DECIMAL |
| longitude | DECIMAL |
| created_at | TIMESTAMP |

### memory_media

| Campo | Tipo |
|---|---|
| id | UUID |
| memory_id | UUID |
| media_id | UUID |
| added_at | TIMESTAMP |

### comments

| Campo | Tipo |
|---|---|
| id | UUID |
| user_id | UUID |
| media_id | UUID |
| memory_id | UUID |
| content | TEXT |
| created_at | TIMESTAMP |

Um comentário deverá estar associado a um ficheiro ou a uma memória, nunca aos dois simultaneamente.

### favorites

| Campo | Tipo |
|---|---|
| id | UUID |
| user_id | UUID |
| media_id | UUID |
| created_at | TIMESTAMP |

### time_capsules

| Campo | Tipo |
|---|---|
| id | UUID |
| space_id | UUID |
| created_by | UUID |
| title | VARCHAR |
| message | TEXT |
| unlock_at | TIMESTAMP |
| status | VARCHAR |
| created_at | TIMESTAMP |

### capsule_media

| Campo | Tipo |
|---|---|
| id | UUID |
| capsule_id | UUID |
| media_id | UUID |

## 9.2. Relacionamentos

- Um utilizador pode pertencer a vários espaços.
- Um espaço pode possuir vários participantes.
- Um espaço pode possuir vários ficheiros.
- Um espaço pode possuir vários álbuns.
- Um espaço pode possuir várias memórias.
- Uma memória pode conter vários ficheiros.
- Um ficheiro pode estar associado a várias memórias, caso essa funcionalidade seja permitida.
- Um álbum pode conter vários ficheiros.
- Um utilizador pode criar vários comentários.
- Um utilizador pode favoritar vários ficheiros.
- Uma cápsula pode conter vários ficheiros.

As relações entre entidades deverão respeitar o isolamento dos espaços.

# 10. API REST

A API deverá utilizar o prefixo:

`/api/v1`

## 10.1. Autenticação

| Método | Endpoint | Descrição |
|---|---|---|
| POST | /auth/register | Registar utilizador |
| POST | /auth/login | Iniciar sessão |
| POST | /auth/refresh | Renovar sessão |
| POST | /auth/logout | Terminar sessão |
| POST | /auth/forgot-password | Solicitar recuperação |
| POST | /auth/reset-password | Redefinir palavra-passe |

## 10.2. Utilizadores

| Método | Endpoint | Descrição |
|---|---|---|
| GET | /users/me | Consultar perfil |
| PUT | /users/me | Actualizar perfil |
| PUT | /users/me/password | Alterar palavra-passe |

## 10.3. Espaços

| Método | Endpoint | Descrição |
|---|---|---|
| POST | /spaces | Criar espaço |
| GET | /spaces | Listar espaços do utilizador |
| GET | /spaces/{id} | Consultar espaço |
| PUT | /spaces/{id} | Actualizar espaço |
| DELETE | /spaces/{id} | Eliminar espaço |
| GET | /spaces/{id}/members | Listar participantes |

## 10.4. Convites

| Método | Endpoint | Descrição |
|---|---|---|
| POST | /spaces/{id}/invitations | Criar convite |
| GET | /invitations/{token} | Consultar convite |
| POST | /invitations/{token}/accept | Aceitar convite |
| POST | /invitations/{token}/reject | Rejeitar convite |

## 10.5. Ficheiros

| Método | Endpoint | Descrição |
|---|---|---|
| POST | /spaces/{id}/media/upload-url | Solicitar autorização de upload |
| POST | /spaces/{id}/media/confirm | Confirmar upload |
| GET | /spaces/{id}/media | Listar conteúdos |
| GET | /media/{id} | Consultar conteúdo |
| GET | /media/{id}/download-url | Obter URL temporário |
| PUT | /media/{id} | Actualizar metadados |
| DELETE | /media/{id} | Eliminar conteúdo |

## 10.6. Memórias

| Método | Endpoint | Descrição |
|---|---|---|
| POST | /spaces/{id}/memories | Criar memória |
| GET | /spaces/{id}/memories | Listar memórias |
| GET | /memories/{id} | Consultar memória |
| PUT | /memories/{id} | Actualizar memória |
| DELETE | /memories/{id} | Eliminar memória |
| POST | /memories/{id}/media | Associar ficheiro |
| DELETE | /memories/{id}/media/{mediaId} | Remover ficheiro |

## 10.7. Álbuns

| Método | Endpoint | Descrição |
|---|---|---|
| POST | /spaces/{id}/albums | Criar álbum |
| GET | /spaces/{id}/albums | Listar álbuns |
| GET | /albums/{id} | Consultar álbum |
| PUT | /albums/{id} | Actualizar álbum |
| DELETE | /albums/{id} | Eliminar álbum |
| POST | /albums/{id}/media | Adicionar conteúdo |

## 10.8. Favoritos e comentários

| Método | Endpoint | Descrição |
|---|---|---|
| POST | /media/{id}/favorite | Adicionar favorito |
| DELETE | /media/{id}/favorite | Remover favorito |
| GET | /spaces/{id}/favorites | Listar favoritos |
| POST | /media/{id}/comments | Comentar conteúdo |
| GET | /media/{id}/comments | Listar comentários |
| DELETE | /comments/{id} | Eliminar comentário |

## 10.9. Cápsulas do tempo

| Método | Endpoint | Descrição |
|---|---|---|
| POST | /spaces/{id}/capsules | Criar cápsula |
| GET | /spaces/{id}/capsules | Listar cápsulas |
| GET | /capsules/{id} | Consultar cápsula |
| PUT | /capsules/{id} | Actualizar cápsula |
| POST | /capsules/{id}/media | Adicionar conteúdo |
| DELETE | /capsules/{id} | Eliminar cápsula |

# 11. Processo de upload de ficheiros

O upload deverá evitar que o backend tenha de receber e transmitir todos os ficheiros.

### Fluxo proposto

1. O utilizador selecciona um ficheiro no frontend.
2. O frontend solicita uma autorização de upload ao backend.
3. O backend valida a identidade, o espaço e as permissões.
4. O backend gera uma autorização temporária para o Supabase Storage.
5. O frontend envia o ficheiro directamente para o armazenamento.
6. O frontend informa o backend de que o upload terminou.
7. O backend valida o resultado e regista os metadados.
8. O conteúdo fica disponível para os participantes autorizados.

O sistema deverá considerar uploads incompletos, falhas de rede, ficheiros duplicados e limpeza de ficheiros órfãos.

# 12. Segurança e permissões

A privacidade é um requisito central do DUOARA.

## Regras principais

- Apenas utilizadores autenticados podem aceder aos espaços.
- Um utilizador só pode consultar espaços dos quais é membro.
- Um utilizador não pode consultar ficheiros de outro espaço.
- Os ficheiros deverão estar num bucket privado.
- Os URLs de acesso deverão possuir validade limitada.
- A autorização deverá ser validada no backend, não apenas no frontend.
- Os convites deverão utilizar tokens aleatórios e expiração.
- As palavras-passe nunca deverão ser armazenadas em texto simples.

## Modelo de permissões inicial

| Operação | Membro | Proprietário |
|---|---|---|
| Visualizar conteúdos | Sim | Sim |
| Publicar conteúdos | Sim | Sim |
| Criar memórias | Sim | Sim |
| Comentar | Sim | Sim |
| Favoritar | Sim | Sim |
| Editar perfil próprio | Sim | Sim |
| Gerir participantes | Não | Sim |
| Gerir espaço | Não | Sim |

O autor de uma publicação poderá editar ou eliminar os seus próprios conteúdos. O proprietário do espaço poderá ter permissões administrativas adicionais, de acordo com as regras finais.

# 13. Organização do frontend

O frontend será desenvolvido separadamente do backend.

Estrutura inicial:

```text
duoara-frontend/
│
├── src/
│   ├── components/
│   ├── pages/
│   ├── layouts/
│   ├── services/
│   ├── hooks/
│   ├── contexts/
│   ├── types/
│   ├── utils/
│   │
│   ├── modules/
│   │   ├── auth/
│   │   ├── dashboard/
│   │   ├── library/
│   │   ├── memories/
│   │   ├── albums/
│   │   ├── capsules/
│   │   ├── timeline/
│   │   └── settings/
│   │
│   └── App.tsx
│
└── package.json
```

## Áreas principais da interface

1. Dashboard.
2. Library.
3. Our Memories.
4. Albums.
5. Time Capsules.
6. Our Story.
7. Favorites.
8. Settings.

# 14. Estratégia de implementação

O desenvolvimento deverá ser realizado por etapas, começando pelo backend.

## Fase 1 — Preparação

- Criar o repositório.
- Configurar Spring Boot.
- Configurar Maven.
- Configurar PostgreSQL.
- Configurar variáveis de ambiente.
- Implementar tratamento global de erros.
- Configurar migrações com Flyway.

## Fase 2 — Autenticação

- Criar entidade User.
- Criar UserRepository.
- Implementar registo.
- Implementar login.
- Configurar Spring Security.
- Implementar gestão de tokens.
- Testar autenticação e autorização.

## Fase 3 — Espaços e participantes

- Criar entidades Space e SpaceMember.
- Implementar criação de espaços.
- Implementar convites.
- Implementar aceitação de convites.
- Implementar isolamento dos espaços.

## Fase 4 — Biblioteca digital

- Integrar Supabase Storage.
- Implementar autorização de upload.
- Implementar confirmação de upload.
- Implementar listagem.
- Implementar visualização.
- Implementar eliminação.
- Implementar URLs temporários.

## Fase 5 — Memórias e álbuns

- Implementar criação de memórias.
- Associar ficheiros às memórias.
- Implementar álbuns.
- Implementar associação de ficheiros.
- Implementar comentários.
- Implementar favoritos.

## Fase 6 — Funcionalidades avançadas

- Implementar cápsulas do tempo.
- Implementar linha temporal.
- Implementar pesquisa.
- Implementar retrospectivas.

## Fase 7 — Frontend

- Criar estrutura React.
- Implementar autenticação.
- Criar dashboard.
- Implementar biblioteca.
- Implementar memórias.
- Implementar álbuns.
- Implementar funcionalidades restantes.
- Integrar com a API.

## Fase 8 — Testes e publicação

- Testes unitários.
- Testes de integração.
- Testes de segurança.
- Testes de upload.
- Testes de permissões.
- Deploy do backend.
- Deploy do frontend.
- Configuração de domínio e HTTPS.

# 15. Testes

O backend deverá possuir testes para:

- Registo e autenticação.
- Renovação de sessão.
- Acesso não autorizado.
- Isolamento entre espaços.
- Gestão de participantes.
- Criação de memórias.
- Associação de ficheiros.
- Upload e download.
- Gestão de favoritos.
- Gestão de comentários.
- Abertura de cápsulas.

A regra mais importante a validar é que um utilizador nunca consiga aceder a conteúdos de um espaço ao qual não pertence, mesmo conhecendo o identificador do recurso.

# 16. Considerações futuras

Funcionalidades que poderão ser implementadas posteriormente:

- Pesquisa inteligente com IA.
- Reconhecimento e categorização automática de conteúdos.
- Pesquisa por pessoas, locais e acontecimentos.
- Mapa de memórias.
- Retrospectivas automáticas.
- Geração de livros digitais de memórias.
- Aplicação Android e iOS.
- Notificações.
- Partilha controlada de memórias específicas.

Estas funcionalidades não fazem parte da primeira versão obrigatória.

# 17. Definição da primeira versão — MVP

A primeira versão deverá concentrar-se nas funcionalidades essenciais:

1. Registo e autenticação.
2. Criação de espaço privado.
3. Convite de outro participante.
4. Biblioteca de fotografias e vídeos.
5. Upload e visualização de conteúdos.
6. Criação de memórias.
7. Associação de conteúdos às memórias.
8. Álbuns.
9. Comentários.
10. Favoritos.
11. Controlo de acesso e privacidade.

As cápsulas do tempo, IA e retrospectivas avançadas poderão ficar para versões posteriores.

# 18. Princípios de desenvolvimento

O desenvolvimento do DUOARA deverá respeitar os seguintes princípios:

- Separação de responsabilidades.
- Código organizado e legível.
- Arquitectura modular.
- Validação de dados no backend.
- Segurança desde a primeira versão.
- Testes durante o desenvolvimento.
- API documentada com OpenAPI/Swagger.
- Migrações versionadas da base de dados.
- Configurações sensíveis através de variáveis de ambiente.
- Nenhuma dependência do frontend para garantir segurança.

**Resultado esperado:** uma plataforma privada, escalável e segura, onde pessoas podem guardar conteúdos digitais, construir memórias partilhadas e preservar as suas histórias ao longo do tempo.