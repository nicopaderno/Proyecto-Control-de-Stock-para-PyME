# Control de Stock

Proyecto base en Kotlin con Compose Desktop, Koin, Exposed, SQLite y SendGrid.

## Etapas completadas

### Etapa 1 - Estructura y Configuración
- Configuración de Gradle y dependencias
- Estructura inicial del proyecto
- Ventana de Compose Desktop con Koin

### Etapa 2 - Capa de Dominio
- Modelos: Product, Category, StockMovement, StockAlert
- Interfaces de repositorios y servicios
- Validaciones y reglas de negocio

### Etapa 3 - Infraestructura BD
- Tablas Exposed + SQLite
- Repositorios CRUD
- Persistencia local en `stock.db`

### Etapa 4 - Casos de Uso
- 15 use cases cubriendo toda la lógica de negocio
- Tests unitarios con MockK
- Inyección de dependencias con Koin

### Etapa 5 - Reporte Semanal por Email
- SendGrid para envío de reportes semanales automáticos por email
- Scheduler automático: envía reporte cada domingo a las 8:00 AM (configurable)
- Reporte incluye:
  - **Ventas de la semana**: cantidad de unidades vendidas por producto
  - **Stock bajo**: productos por debajo del umbral mínimo
- Logging con SLF4J + Logback
- **Sin alertas automáticas**: solo reporte semanal

### Etapa 6 - UI con Compose for Desktop (Fase 1)
- Navegación con sidebar
- Dashboard con resumen de inventario
- Componentes reutilizables (Cards, Badges)
- Pantalla principal funcional
- Temas con Material3

### Etapa 6 - Fase 2: ABM de Productos y Movimientos
- **ProductListScreen**: Listar, crear, editar y eliminar productos
- **ProductFormScreen**: Formulario para crear/editar productos
- **ProductViewModel**: Gestiona estado y operaciones CRUD
- **MovementScreen**: Historial de movimientos de stock
- **MovementViewModel**: Carga y registra movimientos
- **FormComponents**: FormField, ConfirmDialog reutilizables
- Material3 completo con tema claro

## Configuración

### config.properties
Crea un archivo `config.properties` en la raíz del proyecto para habilitar el reporte semanal:

```ini
# Configuración de SendGrid (obligatorio para reporte semanal)
sendgrid.api.key=SG.tu_api_key_aqui
alert.email.recipient=tu_email@example.com

# Reporte semanal - Día y hora de envío
# Día: MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY
weekly.report.day.of.week=SUNDAY
weekly.report.hour=8
weekly.report.minute=0
```

**Nota:** El archivo `config.properties` está en `.gitignore` por seguridad.

### Obtener API Key de SendGrid

1. Crea una cuenta gratuita en [sendgrid.com](https://sendgrid.com)
2. Ve a **Settings > API Keys** y genera una nueva
3. Verifica un email remitente en **Settings > Sender Authentication**
4. Copia la API key en tu `config.properties`

### Cambiar horario del reporte

Edita `config.properties` para personalizar día y hora:

```ini
# Enviar reporte el viernes a las 17:30
weekly.report.day.of.week=FRIDAY
weekly.report.hour=17
weekly.report.minute=30
```

## Características

- ✅ Stock puede ser negativo
- ✅ Persistencia local en SQLite
- ✅ Validación de duplicados en productos
- ✅ **Reporte semanal automático por email** (domingo 8 AM por defecto)
  - Resumen de ventas de la semana
  - Productos con stock bajo
  - Formato HTML profesional
- ✅ **UI Completa con Compose Desktop**
  - 🏠 Dashboard: resumen de inventario
  - 📋 ABM de Productos: crear, editar, eliminar
  - 📦 Historial de Movimientos
  - Componentes reutilizables (Cards, FormFields)
  - Tema Material3
- ✅ Logging completo de operaciones
- ✅ Arquitectura limpia (Clean Code + SOLID)
- ✅ **Sin alertas automáticas**: solo reporte semanal

## Ejecutar

### Tests
```powershell
./gradlew test
```

### App Desktop
```powershell
./gradlew run
```

Se abrirá la app con:
- 🏠 **Dashboard**: Resumen de inventario (total productos, valor total, stock bajo)
- 📋 **Productos**: Listar, crear, editar y eliminar productos
- 📦 **Movimientos**: Historial completo de movimientos
- ⚙️ **Configuración**: (próximamente)

## Usar la App

### 1. Dashboard
- Ver resumen rápido del inventario
- Identificar productos con stock bajo

### 2. Productos
- Presiona "+ Nuevo" para crear producto
- Completa: Nombre, Descripción, Precio, Stock Actual, Stock Mínimo, Unidad
- Edita o elimina productos existentes

### 3. Movimientos
- Visualiza historial de todas las operaciones
- Tipo (Entrada, Salida, Ajuste), Cantidad, Motivo, Fecha

### 4. Email Semanal
- Recibe reporte automático los domingos a las 8 AM
- Configura en `config.properties`

## Estructura de la UI

### Pantallas Implementadas
- `MainWindow.kt` - Shell principal con sidebar
- `DashboardScreen.kt` - Resumen de inventario
- `ProductListScreen.kt` - ABM de productos
- `MovementScreen.kt` - Historial de movimientos
- `PlaceholderScreen` - Configuración (próximamente)

### Componentes
- `Cards.kt` - `InfoCard`, `StatusBadge`
- `FormComponents.kt` - `FormField`, `ConfirmDialog`

### ViewModels
- `DashboardViewModel` - Carga datos del dashboard
- `ProductViewModel` - CRUD completo de productos
- `MovementViewModel` - Historial de movimientos

## Logs

Los logs se guardan en:
- **Consola**: salida en tiempo real
- **Archivo**: `stock.log` (rotado automáticamente)

