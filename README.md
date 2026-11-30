# Pedidos360

Angular local + Cognito + API Gateway REST + Spring Boot en EC2.

El proyecto implementa CRUD de pedidos, autorización por scope y persistencia H2 en archivo.
La base comienza vacía. El frontend ya solicita los cuatro scopes: debes habilitarlos en Cognito antes de iniciar sesión.

**[Guía paso a paso: EC2, Cognito, API Gateway, CORS y pruebas](docs/CRUD-AWS-PASO-A-PASO.md)**

## Requisitos

Java 17 y Node.js compatible con Angular 22. Maven Wrapper está incluido.
Las dependencias Angular se instalan con `npm ci` dentro de pedidos360-front.

## Backend

```powershell
cd pedidos360-backend
.\mvnw.cmd package
java -jar target/pedidos360-backend-0.0.1-SNAPSHOT.jar
```

Puerto 8888. Todas las operaciones requieren un access token Cognito válido.
Sin token, GET devuelve 401. La validación JWT también se aplica al acceso directo a EC2.

| Método | Ruta | Scope (prefijo rs-api-pedidos/) |
|---|---|---|
| GET | /api/pedidos | pedidos-read |
| GET | /api/pedidos/{id} | pedidos-read |
| POST | /api/pedidos | pedidos-create |
| PUT | /api/pedidos/{id} | pedidos-update |
| DELETE | /api/pedidos/{id} | pedidos-delete |

Configuración en application.properties, sobreescribible con DB_URL, DB_USERNAME,
DB_PASSWORD, COGNITO_ISSUER, COGNITO_CLIENT_ID y FRONTEND_ORIGIN.
En EC2 usa una ruta absoluta para DB_URL. No borres data/ al actualizar el JAR.

## Frontend

```powershell
cd pedidos360-front
npm start
```

Abre http://localhost:4200. La API se configura en src/app/api.config.ts y Cognito en src/main.ts.
Por defecto consume API Gateway, aunque ejecutes también un backend local.
Los pedidos son compartidos entre usuarios autorizados; no hay separación por propietario ni roles.

## Kafka local

El entorno local mantiene RabbitMQ y agrega un clúster Kafka con tres nodos de
ZooKeeper, tres brokers y Kafka UI.

```powershell
docker compose -f infraestructura/docker-compose.yml up -d
docker compose -f infraestructura/docker-compose.yml ps
```

Kafka UI queda disponible en http://localhost:8080. Los brokers se exponen en
`localhost:9092`, `localhost:9093` y `localhost:9094`.

| Tópico | Particiones | Réplicas | Retención |
|---|---:|---:|---:|
| `pedidos.events.v1` | 3 | 3 | 7 días |
| `pedidos.analytics.v1` | 3 | 3 | 30 días |
| `pedidos.events.v1.DLT` | 3 | 3 | 14 días |
| `pedidos.analytics.v1.DLT` | 3 | 3 | 14 días |

Para crear los tópicos y probar el API de administración local:

```powershell
mvn -f kafka-admin-service/pom.xml spring-boot:run '-Dspring-boot.run.profiles=local'
Invoke-RestMethod http://localhost:8891/api/admin/kafka/topics
```

El CRUD de pedidos conserva la publicación existente en RabbitMQ y además
publica DTO JSON tipados en los dos tópicos Kafka. `auditoria-service` consume
con los grupos `auditoria-pedidos-v1` y `auditoria-analytics-v1`. Los errores
transitorios se reintentan dos veces; un payload definitivamente fallido se
publica en el tópico `.DLT` correspondiente.

| Método | Ruta | Operación |
|---|---|---|
| `POST` | `/api/admin/kafka/topics` | Crear tópico |
| `GET` | `/api/admin/kafka/topics` | Listar tópicos |
| `GET` | `/api/admin/kafka/topics/{name}` | Inspeccionar particiones, réplicas y configuración |
| `PATCH` | `/api/admin/kafka/topics/{name}/config` | Actualizar retención o `cleanup.policy` |
| `DELETE` | `/api/admin/kafka/topics/{name}` | Eliminar tópico |
| `GET` | `/api/admin/kafka/consumer-groups` | Listar grupos de consumidores |

```powershell
mvn -f auditoria-service/pom.xml spring-boot:run
docker exec kafka1 kafka-consumer-groups --bootstrap-server kafka1:29092 --describe --group auditoria-pedidos-v1
docker exec kafka1 kafka-consumer-groups --bootstrap-server kafka1:29092 --describe --group auditoria-analytics-v1
```

## Pruebas

```powershell
# Dentro de pedidos360-backend
.\mvnw.cmd test

# Dentro de pedidos360-front
npm run build
npm test -- --watch=false
```

Las pruebas automatizadas no llaman a AWS. La guía incluye la comprobación completa del despliegue.
