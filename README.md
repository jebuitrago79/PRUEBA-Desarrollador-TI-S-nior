# API de Gestión de Pólizas — Módulo 2

API REST para la gestión de pólizas de arrendamiento (individuales y colectivas) y de sus
riesgos asociados. Implementa el alcance del **Módulo 2 – Prueba Técnica Práctica** sobre la
arquitectura definida en el Módulo 1.

---

## 1. Stack

| Componente | Versión | Motivo |
|---|---|---|
| Java | 17 | LTS, línea base de Spring Boot 4 |
| Spring Boot | 4.0.7 | Web MVC, Data JPA, Validation, Actuator |
| H2 | en memoria | Sin instalación previa: el evaluador clona y ejecuta |
| Maven Wrapper | 3.9.16 | No exige Maven instalado en la máquina |

---

## 2. Cómo ejecutar

Desde la raíz del proyecto (donde está `pom.xml`):

```bash
# Windows (PowerShell o CMD)
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

La aplicación queda disponible en `http://localhost:8080`.

Para compilar y ejecutar las pruebas:

```bash
.\mvnw.cmd clean test
```

Para generar el JAR ejecutable:

```bash
.\mvnw.cmd clean package
java -jar target\poliza-api-0.0.1-SNAPSHOT.jar
```

Recursos auxiliares:

- **Swagger UI: `http://localhost:8080/swagger-ui.html`** — la forma más rápida de probar la API
- Especificación OpenAPI: `http://localhost:8080/v3/api-docs`
- Consola H2: `http://localhost:8080/h2-console`
  (JDBC URL `jdbc:h2:mem:polizasdb`, usuario `sa`, contraseña vacía)
- Health check: `http://localhost:8080/actuator/health`

---

## 3. Seguridad

Todas las rutas exigen la cabecera:

```
x-api-key: 123456
```

Sin ella la API responde `401 Unauthorized`. Quedan exentas `/actuator/**` y `/h2-console/**`,
que son rutas de operación y diagnóstico, no del contrato de negocio.

La llave y el nombre de la cabecera se configuran en `application.yaml`
(`app.security.api-key`, `app.security.api-key-header`).

---

## 4. Endpoints

Todos bajo el prefijo `/api/v1`. La versión va en la ruta para que sea visible en logs,
tableros y configuraciones sin inspeccionar cabeceras.

| # | Método | Ruta | Descripción |
|---|---|---|---|
| 1 | GET | `/api/v1/polizas?tipo={tipo}&estado={estado}` | Lista pólizas. Ambos filtros son opcionales |
| 2 | GET | `/api/v1/polizas/{id}/riesgos` | Riesgos de una póliza |
| 3 | POST | `/api/v1/polizas/{id}/renovar` | Ajusta canon y prima por IPC; estado → `RENOVADA` |
| 4 | POST | `/api/v1/polizas/{id}/cancelar` | Cancela la póliza y todos sus riesgos |
| 5 | POST | `/api/v1/polizas/{id}/riesgos` | Agrega un riesgo. Solo pólizas colectivas |
| 6 | POST | `/api/v1/riesgos/{id}/cancelar` | Cancela un riesgo puntual |
| — | POST | `/core-mock/evento` | Mock del servicio de edición del CORE |

Valores válidos: `tipo` ∈ {`INDIVIDUAL`, `COLECTIVA`} · `estado` ∈ {`VIGENTE`, `RENOVADA`, `CANCELADA`}

---

## 5. Ejemplos de consumo

Una API REST no tiene interfaz propia: devuelve JSON para que lo consuma otro programa. Para
probarla hay tres caminos, y el primero es el más cómodo.

### 5.1 Swagger UI (recomendado)

Con la aplicación arriba, abra `http://localhost:8080/swagger-ui.html`.

1. Pulse **Authorize** (arriba a la derecha).
2. Escriba `123456` y confirme. La llave queda aplicada a todas las operaciones.
3. Despliegue cualquier endpoint → **Try it out** → **Execute**.

La página se sirve sin exigir la API key —es documentación, no datos—, pero las peticiones que
lanza sí la envían. Sin el paso 2, toda ejecución responde `401`.

### 5.2 Linux / macOS / Git Bash

```bash
API=http://localhost:8080/api/v1
KEY="x-api-key: 123456"

# 1. Listar todas las pólizas
curl -H "$KEY" "$API/polizas"

# 1b. Filtrar por tipo y estado (ambos opcionales)
curl -H "$KEY" "$API/polizas?tipo=COLECTIVA&estado=VIGENTE"

# 2. Riesgos de una póliza
curl -H "$KEY" "$API/polizas/3/riesgos"

# 3. Renovar con el IPC configurado (5,32 %)
curl -X POST -H "$KEY" "$API/polizas/1/renovar"

# 3b. Renovar con un IPC puntual
curl -X POST -H "$KEY" -H "Content-Type: application/json" \
     -d '{"ipc": 0.08}' "$API/polizas/1/renovar"

# 4. Cancelar una póliza (cancela también sus riesgos)
curl -X POST -H "$KEY" "$API/polizas/4/cancelar"

# 5. Agregar un riesgo a una colectiva
curl -X POST -H "$KEY" -H "Content-Type: application/json" \
     -d '{"documentoArrendatario":"1030405060","nombreArrendatario":"Carlos Mejia",
          "direccionInmueble":"Calle 100 # 15-20","canonMensual":1400000}' \
     "$API/polizas/3/riesgos"

# 6. Cancelar un riesgo puntual
curl -X POST -H "$KEY" "$API/riesgos/3/cancelar"

# Mock del CORE (la API lo invoca sola; esto es solo para verlo aislado)
curl -X POST -H "$KEY" -H "Content-Type: application/json" \
     -d '{"evento":"ACTUALIZACION","polizaId":555}' \
     "http://localhost:8080/core-mock/evento"
```

### 5.3 Windows PowerShell

Windows PowerShell 5.1 no escapa las comillas al pasar argumentos a un ejecutable nativo:
`curl.exe -d '{"ipc":0.08}'` llega al servidor como `{ipc:0.08}` y la API responde `400`.
Use Swagger UI (5.1) o `Invoke-RestMethod`, que no tienen ese problema:

```powershell
$api     = "http://localhost:8080/api/v1"
$cabecera = @{ "x-api-key" = "123456" }

# 1. Listar / filtrar
Invoke-RestMethod "$api/polizas" -Headers $cabecera | Format-Table
Invoke-RestMethod "$api/polizas?tipo=COLECTIVA&estado=VIGENTE" -Headers $cabecera

# 2. Riesgos de una póliza
Invoke-RestMethod "$api/polizas/3/riesgos" -Headers $cabecera | Format-Table

# 3. Renovar
Invoke-RestMethod "$api/polizas/1/renovar" -Method Post -Headers $cabecera

# 3b. Renovar con IPC puntual
Invoke-RestMethod "$api/polizas/1/renovar" -Method Post -Headers $cabecera `
  -ContentType "application/json" -Body '{"ipc": 0.08}'

# 4. Cancelar una póliza
Invoke-RestMethod "$api/polizas/4/cancelar" -Method Post -Headers $cabecera

# 5. Agregar un riesgo a una colectiva
$riesgo = @{
  documentoArrendatario = "1030405060"
  nombreArrendatario    = "Carlos Mejia"
  direccionInmueble     = "Calle 100 # 15-20"
  canonMensual          = 1400000
} | ConvertTo-Json
Invoke-RestMethod "$api/polizas/3/riesgos" -Method Post -Headers $cabecera `
  -ContentType "application/json" -Body $riesgo

# 6. Cancelar un riesgo
Invoke-RestMethod "$api/riesgos/3/cancelar" -Method Post -Headers $cabecera
```

Si prefiere `curl.exe`, pase el cuerpo desde un archivo:
`curl.exe -X POST -H "x-api-key: 123456" -H "Content-Type: application/json" --data-binary "@riesgo.json" "$api/polizas/3/riesgos"`

---

## 6. Reglas de negocio implementadas

| Regla | Dónde vive |
|---|---|
| Una póliza individual solo puede tener 1 riesgo | `TipoPoliza.maxRiesgosActivos()` + `Poliza.agregarRiesgo` |
| No se puede renovar una póliza cancelada | `Poliza.renovar` |
| La cancelación de una póliza cancela todos sus riesgos | `Poliza.cancelar` |
| Agregar riesgo exige validar el tipo de póliza | `RiesgoService.agregarRiesgoAColectiva` |
| Renovar ajusta canon y prima por IPC | `Poliza.renovar` + `Riesgo.ajustarCanonPorIpc` |
| `prima = canon mensual × meses de vigencia` | `Poliza.recalcularCanonYPrima` |
| Toda acción que modifica estado se registra en el CORE | `PolizaService` / `RiesgoService` → `ServicioEdicionCore` |

Reglas adicionales derivadas del modelo, no exigidas literalmente por el enunciado:

- No se puede renovar una póliza sin riesgos activos (daría una prima de cero).
- No se pueden agregar riesgos a una póliza cancelada.
- El canon de la póliza es la suma del canon de sus riesgos activos: agregar o cancelar un
  riesgo recalcula canon y prima. La cancelación de la **póliza** es la excepción deliberada,
  porque conserva los valores históricos con los que se emitió.

---

## 7. Estructura del proyecto

```
src/main/java/com/seguros/polizas
├── config/            CoreClientConfig — RestClient con timeouts explícitos
├── domain/            Poliza, Riesgo, enums y excepciones de negocio
│   └── exception/     ReglaNegocio, RecursoNoEncontrado, IntegracionCore
├── infrastructure/
│   └── core/          CoreEdicionRestAdapter — adaptador del puerto hacia el CORE
├── repository/        PolizaRepository, RiesgoRepository (Spring Data JPA)
├── security/          ApiKeyFilter
├── service/           PolizaService, RiesgoService
│   └── port/          ServicioEdicionCore — puerto de salida
└── web/               Controladores, DTOs y GlobalExceptionHandler
    └── dto/
```

Las dependencias apuntan hacia el dominio: `Poliza` y `Riesgo` no conocen JSON, ni HTTP, ni el
contrato del CORE. Por eso las reglas se prueban sin levantar base de datos ni servidor.

---

## 8. Modelo de datos

```
POLIZA                              RIESGO
------                              ------
id                    (PK)          id                     (PK)
numero_poliza         (unique)      poliza_id              (FK → POLIZA)
tipo                                documento_arrendatario
estado                              nombre_arrendatario
vigencia_inicio                     direccion_inmueble
vigencia_fin                        canon_mensual
meses_vigencia                      estado
canon_mensual                       fecha_inclusion
prima                               fecha_cancelacion
numero_renovaciones
```

`POLIZA 1 —— * RIESGO`. La cardinalidad por tipo (individual = 1) se aplica como invariante del
agregado, no como restricción de esquema, porque depende del estado de los riesgos: un riesgo
cancelado no consume el cupo.

---

## 9. Integración con el CORE

El enunciado exige que toda acción que modifique estados consuma el servicio agnóstico de edición
publicado por la capa media en WebLogic. Aquí:

1. El servicio de negocio depende del **puerto** `ServicioEdicionCore`, no de HTTP.
2. `CoreEdicionRestAdapter` implementa el puerto y publica el evento
   `{"evento": "...", "polizaId": N}` contra `POST /core-mock/evento`.
3. El mock deja constancia en el log de que la operación se intentó enviar:

```
[CORE-MOCK] Operación recibida en el servicio de edición | evento=RENOVACION_POLIZA polizaId=1
```

La llamada ocurre **dentro de la transacción**: si el CORE no confirma, la excepción propaga, la
transacción revierte y la API responde `502`. Es la aplicación del criterio del Módulo 1 —el CORE
es el sistema de registro—: preferimos rechazar la operación antes que dejar los dos sistemas
divergentes. Las llamadas tienen timeout de conexión (2 s) y de lectura (3 s); una integración sin
límite de tiempo acumula hilos bloqueados y termina tumbando el servicio propio, no el ajeno.

Cambiar el mock por el WebLogic real es apuntar `app.core.mock-url` a la nueva URL, o escribir un
adaptador SOAP: ni el dominio ni los servicios cambian.

---

## 10. Manejo de errores

Todas las respuestas de error usan `ProblemDetail` (RFC 7807):

```json
{
  "type": "about:blank",
  "title": "Regla de negocio incumplida",
  "status": 409,
  "detail": "No se puede renovar la póliza POL-IND-0002 porque está CANCELADA",
  "instance": "/api/v1/polizas/2/renovar"
}
```

| Código | Cuándo | Ejemplo |
|---|---|---|
| 200 / 201 | Operación exitosa | 201 al agregar un riesgo |
| 400 | Datos inválidos o parámetro mal escrito | `canonMensual` ausente, `tipo=individual` en minúscula |
| 401 | Falta o es inválida la `x-api-key` | — |
| 404 | El id no existe | `GET /polizas/999/riesgos` |
| 409 | Regla de negocio incumplida | Renovar una póliza cancelada |
| 502 | El CORE no confirmó la operación | Servicio de edición caído |

La traducción está centralizada en `GlobalExceptionHandler`: los controladores no tienen `try/catch`.

---

## 11. Datos de prueba

`src/main/resources/data.sql` carga al arranque:

| id | Número | Tipo | Estado | Riesgos | Sirve para probar |
|---|---|---|---|---|---|
| 1 | POL-IND-0001 | INDIVIDUAL | VIGENTE | 1 activo | Renovación; rechazo al agregar un 2.º riesgo |
| 2 | POL-IND-0002 | INDIVIDUAL | CANCELADA | 1 cancelado | Rechazo de renovación (409) |
| 3 | POL-COL-0001 | COLECTIVA | VIGENTE | 3 activos | Agregar y cancelar riesgos |
| 4 | POL-COL-0002 | COLECTIVA | RENOVADA | 2 activos | Cancelación en cascada |

Los riesgos quedan con ids 1 a 7 en ese orden. Como la base es en memoria, cada reinicio
restaura este estado.

---

## 12. Pruebas

```bash
.\mvnw.cmd test
```

- `PolizaTest` — reglas de negocio del enunciado, sin Spring ni base de datos.
- `PolizaApiApplicationTests` — arranque del contexto completo, incluido el esquema y `data.sql`.

---

## 13. Problemas frecuentes

| Síntoma | Causa | Solución |
|---|---|---|
| `Web server failed to start. Port 8080 was already in use` | Otra instancia quedó viva | `netstat -ano \| findstr :8080` y `taskkill /PID <pid> /F`, o arrancar con `--server.port=8081` |
| `mvnw no se reconoce como un comando` | Se ejecutó desde otra carpeta o sin `.\` | Sitúese donde está `pom.xml` y use `.\mvnw.cmd` |
| `JAVA_HOME not found` / `Unsupported class file major version` | JDK ausente o inferior a 17 | `java -version` debe reportar 17 o superior |
| `401` con la llave puesta | El nombre de la cabecera no coincide | Debe ser exactamente `x-api-key`, sin espacios alrededor del valor |
| `400 "El JSON enviado no se pudo interpretar"` en PowerShell | PowerShell 5.1 elimina las comillas del `-d` | Use Swagger UI, `Invoke-RestMethod` o `--data-binary "@archivo.json"` (ver 5.1 y 5.3) |
| Swagger UI responde `401` al ejecutar | No se pulsó **Authorize** | Ingrese la llave `123456` en Authorize antes de ejecutar |
| La página de Swagger no carga (`401`) | El filtro de API key no exime sus rutas | `RUTAS_EXENTAS` en `ApiKeyFilter` debe incluir `/swagger-ui` y `/v3/api-docs` |
| `415 Unsupported Media Type` | Falta `Content-Type: application/json` | Agregue la cabecera en los POST con cuerpo |
| `502 Error de integración con el CORE` | El mock no responde | Verifique que `app.core.mock-url` apunte al puerto en que arrancó la aplicación |
| Los datos vuelven al estado inicial | H2 es en memoria | Es el comportamiento esperado: cada reinicio recarga `data.sql` |
| La consola H2 no muestra las tablas | JDBC URL equivocada | Debe ser `jdbc:h2:mem:polizasdb`, usuario `sa`, sin contraseña |
| Acentos rotos en la consola de Windows | Página de códigos del terminal | Cosmético; `chcp 65001` antes de ejecutar lo corrige |

---

## 14. Alcance

Se implementó lo que pide el Módulo 2, más Swagger UI como apoyo para revisar y probar la API sin
herramientas externas. Elementos del Módulo 1 que **no** entran aquí y por qué:

- **Paginación** en el listado: el enunciado pide listar por tipo y estado; con el volumen de datos
  de prueba, paginar solo añadiría ruido al contrato.
- **Broker de mensajes y Transactional Outbox**: el Módulo 2 pide un mock síncrono que registre en
  logs. El puerto `ServicioEdicionCore` deja el cambio preparado: publicar en un broker sería otro
  adaptador.
- **Proceso programado de renovación**: aquí la renovación se dispara por endpoint, como se pide.
- **API Gateway y Spring Security**: el requisito es una API key estática; en la arquitectura
  objetivo la autenticación vive en el gateway.
