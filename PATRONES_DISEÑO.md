# Documentación de Patrones de Diseño

## 1. DECORATOR PATTERN

### Descripción
El patrón Decorator permite añadir responsabilidades dinámicamente a objetos, proporcionando una alternativa flexible a la herencia para extender funcionalidad.

### Implementación en el Proyecto
```
VehiculoDecorator (Clase Abstracta)
├── VehicuoParticular
├── VehiculoCarga
└── VehiculoTransporte
```

### Ventajas
- Flexibilidad para añadir tipos de vehículos sin modificar clases existentes
- Cada tipo puede tener comportamiento específico
- Cálculo dinámico de seguros y mantenimiento

### Ejemplo de Uso
```java
VehiculoEntity vehiculo = new VehiculoEntity(...);

// Convertir a tipo particular
VehiculoDecorator particular = new VehicuoParticular(vehiculo);
double precioSeguro = particular.obtenerPrecioSeguro();

// Convertir a tipo carga
VehiculoDecorator carga = new VehiculoCarga(vehiculo);
String recomendaciones = carga.obtenerRecomendacionesMantenimiento();
```

## 2. REPOSITORY PATTERN

### Descripción
El patrón Repository proporciona una abstracción del acceso a datos, encapsulando la lógica de recuperación de datos.

### Implementación en el Proyecto
```
Repositorios:
├── VehiculoRepository
├── MarcaRepository
├── MantenimientoRepository
└── SeguroRepository
```

### Ventajas
- Centralización del acceso a datos
- Facilita cambiar la fuente de datos (memoria → BD)
- Reutilización de lógica de acceso

### Métodos Comunes
```java
// Guardar/Actualizar
repository.save(entidad);

// Buscar
repository.findById(id);
repository.findAll();

// Eliminar
repository.delete(id);
```

## 3. SPECIFICATION PATTERN

### Descripción
El patrón Specification permite componer reglas de negocio de forma reutilizable y combinarlas de diferentes formas.

### Implementación en el Proyecto
```
Specifications:
├── VehiculosPorMarcaSpecification
├── VehiculosPorTipoSpecification
├── VehiculosPorEstadoSpecification
├── VehiculosPorAnioSpecification
└── VehiculosConMantenimientoProximoSpecification
```

### Ventajas
- Reutilización de lógica de filtrado
- Composabilidad de criterios complejos
- Separación de lógica de negocio

### Ejemplo de Uso
```java
// Consulta simple
Specification<VehiculoEntity> activos = 
    new VehiculosPorEstadoSpecification("Activo");
List<VehiculoEntity> resultado = repo.findBySpecification(activos);

// Construcción de especificaciones complejas (extensible)
List<VehiculoEntity> particularesCarga = 
    activos.filterList(
        repo.findBySpecification(
            new VehiculosPorTipoSpecification("Particular")
        )
    );
```

## 4. OBSERVER PATTERN

### Descripción
El patrón Observer define una relación uno-a-muchos entre objetos tal que cuando uno de ellos cambia de estado, todos sus dependientes son notificados automáticamente.

### Implementación en el Proyecto
```
SistemaAlertas (Singleton + Subject)
    ↓
AlertaObserver (Observer Interface)
    ├── FloraVehicularApp
    └── Otros observadores personalizados
```

### Ventajas
- Desacoplamiento entre el sistema y los listeners
- Alertas en tiempo real
- Escalable para múltiples observadores

### Ejemplo de Uso
```java
// Crear observador
AlertaObserver miObservador = new AlertaObserver() {
    @Override
    public void update(String mensaje, String tipo) {
        System.out.println(tipo + ": " + mensaje);
    }
    
    @Override
    public void onMantenimientoProximo(String vehiculo, int dias) {
        // Manejar alerta
    }
    
    @Override
    public void onSeguroProximoAVencer(String vehiculo, int dias) {
        // Manejar alerta
    }
};

// Suscribirse
SistemaAlertas.getInstance().subscribe(miObservador);

// Sistema notifica automáticamente
SistemaAlertas.getInstance().notifyMantenimientoProximo("ABC-001", 15);
```

## 5. SINGLETON PATTERN

### Descripción
El patrón Singleton garantiza que una clase tenga una única instancia y proporciona un punto de acceso global a ella.

### Implementación en el Proyecto
```java
public class SistemaAlertas {
    private static SistemaAlertas instance;
    
    private SistemaAlertas() { }
    
    public static SistemaAlertas getInstance() {
        if (instance == null) {
            instance = new SistemaAlertas();
        }
        return instance;
    }
}
```

### Uso
```java
SistemaAlertas.getInstance().subscribe(observer);
SistemaAlertas.getInstance().notifyAll(mensaje, tipo);
```

## 6. MVC PATTERN

### Descripción
Separación de la aplicación en tres capas: Model (datos), View (UI), Controller (lógica).

### Implementación en el Proyecto
```
Model (entities, decorator)
    ├── VehiculoEntity
    ├── Mantenimiento
    ├── Seguro
    └── VehiculoDecorator

View (JavaFX)
    ├── FloraVehicularApp
    ├── PanelDashboard
    ├── PanelVehiculos
    └── Diálogos

Controller (service)
    └── FloraVehicularService
```

## Diagramas de Interacción

### Flujo de Registro de Vehículo
```
Usuario
    ↓
DialogoNuevoVehiculo (View)
    ↓
FloraVehicularService (Controller)
    ↓
VehiculoRepository (Persistence)
    ↓
VehiculoEntity (Model)
    ↓
SistemaAlertas (Observer)
```

### Flujo de Alerta de Mantenimiento
```
Mantenimiento próximo
    ↓
FloraVehicularService.registrarMantenimiento()
    ↓
SistemaAlertas.notifyMantenimientoProximo()
    ↓
AlertaObserver.onMantenimientoProximo()
    ↓
Observador recibe notificación (Update UI)
```

## Mejores Prácticas Implementadas

1. **Principio de Responsabilidad Única (SRP)**
   - Cada clase tiene una sola razón para cambiar
   - Separation of concerns clara

2. **Principio Abierto/Cerrado (OCP)**
   - Abierto para extensión (nuevos decoradores, especificaciones)
   - Cerrado para modificación

3. **Principio de Inversión de Dependencias (DIP)**
   - Dependencia en abstracciones (interfaces)
   - No en implementaciones concretas

4. **Reutilización de Código**
   - Repositories evitan duplicación
   - Specifications son reutilizables
   - Decorators son componibles

## Extensibilidad del Sistema

### Agregar Nuevo Tipo de Vehículo
```java
public class VehiculoEspecial extends VehiculoDecorator {
    @Override
    public double obtenerPrecioSeguro() { ... }
    
    @Override
    public String obtenerRecomendacionesMantenimiento() { ... }
    
    @Override
    public int obtenerFrecuenciaMantenimientoDias() { ... }
}
```

### Agregar Nueva Especificación
```java
public class VehiculosPorKilometrajeSpecification implements Specification<VehiculoEntity> {
    @Override
    public boolean isSatisfiedBy(VehiculoEntity vehiculo) { ... }
    
    @Override
    public List<VehiculoEntity> filterList(List<VehiculoEntity> items) { ... }
}
```

### Agregar Nuevo Observador
```java
public class MiObservador implements AlertaObserver {
    @Override
    public void update(String mensaje, String tipo) { ... }
    
    @Override
    public void onMantenimientoProximo(String vehiculo, int dias) { ... }
    
    @Override
    public void onSeguroProximoAVencer(String vehiculo, int dias) { ... }
}

// Registrar
SistemaAlertas.getInstance().subscribe(new MiObservador());
```

## Conclusiones

El sistema implementa correctamente los patrones SOLID y de diseño, proporcionando una arquitectura flexible, escalable y mantenible. Los patrones elegidos permiten agregar nuevas funcionalidades sin comprometer el código existente.
