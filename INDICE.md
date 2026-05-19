# Índice del Proyecto - Sistema de Gestión de Flota de Vehículos

## 📋 Resumen Ejecutivo

Sistema completo de gestión de flota implementado en Java con patrones de diseño avanzados (Decorator, Repository, Specification, Observer). Incluye interfaz moderna con JavaFX, gestión de mantenimientos, seguros, histórico de kilometraje y alertas automáticas.

---

## 📁 Estructura de Archivos

### 🎯 Punto de Entrada
- **Main.java** - Inicia la aplicación JavaFX

### 📊 Capa de Datos (Model)

#### Entidades principales (`model/entities/`)
- **VehiculoEntity.java** - Entidad principal de vehículos
  - Campos: placa, marca, modelo, año, color, tipo, propietario, etc.
  - Relaciones: mantenimientos, seguros, histórico de kilometraje

- **Marca.java** - Información de marcas vehiculares
  - Campos: nombre, país, descripción

- **Modelo.java** - Modelos de vehículos
  - Relación: Pertenece a una marca

- **Propietario.java** - Datos de propietarios
  - Campos: nombre, cédula, email, teléfono, dirección

- **Mantenimiento.java** - Registro de mantenimientos
  - Tipos: Preventivo, Correctivo
  - Campos: fecha, descripción, taller, costo, próximo mantenimiento

- **Seguro.java** - Pólizas de seguros
  - Tipos: Responsabilidad Civil, Todo Riesgo, Terceros
  - Campos: compañía, número de póliza, vencimiento, prima

- **HistorialKilometraje.java** - Historial de cambios de kilometraje
  - Registra: fecha, km actual, motivo, responsable

#### Decoradores (`model/decorator/`)
- **VehiculoDecorator.java** - Clase base abstracta
  - Métodos: obtenerPrecioSeguro(), obtenerRecomendacionesMantenimiento()

- **VehicuoParticular.java** - Decorador para vehículos particulares
  - Características: 5 pasajeros, aire acondicionado, dirección asistida

- **VehiculoCarga.java** - Decorador para vehículos de carga
  - Características: capacidad de carga, tipo de carrocería, refrigeración

- **VehiculoTransporte.java** - Decorador para transporte público
  - Características: capacidad de pasajeros, WiFi, GPS, videovigilancia

### 💾 Capa de Persistencia (`persistence/`)

#### Repositorios (`persistence/repository/`)
- **VehiculoRepository.java** - CRUD y búsquedas de vehículos
  - Métodos: save, findById, findByPlaca, findAll, findBySpecification

- **MarcaRepository.java** - Gestión de marcas
- **MantenimientoRepository.java** - Gestión de mantenimientos
- **SeguroRepository.java** - Gestión de seguros

#### Especificaciones (`persistence/specification/`)
- **Specification.java** - Interfaz para especificaciones (patrón)

- **VehiculosPorMarcaSpecification.java** - Filtrar por marca
- **VehiculosPorTipoSpecification.java** - Filtrar por tipo
- **VehiculosPorEstadoSpecification.java** - Filtrar por estado
- **VehiculosPorAnioSpecification.java** - Filtrar por rango de años
- **VehiculosConMantenimientoProximoSpecification.java** - Filtrar próximos a mantenimiento

### 🔧 Capa de Servicios (`service/`)
- **FloraVehicularService.java** - Servicio central que orquesta toda la lógica
  - Métodos para: registrar vehículos, aplicar decoradores, registrar mantenimientos/seguros
  - Filtros usando specifications
  - Estadísticas y reportes
  - Notificaciones a observadores

### 🔔 Patrón Observer (`observer/`)
- **AlertaObserver.java** - Interfaz para observadores
  - Métodos: update(), onMantenimientoProximo(), onSeguroProximoAVencer()

- **SistemaAlertas.java** - Implementación del patrón Singleton + Observer
  - Método: getInstance() - obtiene instancia única
  - Métodos: subscribe(), unsubscribe(), notifyAll(), notifyMantenimientoProximo(), notifySeguroProximoAVencer()

### 🎨 Capa de Presentación (JavaFX - `javafx/`)

#### Aplicación Principal
- **FloraVehicularApp.java** - Aplicación JavaFX principal
  - Carga datos de demostración
  - Crea menú, panel superior y tabs
  - Implementa AlertaObserver

#### Paneles Principales
- **PanelDashboard.java** - Dashboard con estadísticas y gráficos
  - Visualización: Gráfico de pastel, gráfico de barras, cards de información

- **PanelVehiculos.java** - Gestión de vehículos
  - Tabla con filtros: todos, activos, inactivos, por tipo
  - Botones: nuevo, editar, eliminar, refrescar

- **PanelMantenimientos.java** - Gestión de mantenimientos
  - Visualización de todos o próximos
  - Botones: nuevo, completar, refrescar

- **PanelSeguros.java** - Gestión de seguros
  - Filtros: todos, activos, próximos a vencer
  - Botones: nuevo, refrescar

#### Diálogos (Ventanas Emergentes)
- **DialogoNuevoVehiculo.java** - Formulario para registrar vehículos
  - Campos: marca, modelo, año, color, placa, VIN, tipo, cilindrada, combustible, transmisión

- **DialogoEditarVehiculo.java** - Formulario para editar vehículos
  - Campos editables: kilometraje, color, estado

- **DialogoNuevoMantenimiento.java** - Formulario para registrar mantenimientos
  - Campos: vehículo, tipo, descripción, taller, responsable, costo, próximo mantenimiento

- **DialogoNuevoSeguro.java** - Formulario para registrar seguros
  - Campos: vehículo, compañía, tipo, póliza, prima, fechas, cobertura, límite

### 🛠️ Utilidades (`util/`)
- **FotoUtils.java** - Utilidades para manejo de fotos
  - Métodos: fotoABase64(), base64AFoto(), esFotoValida(), getExtension()

- **AlertasUtil.java** - Utilidades para alertas
  - Métodos: requiereMantenimiento(), requiereRenovacionSeguro(), diasRestantes()
  - Color del estado según urgencia

### 📚 Ejemplos y Demostración
- **DatosDemo.java** - Carga datos de ejemplo al iniciar
  - 3 vehículos de ejemplo
  - Mantenimientos asociados
  - Seguros asociados

- **example/EjemplosUso.java** - Ejemplos completos de cada patrón
  - Ejemplo 1: Registrar vehículos
  - Ejemplo 2: Decorator Pattern
  - Ejemplo 3: Specification Pattern
  - Ejemplo 4: Gestión de mantenimientos
  - Ejemplo 5: Gestión de seguros
  - Ejemplo 6: Sistema de alertas
  - Ejemplo 7: Estadísticas

### 📖 Documentación
- **README.md** - Documentación general del proyecto
- **PATRONES_DISEÑO.md** - Explicación detallada de cada patrón
- **GUIA_RAPIDA.md** - Guía de inicio rápido
- **INDICE.md** - Este archivo

### 📁 Recursos
- **resources/** - Carpeta para almacenar fotos y recursos

---

## 🏗️ Arquitectura

### Flujo de Datos
```
Usuario (UI) → DialogoNuevoVehiculo → FloraVehicularService → VehiculoRepository → VehiculoEntity
                                           ↓
                                    Decoradores (Opcional)
                                           ↓
                                    SistemaAlertas → AlertaObserver (FloraVehicularApp)
```

### Patrones Implementados
1. **MVC** - Separación Model/View/Controller
2. **Decorator** - Tipos flexibles de vehículos
3. **Repository** - Abstracción de datos
4. **Specification** - Consultas complejas reutilizables
5. **Observer** - Sistema de alertas
6. **Singleton** - SistemaAlertas única instancia

---

## 📊 Estadísticas del Proyecto

| Categoría | Cantidad |
|-----------|----------|
| Clases totales | 30+ |
| Entidades | 7 |
| Repositorios | 4 |
| Especificaciones | 5 |
| Decoradores | 3 |
| Paneles JavaFX | 4 |
| Diálogos | 4 |
| Interfaces | 2 |
| Líneas de código | 4000+ |

---

## 🚀 Características Principales

✅ Registro detallado de vehículos
✅ Clasificación por tipos (Particular, Carga, Transporte)
✅ Gestión de mantenimientos preventivos y correctivos
✅ Gestión de seguros con vencimientos
✅ Histórico completo de kilometraje
✅ Alertas automáticas de mantenimiento y seguros
✅ Dashboard interactivo con gráficos
✅ Filtros avanzados con Specification Pattern
✅ Interfaz moderna con JavaFX
✅ Datos de ejemplo precargados
✅ Arquitectura extensible y mantenible

---

## 🔄 Ciclo de Vida de un Vehículo

```
1. REGISTRO
   DialogoNuevoVehiculo → FloraVehicularService.registrarVehiculo()
   → VehiculoRepository.save()

2. DECORACIÓN (Opcional)
   servicio.aplicarDecorador(vehiculo, "Particular")
   → VehicuoParticular (con comportamiento específico)

3. MANTENIMIENTO
   Registrar → Almacenar en VehiculoEntity → Notificar alertas
   
4. SEGUROS
   Registrar → Almacenar en VehiculoEntity → Alertas de vencimiento
   
5. HISTÓRICO
   Actualizar km → HistorialKilometraje → Estadísticas
   
6. CONSULTAS
   Filtrar usando Specifications → Vistas dinámicas
```

---

## 🔑 Conceptos Clave

### Decorator Pattern
Permite agregar tipos de vehículos con características específicas sin modificar la clase base.

### Repository Pattern
Centraliza el acceso a datos, permitiendo cambiar fácilmente entre persistencia en memoria o base de datos.

### Specification Pattern
Permite crear consultas complejas reutilizables y componibles.

### Observer Pattern
Notifica automáticamente a observadores cuando ocurren eventos importantes (mantenimiento próximo, seguro próximo a vencer).

---

## 📝 Notas de Implementación

- **Persistencia**: Actualmente en memoria. Fácil migración a BD con JPA/Hibernate
- **Validación**: Implementada en nivel de aplicación. Extensible a bean validation
- **Escalabilidad**: Arquitectura preparada para agregar nuevas funcionalidades
- **Testing**: Estructura lista para agregar pruebas unitarias e integración
- **Documentación**: Código autodocumentado con comentarios y ejemplos

---

## 🎓 Para Aprender de Este Proyecto

### Principiantes
1. Empezar por README.md
2. Explorar Main.java y FloraVehicularApp.java
3. Entender la estructura básica del MVC

### Nivel Intermedio
1. Estudiar PATRONES_DISEÑO.md
2. Explorar example/EjemplosUso.java
3. Analizar FloraVehicularService.java

### Nivel Avanzado
1. Implementar persistencia con Base de Datos
2. Agregar validación avanzada
3. Crear nuevos Decoradores y Specifications
4. Implementar testing

---

## 📞 Contacto y Contribuciones

Este proyecto fue desarrollado como ejercicio educativo completo de patrones de diseño en Java.

Para preguntas o sugerencias, revisar la documentación incluida.

---

**Última actualización**: Mayo 2024
**Versión**: 2.0 - Con JavaFX y patrones avanzados
**Estado**: ✅ Completado y funcional
