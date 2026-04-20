# 🛒 API CRUD de Productos — Spring Boot + PostgreSQL

API REST con operaciones CRUD completas, desplegada con GitHub Actions.

## 📋 Endpoints

| Método | URL | Descripción |
|--------|-----|-------------|
| GET | `/api/productos` | Listar todos los productos |
| GET | `/api/productos/{id}` | Obtener un producto por ID |
| GET | `/api/productos/buscar?nombre=xxx` | Buscar por nombre |
| POST | `/api/productos` | Crear nuevo producto |
| PUT | `/api/productos/{id}` | Actualizar producto completo |
| DELETE | `/api/productos/{id}` | Eliminar producto |

---

## ⚙️ Configuración local

### Requisitos
- Java 17+
- Maven 3.8+
- PostgreSQL 14+ (o Docker)

### 1. Crear la base de datos

```sql
CREATE DATABASE productos_db;
```

### 2. Configurar variables de entorno (opcional)

```bash
export DB_URL=jdbc:postgresql://localhost:5432/productos_db
export DB_USER=postgres
export DB_PASSWORD=tu_password
```

O edita directamente `src/main/resources/application.properties`.

### 3. Ejecutar la aplicación

```bash
mvn spring-boot:run
```

La API estará disponible en: `http://localhost:8080`

---

## 🧪 Ejecutar Tests

```bash
# Todos los tests (usa H2 en memoria, no requiere PostgreSQL)
mvn test -Dspring.profiles.active=test

# Solo compilar sin tests
mvn clean package -DskipTests
```

---

## 🔬 Probar la API con curl

### Crear un producto
```bash
curl -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Laptop Dell XPS",
    "descripcion": "Laptop para programadores",
    "precio": 1299.99,
    "stock": 10
  }'
```

### Listar todos
```bash
curl http://localhost:8080/api/productos
```

### Obtener por ID
```bash
curl http://localhost:8080/api/productos/1
```

### Actualizar
```bash
curl -X PUT http://localhost:8080/api/productos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Laptop Dell XPS 15",
    "descripcion": "Actualizada",
    "precio": 1499.99,
    "stock": 8
  }'
```

### Buscar por nombre
```bash
curl "http://localhost:8080/api/productos/buscar?nombre=Dell"
```

### Eliminar
```bash
curl -X DELETE http://localhost:8080/api/productos/1
```

---

## 🚀 GitHub Actions — CI/CD

El workflow en `.github/workflows/deploy.yml` ejecuta 3 jobs automáticamente:

1. **test** — Ejecuta los 7 tests con H2 en memoria
2. **build** — Compila el JAR de producción
3. **deploy** — Se activa solo en push a `main`

### Secrets necesarios para deploy real

Ir a: `Settings → Secrets and variables → Actions → New repository secret`

| Secret | Descripción |
|--------|-------------|
| `SSH_PRIVATE_KEY` | Clave privada SSH para acceder al servidor |
| `SERVER_HOST` | IP o dominio del servidor |
| `SERVER_USER` | Usuario SSH del servidor |

---

## 📦 Estructura del proyecto

```
src/
├── main/
│   ├── java/com/api/productos/
│   │   ├── ProductosApplication.java
│   │   ├── controller/ProductoController.java
│   │   ├── model/Producto.java
│   │   ├── repository/ProductoRepository.java
│   │   ├── service/ProductoService.java
│   │   └── exception/
│   │       ├── ProductoNotFoundException.java
│   │       └── GlobalExceptionHandler.java
│   └── resources/
│       ├── application.properties
│       └── application-test.properties
└── test/
    └── java/com/api/productos/
        └── ProductoControllerTest.java   ← 7 tests de integración
```
