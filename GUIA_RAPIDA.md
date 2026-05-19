# Guía Rápida de Inicio

## Requisitos Previos
- Java 11 o superior
- JavaFX (incluido en el proyecto)
- IDE (IntelliJ IDEA, Eclipse o VS Code)

## 1. Compilación

### Usando Maven (si está configurado)
```bash
mvn clean compile
```

### Usando compilador Java directamente
```bash
cd src
javac -d ../bin com/mycompany/**/*.java
```

## 2. Ejecución

### Desde el IDE
1. Click derecho en `Main.java`
2. Ejecutar como aplicación Java
3. O presionar F5/Ctrl+F5

### Desde terminal
```bash
java -cp bin com.mycompany.Main
```

## 3. Primeros Pasos en la Aplicación

### Al Iniciar
- La aplicación carga datos de demostración automáticamente
- Se muestran 3 vehículos de ejemplo con mantenimientos y seguros

### Panel Principal
1. **Dashboard**: Visualiza estadísticas en tiempo real
2. **Vehículos**: Gestiona la flota
3. **Mantenimientos**: Controla el historial
4. **Seguros**: Administra pólizas

## 4. Tareas Comunes

### Registrar un Nuevo Vehículo
1. Menú: `Vehículos` → `Nuevo Vehículo`
2. O Tab Vehículos → Botón `+ Nuevo Vehículo`
3. Llenar el formulario
4. Seleccionar tipo: Particular, Carga o Transporte
5. Click en `Guardar`

### Agregar Mantenimiento
1. Tab: `Mantenimientos`
2. Click en `+ Nuevo Mantenimiento`
3. Seleccionar vehículo
4. Definir tipo: Preventivo o Correctivo
5. Establecer próximo mantenimiento
6. Click en `Guardar`

### Registrar Seguro
1. Tab: `Seguros`
2. Click en `+ Nuevo Seguro`
3. Seleccionar vehículo
4. Ingresar datos de póliza
5. Seleccionar tipo: Responsabilidad Civil, Todo Riesgo o Terceros
6. Click en `Guardar`

### Filtrar Vehículos
1. Tab: `Vehículos`
2. Selector de filtros en barra superior
3. Seleccionar: Todos, Activos, Inactivos, Mantenimiento, etc.
4. Tabla se actualiza automáticamente

### Ver Reportes
1. Menú: `Reportes` → `Reporte de Flota`
2. Se muestra resumen de estadísticas

## 5. Estructura de Carpetas

```
MVC_Vehiculo/
├── src/com/mycompany/
│   ├── Main.java                    (Punto de entrada)
│   ├── DatosDemo.java               (Datos de ejemplo)
│   ├── javafx/                      (Interfaz gráfica)
│   ├── service/                     (Lógica de negocio)
│   ├── model/                       (Modelos de datos)
│   ├── persistence/                 (Acceso a datos)
│   ├── observer/                    (Sistema de alertas)
│   ├── util/                        (Utilidades)
│   └── example/                     (Ejemplos de uso)
├── resources/                       (Recursos)
├── README.md                        (Documentación general)
├── PATRONES_DISEÑO.md              (Explicación de patrones)
└── GUIA_RAPIDA.md                  (Este archivo)
```

## 6. Patrones Implementados

### Decorator Pattern
Diferentes tipos de vehículos con comportamientos específicos:
- **Particular**: Seguros más baratos, mantenimiento menos frecuente
- **Carga**: Seguros caros, mantenimiento muy frecuente
- **Transporte**: Tarifa intermedia, muy frecuente

### Repository Pattern
Acceso a datos centralizado:
- VehiculoRepository
- MarcaRepository
- MantenimientoRepository
- SeguroRepository

### Specification Pattern
Consultas complejas reutilizables:
- Filtrar por marca, tipo, estado, año
- Encontrar vehículos con mantenimiento próximo

### Observer Pattern
Sistema de alertas automáticas:
- Alertas de mantenimiento próximo
- Alertas de seguro próximo a vencer
- Notificaciones en tiempo real

## 7. Datos de Ejemplo

### Vehículos Precargados
1. **ABC-001** - Toyota Corolla (Particular)
   - Año: 2023, Color: Blanco
   - Km: 15,000, Gasolina, Automática

2. **DEF-002** - Ford Ranger (Carga)
   - Año: 2022, Color: Negro
   - Km: 45,000, Diesel, Manual

3. **GHI-003** - Mercedes Sprinter (Transporte)
   - Año: 2021, Color: Plateado
   - Km: 80,000, Diesel, Automática

### Mantenimientos Ejemplo
- Cambio de aceite en ABC-001 (30 días)
- Revisión de frenos en DEF-002 (60 días)

### Seguros Ejemplo
- Póliza TODO RIESGO para ABC-001
- Póliza RESPONSABILIDAD CIVIL para DEF-002

## 8. Consejos de Uso

### Ordenar Información
- Click en encabezados de tabla para ordenar
- Los filtros se pueden cambiar dinámicamente

### Alertas del Sistema
- Panel superior muestra alertas en tiempo real
- Colores: Verde (OK), Amarillo (Próximo), Naranja (Crítico), Rojo (Vencido)

### Editar Vehículo
1. Tab Vehículos
2. Seleccionar vehículo de la tabla
3. Click en botón `Editar`
4. Cambiar datos (Km, color, estado)
5. Guardar

### Eliminar Vehículo
1. Tab Vehículos
2. Seleccionar vehículo
3. Click en botón `Eliminar`
4. Confirmar eliminación

## 9. Rutas de Exploración del Código

### Para Aprender Decorator
→ `model/decorator/`
- VehiculoDecorator.java (base)
- VehicuoParticular.java (ejemplo)
- VehiculoCarga.java (ejemplo)

### Para Aprender Repository
→ `persistence/repository/`
- VehiculoRepository.java
- MantenimientoRepository.java

### Para Aprender Specification
→ `persistence/specification/`
- Specification.java (interfaz)
- VehiculosPorEstadoSpecification.java (ejemplo)

### Para Aprender Observer
→ `observer/`
- AlertaObserver.java (interfaz)
- SistemaAlertas.java (implementación)

### Para Aprender Servicio
→ `service/FloraVehicularService.java`
- Orquesta todos los repositorios
- Implementa la lógica de negocio

## 10. Troubleshooting

### La aplicación no inicia
- Verificar que JavaFX esté correctamente instalado
- En IDE, agregar JavaFX a project structure → Libraries

### No aparecen datos
- Verificar que DatosDemo.inicializarDatos() se ejecute en FloraVehicularApp.start()

### Errores al guardar
- Verificar que todos los campos requeridos tengan datos
- Revisar mensajes de error en pop-ups

### Tabla vacía
- Hacer click en "Refrescar"
- Verificar filtros aplicados

## 11. Extensiones Posibles

1. **Base de Datos**
   - Reemplazar repositorios en memoria con JPA/Hibernate

2. **Validación Avanzada**
   - Implementar bean validation

3. **Exportación**
   - Generar reportes en PDF/Excel

4. **Geolocalización**
   - Rastrear ubicación de vehículos

5. **Integración**
   - APIs externas de seguros
   - Servicios de clima
   - Precios de combustible

## 12. Contacto y Soporte

Para dudas o sugerencias, revisar:
- README.md (documentación general)
- PATRONES_DISEÑO.md (explicación de patrones)
- example/EjemplosUso.java (ejemplos de código)

## 13. Atajos de Teclado

| Atajo | Acción |
|-------|--------|
| F1 | Ayuda (si está implementada) |
| Ctrl+N | Nuevo vehículo |
| Ctrl+E | Editar selección |
| Ctrl+D | Eliminar selección |
| Ctrl+R | Refrescar tabla |
| Alt+F4 | Salir |

---

¡Bienvenido al Sistema de Gestión de Flota de Vehículos!
