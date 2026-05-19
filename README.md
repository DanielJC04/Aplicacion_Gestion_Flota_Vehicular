# Sistema de Gestión de Flota de Vehículos

## Descripción General

Sistema completo de gestión de flota de vehículos desarrollado en Java, implementando múltiples patrones de diseño avanzados. Incluye interfaz moderna con JavaFX, gestión de mantenimientos, seguros, histórico de kilometraje, y alertas automáticas.

## Características Principales

### 1. **Gestión de Vehículos**
- Registro detallado de vehículos con todas las especificaciones
- Clasificación por tipos: Particular, Carga, Transporte
- Control de estado: Activo, Inactivo, Mantenimiento
- Almacenamiento de fotos en Base64
- Histórico completo de cambios

### 2. **Entidades del Sistema**
- **Vehículos**: Datos técnicos completos
- **Marcas y Modelos**: Catálogo de marcas y modelos
- **Propietarios**: Información de dueños
- **Mantenimientos**: Registro de preventivos y correctivos
- **Seguros**: Gestión de pólizas y coberturas
- **Histórico de Kilometraje**: Registro de todas las actualizaciones

### 3. **Patrones de Diseño Implementados**

#### **Decorator Pattern**
```java
// Añade funcionalidad a tipos de vehículos
VehiculoDecorator particular = new VehicuoParticular(vehiculo);
VehiculoDecorator carga = new VehiculoCarga(vehiculo);
VehiculoDecorator transporte = new VehiculoTransporte(vehiculo);

// Cada tipo tiene recomendaciones específicas
double seguro = transporte.obtenerPrecioSeguro();
String mantenimiento = carga.obtenerRecomendacionesMantenimiento();
```

#### **Repository Pattern**
```java
// Acceso a datos simplificado
VehiculoRepository repo = servicio.getVehiculoRepository();
VehiculoEntity vehiculo = repo.findByPlaca("ABC-001");
List<VehiculoEntity> todos = repo.findAll();
```

#### **Specification Pattern**
```java
// Consultas complejas y reutilizables
Specification<VehiculoEntity> activosEnCarga = 
    new VehiculosPorEstadoSpecification("Activo");
List<VehiculoEntity> resultado = repo.findBySpecification(activosEnCarga);
```

#### **Observer Pattern**
```java
// Sistema de alertas automáticas
SistemaAlertas.getInstance().subscribe(observer);
SistemaAlertas.getInstance().notifyMantenimientoProximo(vehiculo, diasFaltantes);
```

### 4. **Funcionalidades Avanzadas**

#### **Gestión de Mantenimientos**
- Mantenimientos preventivos programados
- Mantenimientos correctivos no programados
- Cálculo automático del próximo mantenimiento
- Alertas de mantenimiento próximo
- Registro de servicios y costos

#### **Gestión de Seguros**
- Registro de pólizas con coberturas
- Seguimiento de vencimientos
- Alertas de renovación
- Cálculo de prima según tipo de vehículo
- Gestión de límites y coberturas

#### **Histórico de Kilometraje**
- Registro automático de cambios
- Cálculo de kilometraje recorrido
- Motivo del cambio (viaje, cambio de aceite, etc.)
- Ubicación y responsable

### 5. **Dashboard Interactivo**
- Visualización de estadísticas en tiempo real
- Gráficos de distribución de estados
- Cards de información rápida
- Alertas visuales del sistema

### 6. **Interfaz JavaFX**
- Diseño moderno y responsive
- Múltiples pestañas de gestión
- Tablas interactivas con filtros
- Diálogos para registro de entidades
- Reportes de flota

## Estructura del Proyecto

```
src/com/mycompany/
├── Main.java
├── DatosDemo.java
├── model/
│   ├── entities/
│   │   ├── Marca.java
│   │   ├── Modelo.java
│   │   ├── Propietario.java
│   │   ├── VehiculoEntity.java
│   │   ├── Mantenimiento.java
│   │   ├── Seguro.java
│   │   └── HistorialKilometraje.java
│   ├── decorator/
│   │   ├── VehiculoDecorator.java
│   │   ├── VehicuoParticular.java
│   │   ├── VehiculoCarga.java
│   │   └── VehiculoTransporte.java
│   └── Vehiculo.java (original)
├── persistence/
│   ├── repository/
│   │   ├── VehiculoRepository.java
│   │   ├── MarcaRepository.java
│   │   ├── MantenimientoRepository.java
│   │   └── SeguroRepository.java
│   └── specification/
│       ├── Specification.java (interface)
│       ├── VehiculosPorMarcaSpecification.java
│       ├── VehiculosPorTipoSpecification.java
│       ├── VehiculosPorEstadoSpecification.java
│       ├── VehiculosPorAnioSpecification.java
│       └── VehiculosConMantenimientoProximoSpecification.java
├── service/
│   └── FloraVehicularService.java
├── observer/
│   ├── AlertaObserver.java (interface)
│   └── SistemaAlertas.java
├── javafx/
│   ├── FloraVehicularApp.java
│   ├── PanelDashboard.java
│   ├── PanelVehiculos.java
│   ├── PanelMantenimientos.java
│   ├── PanelSeguros.java
│   ├── DialogoNuevoVehiculo.java
│   ├── DialogoEditarVehiculo.java
│   ├── DialogoNuevoMantenimiento.java
│   └── DialogoNuevoSeguro.java
├── util/
│   ├── FotoUtils.java
│   └── AlertasUtil.java
├── view/ (original)
├── controller/ (original)
└── exception/

```

## Cómo Usar

### 1. Iniciar la Aplicación
```bash
java com.mycompany.Main
```

### 2. Registrar un Nuevo Vehículo
- Ir a Menú Vehículos → Nuevo Vehículo
- Llenar el formulario con datos del vehículo
- Seleccionar tipo (Particular, Carga, Transporte)
- Guardar

### 3. Registrar Mantenimiento
- Ir a Tab "Mantenimientos"
- Clic en "+ Nuevo Mantenimiento"
- Seleccionar vehículo
- Definir tipo, descripción y taller
- Establecer próximo mantenimiento
- Guardar

### 4. Registrar Seguro
- Ir a Tab "Seguros"
- Clic en "+ Nuevo Seguro"
- Seleccionar vehículo
- Ingresar datos de póliza
- Establecer fechas y cobertura
- Guardar

### 5. Monitorear Alertas
- El panel superior muestra alertas en tiempo real
- Colores: Verde (OK), Amarillo (Próximo), Naranja (Crítico), Rojo (Vencido)

## Especificaciones Técnicas

### Lenguaje
- Java 11+

### Dependencias
- JavaFX (para UI)

### Persistencia
- En memoria (implementado en repositorios)
- Extensible a Base de Datos (usar JPA/Hibernate)

### Patrones Utilizados
1. **MVC** - Estructura general
2. **Decorator** - Tipos de vehículos
3. **Repository** - Acceso a datos
4. **Specification** - Consultas complejas
5. **Observer** - Sistema de alertas
6. **Singleton** - SistemaAlertas

## Extensiones Futuras

1. **Base de Datos**
   - Integración con H2/PostgreSQL
   - JPA/Hibernate

2. **Reportes Avanzados**
   - Exportación a PDF
   - Gráficos estadísticos
   - Informes de costos

3. **Funcionalidades Adicionales**
   - GPS/Rastreo de vehículos
   - Asignación de conductores
   - Control de combustible
   - Multas y citaciones

4. **Optimizaciones**
   - Cache de datos
   - Búsquedas indexadas
   - Sincronización en nube

## Ejemplo de Uso del Servicio

```java
FloraVehicularService servicio = new FloraVehicularService();

// Crear vehículo
VehiculoEntity vehiculo = new VehiculoEntity(
    "ABC-001", marca, modelo, 2023, "Blanco", "Particular", propietario
);
servicio.registrarVehiculo(vehiculo);

// Aplicar decorador
VehiculoDecorator particular = (VehiculoDecorator) servicio.aplicarDecorador(vehiculo, "particular");
double seguro = particular.obtenerPrecioSeguro();

// Registrar mantenimiento
Mantenimiento mtto = new Mantenimiento(vehiculo, "Preventivo", "Cambio de aceite", "Taller XYZ");
servicio.registrarMantenimiento(vehiculo, mtto);

// Obtener vehículos próximos a mantenimiento
List<VehiculoEntity> proximos = servicio.obtenerVehiculosConMantenimientoProximo();

// Filtrar por especificación
List<VehiculoEntity> activos = servicio.filtrarPorEstado("Activo");

// Estadísticas
int total = servicio.obtenerTotalVehiculos();
double kmPromedio = servicio.obtenerKilometrajePromedio();
```

## Notas de Implementación

- La persistencia actual está en memoria. Para uso en producción, implementar JPA con base de datos.
- El sistema de alertas usa el patrón Observer para notificaciones en tiempo real.
- Los decoradores añaden funcionalidad específica según tipo de vehículo.
- Las especificaciones permiten consultas reutilizables y composables.

## Autor
Sistema desarrollado como ejercicio completo de patrones de diseño en Java.

## Licencia
Uso educativo y personal.
