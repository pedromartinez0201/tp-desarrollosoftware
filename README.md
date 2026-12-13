# C@pital Humano — Trabajo Práctico de Implementación

Sistema web para la gestión de puestos, competencias, factores, preguntas, candidatos, evaluaciones y emisión de órdenes de mérito, desarrollado para la cátedra de **Desarrollo de Software** (UTN FRSF).

## Índice

1. [Arquitectura y stack tecnológico](#1-arquitectura-y-stack-tecnológico)
2. [Patrones de diseño implementados](#2-patrones-de-diseño-implementados)
3. [Ejecución con Docker (recomendado)](#3-ejecución-con-docker-recomendado)
4. [Ejecución local (sin Docker para backend y frontend)](#4-ejecución-local-sin-docker-para-backend-y-frontend)
5. [Configuración de la IA (CU033)](#5-configuración-de-la-ia-cu033)
6. [Datos iniciales y credenciales de prueba](#6-datos-iniciales-y-credenciales-de-prueba)
7. [Pruebas](#7-pruebas)
8. [Estado de los casos de uso](#8-estado-de-los-casos-de-uso)
9. [Endpoints por caso de uso](#9-endpoints-por-caso-de-uso)
10. [Diagramas de diseño](#10-diagramas-de-diseño)

## 1. Arquitectura y stack tecnológico

```text
tp-desarrollosoftware/
├── diagramas/                      # Diagramas de secuencia, DER y despliegue
└── capital-humano/
    ├── docker-compose.yml          # PostgreSQL, OpenLDAP, carga de LDAP, backend y frontend
    ├── .env.example                # Plantilla de variables de entorno (copiar como .env)
    ├── ldap/
    │   └── consultores.ldif        # Usuarios consultores de OpenLDAP
    ├── backend/                    # API REST en Spring Boot (Java 25)
    │   ├── src/main/java/ar/utn/frsf/disenio/capital_humano/
    │   │   ├── config/             # CORS, LDAP, IA y parámetros de negocio
    │   │   ├── controller/         # Controladores REST (/api/...)
    │   │   ├── dto/                # Objetos de transferencia de datos
    │   │   ├── exception/          # Manejo centralizado de errores (ProblemDetail)
    │   │   ├── factory/            # Creación de cuestionarios
    │   │   ├── ia/                 # Generadores de preguntas con IA (CU033)
    │   │   ├── mapper/             # Conversión entre entidades y DTOs
    │   │   ├── model/              # Entidades JPA
    │   │   │   └── estado/         # Estados del cuestionario (patrón State)
    │   │   ├── reporte/            # Generación del reporte de orden de mérito
    │   │   ├── repository/         # Acceso a datos (Spring Data JPA)
    │   │   ├── service/            # Lógica de negocio y auditoría
    │   │   │   ├── ldap/           # Autenticación contra LDAP (real y simulada)
    │   │   │   └── strategy/       # Reglas por tipo de pregunta (patrón Strategy)
    │   │   └── util/               # Generación de claves, texto, nombres de archivo
    │   ├── src/main/resources/
    │   │   ├── application.properties
    │   │   ├── application-ldap.properties
    │   │   └── data.sql            # Datos iniciales
    │   └── src/test/               # Tests con JUnit 5, Mockito y H2
    └── frontend/                   # Aplicación web en Next.js (TypeScript + Tailwind CSS)
        └── app/
            ├── (consultor)/        # Pantallas del consultor (requieren login)
            └── (publico)/          # Login y cuestionario del candidato
```

### Tecnologías utilizadas

| Capa | Tecnología |
| :--- | :--- |
| Backend | Java 25, Spring Boot 4.1, Spring Data JPA, Spring LDAP, Lombok, Maven |
| Base de datos | PostgreSQL 16 (H2 en memoria para los tests) |
| Autenticación | OpenLDAP (`osixia/openldap`) para consultores; documento + clave para candidatos |
| Frontend | Next.js 16, React 19, TypeScript, Tailwind CSS 4 |
| IA (CU033) | Google Gemini (plan gratuito) mediante su API compatible con OpenAI |
| Contenedores | Docker y Docker Compose |
| Testing | JUnit 5, Mockito, AssertJ, MockRestServiceServer |

## 2. Patrones de diseño implementados

1. **DAO:** interfaces de `repository/` (`PuestoRepository`, `CompetenciaRepository`, `FactorRepository`, `PreguntaRepository`, `OpcionRespuestaRepository`, `CandidatoRepository`, `EvaluacionRepository`, `CuestionarioRepository`, `ResultadoRepository`, `RegistroAuditoriaRepository`, entre otros). Desacoplan la persistencia de la lógica de negocio.
2. **DTO:** paquete `dto/` junto con los conversores de `mapper/` (`PuestoDTO`, `CompetenciaDTO`, `FactorDTO`, `PreguntaDTO`, `OpcionRespuestaDTO`, `CandidatoDTO`, `CuestionarioDTO`, `OrdenMeritoDTO`, `EstadisticaImportacionDTO`, entre otros). La API nunca expone entidades.
3. **State:** ciclo de vida del `Cuestionario` en `model/estado/`, con una clase por estado (`ActivoState`, `EnProcesoState`, `SinContestarState`, `IncompletoState`, `CompletoState`). Cada estado define qué transiciones son válidas y aplica las reglas de plazo (CU026 y CU032).
4. **Strategy:**
   - `service/strategy/`: validación de preguntas según su `TipoPregunta` (`EstrategiaEscala`, `EstrategiaVerdaderoFalso`, `EstrategiaOpcionMultiple`) al dar de alta o modificar preguntas.
   - `ia/GeneradorPreguntaIA`: generador real con IA (`GeneradorPreguntaApiIA`) o simulado (`GeneradorPreguntaSimulado`), elegido según haya o no API key (CU033).
5. **Factory:** `CuestionarioFactory` crea los cuestionarios de una evaluación y `EstadoCuestionarioFactory` crea el objeto de estado que corresponde a cada cuestionario.

## 3. Ejecución con Docker (recomendado)

Con Docker en ejecución, ubicarse en `capital-humano/` y ejecutar:

```bash
cp .env.example .env    # solo la primera vez; completar IA_API_KEY (ver sección 5)
docker compose up --build -d
```

### Servicios levantados

| Servicio | Contenedor | Puerto host | Descripción |
| :--- | :--- | :--- | :--- |
| `frontend` | `capital-humano-frontend` | `3000` | Interfaz web (`http://localhost:3000`) |
| `backend` | `capital-humano-backend` | `8080` | API REST (`http://localhost:8080/api`) |
| `db` | `capital-humano-db` | `5433` | PostgreSQL, base `capitalhumano` |
| `ldap` | `capital-humano-ldap` | `389` | OpenLDAP para el login de consultores |
| `ldap-seed` | `capital-humano-ldap-seed` | — | Carga `ldap/consultores.ldif` en el LDAP al iniciar |

> **Nota:** PostgreSQL se publica en el puerto `5433` del host para no chocar con una instalación local que use el `5432`. Dentro de la red de Docker sigue siendo `5432`.

Para detener todos los servicios:

```bash
docker compose down
```

Para reiniciar borrando los volúmenes (base de datos y LDAP) y recargar los datos desde cero:

```bash
docker compose down -v
docker compose up --build -d
```

> Las tablas se recrean y `data.sql` se vuelve a cargar **en cada arranque del backend** (`ddl-auto=create`). Los datos cargados a mano se pierden al reiniciar el backend.

### Problemas conocidos

- **El login de consultores responde 503 (Linux / Fedora):** puede ocurrir que `ldap-seed` no haya cargado los usuarios (por ejemplo, por SELinux). Se pueden cargar a mano:

  ```bash
  docker exec -i capital-humano-ldap ldapadd -x -H ldap://localhost:389 \
    -D "cn=admin,dc=capitalhumano,dc=local" -w admin < ldap/consultores.ldif
  ```

## 4. Ejecución local (sin Docker para backend y frontend)

### 4.1. Infraestructura

Levantar solo la base de datos con Docker. Para probar el login contra el LDAP real, levantar también `ldap` y `ldap-seed`:

```bash
docker compose up -d db               # mínimo
docker compose up -d db ldap ldap-seed   # con LDAP real
```

### 4.2. Backend

Desde `capital-humano/backend/`:

```bash
sh mvnw spring-boot:run
```

- En Windows PowerShell: `.\mvnw.cmd spring-boot:run`.
- `mvnw` no tiene permiso de ejecución en el repositorio. Por eso se invoca con `sh mvnw`, o bien se ejecuta una vez `chmod +x mvnw` y después `./mvnw`.
- Sin perfil, el backend usa un **LDAP simulado** con los usuarios de `application.properties` (`PMARTINEZ` y `TMORLIO`). Para usar el LDAP real: `sh mvnw spring-boot:run -Dspring-boot.run.profiles=ldap`.
- Para usar la IA, exportar antes las variables del `.env` (sección 5). Sin ellas, el CU033 usa el generador simulado.

El backend queda disponible en `http://localhost:8080`.

### 4.3. Frontend

Desde `capital-humano/frontend/` (requiere Node 22):

```bash
npm install    # solo la primera vez
npm run dev
```

La aplicación queda disponible en `http://localhost:3000`. Las llamadas a `/api/...` se redirigen al backend de `http://localhost:8080`; se puede cambiar con la variable `BACKEND_URL`.

## 5. Configuración de la IA (CU033)

El CU033 genera preguntas con **Google Gemini**, que tiene un plan gratuito. El backend usa la API compatible con OpenAI, así que también sirve para Groq u Ollama cambiando solo las variables.

1. Obtener una API key gratuita en [Google AI Studio](https://aistudio.google.com/apikey).
2. En `capital-humano/`, copiar `.env.example` como `.env` y completar la key:

   ```env
   IA_BASE_URL=https://generativelanguage.googleapis.com/v1beta/openai/
   IA_MODELO=gemini-3.5-flash-lite
   IA_API_KEY=tu_api_key
   ```

3. Reiniciar el backend (`docker compose up -d --build backend`).

> **Importante:** el archivo `.env` contiene la key y **nunca se sube al repositorio** (está en `.gitignore`). Solo se versiona `.env.example`.

- **Sin `IA_API_KEY`:** el sistema funciona igual, pero usa un generador simulado que no llama a ninguna IA.
- **Modelo recomendado:** `gemini-3.5-flash-lite` responde en 1–3 segundos. `gemini-2.5-flash` ya no está disponible para keys nuevas.
- **Si Gemini está saturado:** responde HTTP 503 y el sistema muestra el mensaje del flujo 4.A, "Ocurrió un error al comunicarse con el servicio de IA. Intente nuevamente más tarde". Suele resolverse reintentando a los pocos segundos.

## 6. Datos iniciales y credenciales de prueba

Al iniciar, el backend ejecuta `backend/src/main/resources/data.sql`, que carga:

- Puestos, competencias y factores asociados.
- Opciones de respuesta con sus ítems (las ponderaciones se definen por pregunta).
- Banco de preguntas activas por factor.
- Candidatos, evaluaciones, cuestionarios en distintos estados y resultados para el orden de mérito.

### Consultores (LDAP)

Se cargan desde `ldap/consultores.ldif`:

| Usuario | Contraseña |
| :--- | :--- |
| `PMARTINEZ` | `consultor123` |
| `TMORLIO` | `consultor456` |
| `DDIAZ` | `consultora789` |
| `ACAUSERO` | `consultor012` |
| `DFACCIOLI` | `consultora345` |
| `AMORETTI` | `consultor678` |

### Candidatos

Ingresan con tipo y número de documento más la clave de 8 caracteres generada en el CU025. Por ejemplo, el candidato Claudio Rodriguez (`DNI 22222222`) tiene un cuestionario `ACTIVO` con la clave `A1S2D3F4`.

## 7. Pruebas

Los tests están en `backend/src/test/java/ar/utn/frsf/disenio/capital_humano/` y son de dos tipos:

- **Unitarios con Mockito:** los repositorios se reemplazan por mocks.
- **De integración con `@SpringBootTest`:** usan el perfil `test` (H2 en memoria y los datos de `data.sql`), así que no necesitan PostgreSQL.

Desde `capital-humano/backend/`:

```bash
sh mvnw clean test                              # toda la suite
sh mvnw test -Dtest=PreguntaServiceGenerarIATest  # una clase en particular
```

| Clase de test | Caso de uso |
| :--- | :--- |
| `AuthServiceTest`, `AuthControllerTest`, `MockLdapAuthServiceTest` | CU001 — Autenticar usuario |
| `CandidatoServiceTest` | CU006 — Importar candidatos |
| `PuestoServiceTest` | CU008 / CU009 / CU011 / CU025 — Puestos y competencias evaluables |
| `CompetenciaServiceTest` | CU012 / CU013 / CU015 — Competencias |
| `FactorServiceTest` | CU016 / CU017 — Factores |
| `PreguntaServiceTest` | CU020 / CU021 / CU022 / CU023 — Preguntas |
| `OpcionRespuestaServiceTest`, `OpcionRespuestaRepositoryTest` | CU024 / CU029 — Opciones de respuesta |
| `CuestionarioServiceTest`, `CuestionarioEstadoTest` | CU025 / CU026 / CU032 — Cuestionarios y sus estados |
| `PreguntaServiceGenerarIATest`, `GeneradorPreguntaApiIATest`, `GeneradorPreguntaSimuladoTest` | CU033 — Generar pregunta con IA |
| `ClaveGeneratorTest`, `NombreArchivoUtilTest` | Utilidades |

## 8. Estado de los casos de uso

| CU | Nombre | Estado |
| :--- | :--- | :--- |
| CU001 | Autenticar usuario | ✅ Implementado |
| CU006 | Importar candidatos | ✅ Implementado |
| CU007 | Exportar resultados | ❌ No implementado |
| CU008 | Gestionar puestos o funciones | ✅ Implementado |
| CU009 | Dar de alta puesto o función | ✅ Implementado |
| CU010 | Modificar puesto o función | 🚧 Pantalla "En desarrollo" |
| CU011 | Dar de baja puesto o función | ✅ Implementado |
| CU012 | Gestión de competencias | ✅ Implementado |
| CU013 | Dar de alta competencia | ✅ Implementado |
| CU014 | Modificar competencia | 🚧 Pantalla "En desarrollo" |
| CU015 | Dar de baja competencia | ✅ Implementado |
| CU016 | Gestión de factores | ✅ Implementado |
| CU017 | Dar de alta factor | ✅ Implementado |
| CU018 | Modificar factor | 🚧 Pantalla "En desarrollo" |
| CU019 | Dar de baja factor | 🚧 Pantalla "En desarrollo" |
| CU020 | Gestionar preguntas | ✅ Implementado |
| CU021 | Dar de alta pregunta | ✅ Implementado |
| CU022 | Modificar pregunta | ✅ Implementado |
| CU023 | Dar de baja pregunta | ✅ Implementado |
| CU024 | Gestionar opciones de respuesta | ✅ Implementado |
| CU025 | Evaluar a candidato | ✅ Implementado |
| CU026 | Completar cuestionario | ✅ Implementado |
| CU027 | Emitir reporte comparativo | ❌ No implementado |
| CU028 | Emitir orden de mérito | ✅ Implementado |
| CU029 | Dar de alta opción de respuesta | ✅ Implementado |
| CU030 | Modificar opción de respuesta | 🚧 Pantalla "En desarrollo" |
| CU031 | Dar de baja opción de respuesta | 🚧 Pantalla "En desarrollo" |
| CU032 | Finalizar cuestionarios | ✅ Implementado (reglas de plazo dentro del cuestionario, sin endpoint propio) |
| CU033 | Generar pregunta con IA | ✅ Implementado (incluido desde el CU021) |

## 9. Endpoints por caso de uso

Base URL: `http://localhost:8080/api`

### CU001 — Autenticar usuario

- `GET /api/auth/estado` — Indica si los consultores se autentican contra el LDAP real (`LDAP`) o el simulado (`MOCK`).
- `POST /api/auth/login-consultor` — Autentica un consultor contra LDAP.
- `POST /api/auth/acceso-cuestionario` — Valida tipo y número de documento y clave de un candidato.
- `POST /api/cuestionario/{id}/validar-clave` — 3.A: el candidato ingresa la clave del cuestionario antes de completarlo.

### CU006 — Importar candidatos

- `POST /api/candidatos/importar` — Recibe un `.csv` separado por `;` (`multipart/form-data`) y procesa altas, actualizaciones y bajas lógicas.

### CU008 — Gestionar puestos o funciones

- `GET /api/puestos?codigo=&nombre=&empresa=` — Busca puestos. Sin filtros devuelve todos.

### CU009 — Dar de alta puesto o función

- `POST /api/puestos` — Da de alta un puesto con sus competencias requeridas y ponderaciones mínimas.

### CU011 — Dar de baja puesto o función

- `DELETE /api/puestos/{id}` — Baja lógica del puesto.

### CU012 — Gestión de competencias

- `GET /api/competencias?nombre=` — Busca competencias activas. Sin filtro devuelve todas.
- `GET /api/competencias/{competenciaId}/factores` — Factores de una competencia (usado por el CU017 y el CU021).

### CU013 — Dar de alta competencia

- `POST /api/competencias` — Crea una nueva competencia.

### CU015 — Dar de baja competencia

- `DELETE /api/competencias/{id}` — Baja de una competencia.

### CU016 — Gestión de factores

- `GET /api/factores?nombreFactor=&nombreCompetencia=` — Busca factores por nombre de factor y/o de competencia.

### CU017 — Dar de alta factor

- `POST /api/factores` — Da de alta un factor asociado a una competencia.

### CU020 — Gestionar preguntas

- `GET /api/preguntas?competencia=&factor=&nombre=` — Busca preguntas activas (exige al menos un criterio).
- `GET /api/preguntas/{id}` — Detalle de una pregunta.

### CU021 — Dar de alta pregunta

- `POST /api/preguntas` — Da de alta una pregunta con la ponderación de cada ítem.

### CU022 — Modificar pregunta

- `PUT /api/preguntas/{id}` — Modifica una pregunta y sus ponderaciones.

### CU023 — Dar de baja pregunta

- `DELETE /api/preguntas/{id}` — Baja lógica de una pregunta. Registra auditoría con el usuario del header `X-Usuario`.

### CU024 — Gestionar opciones de respuesta

- `GET /api/opciones-respuesta?nombre=` — Busca opciones de respuesta activas por nombre. Sin filtro devuelve todas.
- `GET /api/opciones-respuesta/activas` — Lista las opciones activas con sus ítems (usado por el CU021).

### CU025 — Evaluar a candidato

- `GET /api/puestos/{id}/competencias` — Competencias evaluables y no evaluables del puesto.
- `GET /api/evaluaciones/candidatos?apellido=&nombre=&numeroCandidato=` — Busca candidatos para evaluar.
- `POST /api/evaluaciones/verificar-activos` — Devuelve los candidatos elegidos que ya tienen un cuestionario activo o en proceso.
- `POST /api/evaluaciones/preparar` — Genera las claves de acceso sin guardar nada todavía.
- `POST /api/evaluaciones` — Registra la evaluación y crea los cuestionarios en estado `ACTIVO`.

### CU026 — Completar cuestionario

- `GET /api/cuestionario?numeroCandidato=` — Cuestionarios pendientes del candidato.
- `GET /api/cuestionario/instrucciones` — Texto de instrucciones.
- `GET /api/cuestionario/{id}` — Estado del cuestionario.
- `POST /api/cuestionario/{id}/iniciar` — Inicia o retoma el cuestionario y devuelve el bloque actual.
- `POST /api/cuestionario/{id}/bloques/{bloqueId}` — Guarda las respuestas del bloque. Al terminar el último bloque se calculan los puntajes.

### CU028 — Emitir orden de mérito

- `GET /api/informes/puestos?codigo=&nombre=&empresa=` — Busca puestos con cantidad de candidatos y evaluaciones.
- `GET /api/informes/puestos/{puestoId}/evaluaciones` — Evaluaciones de un puesto.
- `POST /api/informes/orden-merito` — Calcula el ranking de candidatos.
- `POST /api/informes/orden-merito/imprimir` — Genera el reporte del orden de mérito.

### CU029 — Dar de alta opción de respuesta

- `POST /api/opciones-respuesta` — Da de alta una opción de respuesta con sus ítems ordenados.

### CU033 — Generar pregunta con IA

- `POST /api/preguntas/generar-ia` — Recibe `{ "competenciaId", "factorId" }` y devuelve una pregunta sugerida (nombre, enunciado, descripción, opción de respuesta y ponderaciones). **No la registra**: los datos se cargan en la pantalla del CU021 para que el consultor los revise. Responde `400` si faltan datos y `503` si falla el servicio de IA.

## 10. Diagramas de diseño

Los diagramas de la entrega (diagramas de secuencia por caso de uso, DER y diagrama de despliegue) están en la carpeta `diagramas/` de la raíz del repositorio.
