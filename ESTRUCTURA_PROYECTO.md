# 📋 ESTRUCTURA COMPLETA DEL PROYECTO
## Sistema de Gestión de Vuelos - Aeropuertos

---

## 📁 ESTRUCTURA DE DIRECTORIOS

```
c:\proyect\
│
├── 📂 src/main/java/
│   ├── 📂 com/mycompany/proyect/          # Clases del dominio
│   │   ├── Aeropuerto.java                # Modelo de aeropuerto
│   │   ├── Vuelo.java                     # Modelo de vuelo
│   │   ├── GraphAL.java                   # Implementación de grafo con lista de adyacencia
│   │   ├── Vertex.java                    # Vértice del grafo
│   │   ├── Edge.java                      # Arista del grafo
│   │   ├── Dijkstra.java                  # Algoritmo de Dijkstra
│   │   └── Proyect.java                   # Clase principal original
│   │
│   └── 📂 ui/                             # Interfaz de usuario
│       ├── MainApp.java                   # Aplicación principal JavaFX
│       │
│       ├── 📂 controller/                 # Controladores MVC
│       │   ├── RootController.java        # Controlador principal y navegación
│       │   ├── DashboardController.java   # Controlador del dashboard/grafo
│       │   ├── AirportsController.java    # CRUD de aeropuertos
│       │   ├── FlightsController.java     # CRUD de vuelos
│       │   ├── RouteSearchController.java # Búsqueda de rutas óptimas
│       │   ├── StatsController.java       # Estadísticas del sistema
│       │   ├── AirportDialogController.java # Diálogo añadir/editar aeropuerto
│       │   └── FlightDialogController.java  # Diálogo añadir/editar vuelo
│       │
│       ├── 📂 services/                   # Capa de servicios
│       │   ├── AirportService.java        # Servicios de aeropuertos
│       │   ├── RouteService.java          # Servicios de búsqueda de rutas
│       │   ├── StatsService.java          # Servicios de estadísticas
│       │   └── PersistenceService.java    # Servicios de persistencia CSV
│       │
│       └── 📂 components/                 # Componentes personalizados
│           └── GraphCanvas.java           # Canvas para visualización del grafo
│
├── 📂 src/main/resources/ui/              # Recursos de la interfaz
│   ├── styles.css                         # Estilos CSS modernos
│   └── 📂 view/                          # Archivos FXML
│       ├── RootLayout.fxml               # Layout principal
│       ├── DashboardView.fxml            # Vista del dashboard
│       ├── AirportsView.fxml             # Vista gestión aeropuertos
│       ├── FlightsView.fxml              # Vista gestión vuelos
│       ├── RouteSearchView.fxml          # Vista búsqueda de rutas
│       ├── StatsView.fxml                # Vista estadísticas
│       ├── AirportDialog.fxml            # Diálogo aeropuerto
│       └── FlightDialog.fxml             # Diálogo vuelo
│
├── 📂 lib/                               # Librerías JavaFX
│   ├── javafx.base.jar
│   ├── javafx.controls.jar
│   ├── javafx.fxml.jar
│   ├── javafx.graphics.jar
│   └── ... (otras librerías JavaFX)
│
├── 📂 target/                            # Archivos compilados
│   └── classes/
│
├── 📄 compile.bat                        # Script de compilación
├── 📄 run.bat                           # Script de ejecución
├── 📄 pom.xml                           # Configuración Maven
└── 📄 README.md                         # Documentación principal

```

---

## 🎯 ARQUITECTURA DEL PROYECTO

### **1. Capa de Dominio (com.mycompany.proyect)**
- **Modelos**: Aeropuerto, Vuelo
- **Estructuras de datos**: GraphAL, Vertex, Edge
- **Algoritmos**: Dijkstra

### **2. Capa de Presentación (ui)**
- **JavaFX Application**: MainApp
- **Controladores MVC**: Manejo de eventos y lógica de presentación
- **Vistas FXML**: Interfaces declarativas
- **Componentes personalizados**: GraphCanvas

### **3. Capa de Servicios (ui.services)**
- **AirportService**: CRUD y gestión de aeropuertos
- **RouteService**: Búsqueda de rutas óptimas
- **StatsService**: Cálculo de estadísticas
- **PersistenceService**: Import/Export CSV

---

## 📊 FUNCIONALIDADES IMPLEMENTADAS

### ✅ **Dashboard Principal**
- Visualización interactiva del grafo de aeropuertos
- Resumen del sistema (contador de aeropuertos y vuelos)
- Controles de navegación y acciones rápidas

### ✅ **Gestión de Aeropuertos**
- ➕ Crear nuevos aeropuertos
- ✏️ Editar aeropuertos existentes
- 🗑️ Eliminar aeropuertos (con confirmación)
- 📊 Vista tabular con información completa
- 📁 Exportación a CSV

### ✅ **Gestión de Vuelos**
- ➕ Crear nuevos vuelos/conexiones
- ✏️ Editar vuelos existentes
- 🗑️ Eliminar vuelos (con confirmación)
- 🔍 Filtros por aeropuerto origen/destino
- 📊 Vista tabular detallada
- 📁 Exportación a CSV

### ✅ **Búsqueda de Rutas Óptimas**
- 🎯 Selección de aeropuerto origen y destino
- ⚙️ Criterios de optimización (distancia, tiempo, costo)
- 🔍 Algoritmo de Dijkstra para rutas más cortas
- 📋 Visualización detallada de resultados
- 🎨 Resaltado visual de la ruta en el grafo
- 📊 Tabla paso a paso de la ruta

### ✅ **Estadísticas del Sistema**
- 📈 Métricas generales del sistema
- 🏆 Rankings de aeropuertos por tráfico
- 📊 Análisis de conectividad
- 🔢 Contadores en tiempo real

### ✅ **Interfaz Moderna**
- 🎨 Diseño elegante y profesional
- 📱 Interfaz responsive
- 🖱️ Efectos de hover y transiciones
- 🎯 UX intuitiva y accesible

---

## 🚀 TECNOLOGÍAS UTILIZADAS

### **Frontend**
- **JavaFX 21**: Framework de interfaz gráfica
- **FXML**: Definición declarativa de interfaces
- **CSS**: Estilos modernos y responsivos

### **Backend**
- **Java 21**: Lenguaje de programación principal
- **Patrón MVC**: Separación de responsabilidades
- **Algoritmos**: Dijkstra para búsqueda de caminos más cortos

### **Persistencia**
- **CSV**: Import/Export de datos
- **Memoria**: Almacenamiento en tiempo de ejecución

### **Build Tools**
- **Maven**: Gestión de dependencias (configurado)
- **Scripts batch**: Compilación y ejecución manual

---

## 🎮 GUÍA DE EJECUCIÓN

### **Compilación**
```bash
.\compile.bat
```

### **Ejecución**
```bash
.\run.bat
```

### **Requisitos**
- Java 21 JDK
- JavaFX 21 (incluido en lib/)
- Windows (scripts batch)

---

## 📈 DATOS DE PRUEBA INCLUIDOS

### **Aeropuertos (7)**
1. **PKX** - Aeropuerto Internacional de Daxing (Beijing, China)
2. **CDG** - Aeropuerto Charles de Gaulle (París, Francia)
3. **JFK** - Aeropuerto John F. Kennedy (Nueva York, EE.UU.)
4. **LHR** - Aeropuerto Heathrow (Londres, Reino Unido)
5. **MAD** - Aeropuerto Barajas (Madrid, España)
6. **FCO** - Aeropuerto Leonardo da Vinci (Roma, Italia)
7. **GYE** - Aeropuerto José Joaquín de Olmedo (Guayaquil, Ecuador)

### **Conexiones (18 rutas bidireccionales)**
- Red completamente conectada con pesos realistas
- Distancias en kilómetros entre aeropuertos
- Rutas internacionales representativas

---

## 🔧 ARQUITECTURA TÉCNICA

### **Patrón de Diseño**
- **MVC (Model-View-Controller)**
- **Service Layer Pattern**
- **Observer Pattern** (eventos JavaFX)

### **Principios SOLID**
- **Separación de responsabilidades**
- **Inyección de dependencias**
- **Interfaces bien definidas**

### **Estruturas de Datos**
- **Grafo con Lista de Adyacencia**
- **Algoritmo de Dijkstra optimizado**
- **Collections Java para gestión eficiente**

---

*Proyecto desarrollado para gestión eficiente de aeropuertos y optimización de rutas de vuelo.*
