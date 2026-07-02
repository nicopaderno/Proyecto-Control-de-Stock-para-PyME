# Plan de Desarrollo — Sistema de Control de Stock

**Stack:** Kotlin · Compose for Desktop · Exposed ORM · SQLite · Koin · SendGrid  
**IDE:** IntelliJ IDEA Community · **Build:** Gradle (Kotlin DSL)

---

## Etapa 1 — Estructura del proyecto y configuración base

**Objetivo:** Tener el proyecto compilando con todas las dependencias, organizado en capas desde el día uno.

### Tareas
- [ ] Crear proyecto en IntelliJ: *New Project → Kotlin → Gradle (Kotlin DSL)*
- [ ] Configurar `build.gradle.kts` con dependencias:
  - `compose.desktop` (JetBrains Compose for Desktop)
  - `exposed-core`, `exposed-dao`, `exposed-jdbc` (Exposed ORM)
  - `sqlite-jdbc` (driver SQLite)
  - `koin-core` (inyección de dependencias)
  - `sendgrid-java` (cliente SendGrid)
  - `kotlinx-coroutines-core` (scheduler de alertas)
  - `junit5` + `mockk` (testing)
- [ ] Crear estructura de carpetas:

```
src/main/kotlin/
├── domain/
│   ├── model/          # Entidades: Product, StockMovement, Category
│   ├── repository/     # Interfaces: ProductRepository, MovementRepository
│   └── service/        # Interfaces: NotificationService, StockAlertService
├── application/
│   └── usecase/        # Un archivo por caso de uso
├── infrastructure/
│   ├── database/       # Implementaciones con Exposed (tablas, DAOs)
│   └── notification/   # SendGridNotificationService
├── presentation/
│   ├── screen/         # Una carpeta por pantalla
│   ├── viewmodel/      # Un ViewModel por pantalla
│   └── component/      # Componentes Compose reutilizables
└── di/
    └── AppModule.kt    # Módulos de Koin
```

- [ ] Configurar Koin en `main()` con módulo vacío (para ir agregando)
- [ ] Verificar que la app levanta y muestra una ventana en blanco

### Entregable
App vacía que compila, levanta una ventana y tiene todas las dependencias resueltas.

---

## Etapa 2 — Capa de dominio

**Objetivo:** Definir las entidades y contratos del negocio, sin ninguna dependencia externa.

### Tareas

#### Modelos
- [ ] `Product`: id, name, description, category, price, currentStock, minimumStock, unit
- [ ] `Category`: id, name
- [ ] `StockMovement`: id, productId, type (ENTRY / EXIT / ADJUSTMENT), quantity, reason, date
- [ ] `StockAlert`: id, productId, currentStock, minimumStock, sentAt

#### Interfaces de repositorios
- [ ] `ProductRepository`: `getAll()`, `getById()`, `save()`, `update()`, `delete()`, `getLowStock()`
- [ ] `MovementRepository`: `getAll()`, `getByProduct()`, `save()`
- [ ] `CategoryRepository`: `getAll()`, `save()`, `delete()`

#### Interfaces de servicios
- [ ] `NotificationService`: `sendLowStockAlert(products: List<Product>)`
- [ ] `StockAlertService`: `checkAndNotify()` (orquesta el chequeo completo)

#### Reglas de negocio (en las entidades o en un `DomainService`)
- [ ] Un producto no puede tener stock negativo
- [ ] Un movimiento de salida no puede superar el stock actual
- [ ] Stock mínimo debe ser ≥ 0

### Entregable
Capa de dominio completa, sin una sola importación de Exposed, SendGrid o Compose.

---

## Etapa 3 — Infraestructura: base de datos

**Objetivo:** Implementar la persistencia con Exposed + SQLite.

### Tareas

#### Tablas (Exposed DSL)
- [ ] `CategoriesTable`: id, name
- [ ] `ProductsTable`: id, name, description, categoryId (FK), price, currentStock, minimumStock, unit
- [ ] `StockMovementsTable`: id, productId (FK), type, quantity, reason, createdAt

#### Configuración de base de datos
- [ ] `DatabaseFactory.kt`: conectar a SQLite (`jdbc:sqlite:stock.db`), correr `SchemaUtils.createMissingTablesAndColumns()`
- [ ] Inicializar `DatabaseFactory` al arrancar la app (antes de Koin)

#### Implementaciones de repositorios
- [ ] `ExposedProductRepository` implementa `ProductRepository`
- [ ] `ExposedMovementRepository` implementa `MovementRepository`
- [ ] `ExposedCategoryRepository` implementa `CategoryRepository`
- [ ] Registrar las 3 implementaciones en el módulo de Koin

#### Tests de integración (opcionales pero recomendados)
- [ ] Usar una base SQLite en memoria (`:memory:`) para los tests
- [ ] Test: guardar y recuperar un producto
- [ ] Test: movimiento de salida actualiza el stock correctamente

### Entregable
Base de datos funcional. Podés verificarla con un `main()` de prueba que inserte y consulte datos.

---

## Etapa 4 — Casos de uso (Application layer)

**Objetivo:** Implementar toda la lógica de negocio orquestada, un archivo por caso de uso.

### Casos de uso a implementar

#### Productos
- [ ] `GetAllProductsUseCase`
- [ ] `GetProductByIdUseCase`
- [ ] `CreateProductUseCase` — valida que el nombre no esté duplicado
- [ ] `UpdateProductUseCase`
- [ ] `DeleteProductUseCase` — valida que no tenga movimientos asociados
- [ ] `GetLowStockProductsUseCase` — devuelve productos con stock < mínimo

#### Movimientos de stock
- [ ] `RegisterEntryUseCase` — suma stock al producto
- [ ] `RegisterExitUseCase` — resta stock, valida que no quede negativo
- [ ] `RegisterAdjustmentUseCase` — setea el stock a un valor absoluto
- [ ] `GetMovementHistoryUseCase`

#### Alertas
- [ ] `CheckLowStockAndNotifyUseCase` — usa `GetLowStockProductsUseCase` + `NotificationService`, evita mandar el mismo email dos veces seguidas

#### Categorías
- [ ] `GetAllCategoriesUseCase`
- [ ] `CreateCategoryUseCase`
- [ ] `DeleteCategoryUseCase`

#### Exportación
- [ ] `ExportStockReportUseCase` — genera CSV con el stock actual de todos los productos

### Tests unitarios
- [ ] Cada use case testeado con MockK (repositorios mockeados)
- [ ] Test: `RegisterExitUseCase` lanza excepción si stock insuficiente
- [ ] Test: `CheckLowStockAndNotifyUseCase` no llama a `NotificationService` si no hay productos bajo mínimo

### Entregable
Toda la lógica de negocio cubierta y testeada. La UI en esta etapa todavía no existe.

---

## Etapa 5 — Infraestructura: notificaciones por email

**Objetivo:** Implementar el envío de alertas vía SendGrid y el scheduler automático.

### Tareas

#### SendGrid
- [ ] Crear cuenta gratuita en sendgrid.com (100 emails/día)
- [ ] Generar API key y verificar un email remitente
- [ ] `SendGridNotificationService` implementa `NotificationService`:
  - Arma el cuerpo del email con la lista de productos bajo mínimo (nombre, stock actual, mínimo)
  - Llama a la API REST de SendGrid con el SDK oficial
- [ ] Guardar la API key en un archivo de configuración local (`config.properties`), fuera del control de versiones (agregar al `.gitignore`)

#### Scheduler
- [ ] `AlertScheduler.kt`:
```kotlin
fun start(useCase: CheckLowStockAndNotifyUseCase, intervalMinutes: Long = 30) {
    CoroutineScope(Dispatchers.IO).launch {
        while (isActive) {
            runCatching { useCase.execute() }
                .onFailure { /* loguear el error sin crashear */ }
            delay(intervalMinutes.minutes)
        }
    }
}
```
- [ ] Iniciar el scheduler en `main()` después de Koin
- [ ] El intervalo debe ser configurable desde `config.properties`

#### Logging
- [ ] Agregar `slf4j` + `logback` para loguear envíos de alertas y errores

### Entregable
Alertas automáticas funcionando. Podés probar bajando el stock mínimo de un producto y esperando el intervalo.

---

## Etapa 6 — UI con Compose for Desktop

**Objetivo:** Construir todas las pantallas conectadas a los casos de uso mediante ViewModels.

### Patrón por pantalla
Cada pantalla tiene: `Screen.kt` (Compose) + `ViewModel.kt` (estado + llamadas a use cases).

---

### 6.1 — Navegación y shell de la app

- [ ] `AppNavigation.kt`: enum de pantallas (`DASHBOARD`, `PRODUCTS`, `MOVEMENTS`, `SETTINGS`)
- [ ] `MainWindow.kt`: ventana principal con sidebar de navegación + área de contenido
- [ ] Sidebar con íconos y nombres de sección

---

### 6.2 — Dashboard

- [ ] `DashboardViewModel`: carga resumen al iniciar
- [ ] `DashboardScreen`:
  - Card: total de productos
  - Card: valor total del inventario
  - Card: productos bajo stock mínimo (con color rojo si hay alguno)
  - Tabla: top 5 productos con menor stock relativo

---

### 6.3 — ABM de Productos

- [ ] `ProductListScreen`: tabla con todos los productos, buscador por nombre, botones Editar / Eliminar
- [ ] `ProductFormScreen`: formulario para crear o editar (nombre, categoría, precio, stock actual, stock mínimo, unidad)
- [ ] `ProductViewModel`: maneja estado de lista, formulario, validaciones y errores
- [ ] Confirmación antes de eliminar

---

### 6.4 — Movimientos de Stock

- [ ] `MovementScreen`: 
  - Selector de producto
  - Selector de tipo (Entrada / Salida / Ajuste)
  - Campo de cantidad y motivo
  - Historial de movimientos con filtro por producto y fecha
- [ ] `MovementViewModel`: llama a `RegisterEntryUseCase`, `RegisterExitUseCase`, `RegisterAdjustmentUseCase`
- [ ] Mostrar error si la salida supera el stock disponible

---

### 6.5 — Configuración

- [ ] `SettingsScreen`:
  - Email destinatario de alertas
  - API key de SendGrid (campo enmascarado)
  - Intervalo de chequeo automático
  - Botón "Guardar" → persiste en `config.properties`
  - Botón "Exportar reporte CSV"

---

### Componentes reutilizables a extraer
- [ ] `DataTable` — tabla genérica con columnas configurables
- [ ] `ConfirmDialog` — diálogo de confirmación reutilizable
- [ ] `FormField` — campo de texto con label y mensaje de error
- [ ] `StatusBadge` — badge de color para estados (OK / Bajo mínimo / Sin stock)

### Entregable
App completamente funcional con todas las pantallas navegables.

---

## Etapa 7 — Pulido y empaquetado

**Objetivo:** Dejar la app lista para usar en producción.

### Tareas

#### Robustez
- [ ] Manejo global de errores (no crashear por errores de red o DB)
- [ ] Validaciones de formulario con mensajes claros
- [ ] Estados de carga (`isLoading`) en todas las pantallas con datos async

#### Empaquetado
- [ ] Configurar `compose.desktop` en Gradle para generar instalador:
```kotlin
compose.desktop {
    application {
        mainClass = "MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe)
            packageName = "ControlStock"
            packageVersion = "1.0.0"
        }
    }
}
```
- [ ] Correr `./gradlew packageMsi` → genera instalador `.msi` para Windows
- [ ] Verificar que el archivo `stock.db` se crea en una carpeta accesible (ej: `%APPDATA%/ControlStock/`)

#### Opcional pero recomendado
- [ ] Pantalla de carga al iniciar (mientras conecta la DB)
- [ ] Modo oscuro / claro (Compose lo soporta nativamente)
- [ ] Ícono de la aplicación en la barra de tareas

### Entregable
Instalador `.msi` funcional que cualquier persona puede instalar en Windows.

---

## Resumen de etapas

| # | Etapa | Enfoque | Duración estimada |
|---|-------|---------|----------|
| 1 | Estructura y configuración | Gradle, carpetas, dependencias |
| 2 | Dominio | Entidades, interfaces, reglas |
| 3 | Infraestructura DB | Exposed, SQLite, repositorios |
| 4 | Casos de uso | Lógica de negocio + tests |
| 5 | Notificaciones | SendGrid, scheduler, logging |
| 6 | UI Compose | Todas las pantallas y ViewModels |
| 7 | Pulido y empaquetado | Instalador MSI, robustez  |


---

## Reglas de clean code a mantener durante todo el proyecto

- Nombres descriptivos en inglés (código) — comentarios en el idioma que prefieras
- Funciones de menos de 20 líneas; si creció, extraer
- Un `ViewModel` no llama directamente a un repositorio — siempre pasa por un use case
- Sin lógica de negocio en las pantallas Compose (solo estado y eventos)
- Sin strings hardcodeados en la UI (usar constantes o recursos)
- Cada PR (o sesión de trabajo) deja los tests en verde
