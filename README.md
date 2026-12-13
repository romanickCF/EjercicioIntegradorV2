# EjercicioIntegradorT1 v3.0 — Trackly (Hibernate + JavaFX)

Aplicación de escritorio para llevar el seguimiento de **candidaturas de empleo**: ofertas, empresas, entrevistas, notas y contactos. Es la **versión 3.0** del proyecto: la v1 era una aplicación de consola con un fichero CSV, la v2 pasó a **JDBC con MySQL** y una interfaz **JavaFX**, y la v3 sustituye todo el JDBC por **Hibernate (JPA)** y amplía la interfaz con notas, contactos, estadísticas y un menú lateral de navegación.

- **Repositorio:** https://github.com/romanickCF/EjercicioIntegradorV2

## Equipo y reparto de roles

| Miembro | Rol | Responsabilidades |
|---|---|---|
| **Romanick Raga** | Acceso a datos y lógica de la aplicación | Esquema de base de datos (`schema.sql`), configuración de Hibernate, entidades JPA y sus relaciones, repositorios, servicios y transacciones, consultas HQL de estadísticas, servicio de importación del CSV, controladores JavaFX, navegación entre pantallas y este README |
| **Diego Miguel Benitez** | Interfaces | Creación y diseño de las vistas FXML con Scene Builder, hoja de estilos (`style.css`), menú lateral, diseño visual «Trackly» según el manual de estilo y accesibilidad de las vistas |

> **Reparto práctico:** Diego crea y maqueta las vistas FXML y la hoja de estilos; Romanick implementa la lógica de eventos de los controladores que enlazan esas vistas con la capa de datos.

## Tecnologías

| Tecnología | Uso |
|---|---|
| Java (JDK 27, según `pom.xml`) | Lenguaje (sin `module-info`, para que Hibernate y JavaFX convivan en el *classpath*) |
| Hibernate ORM 7.4 + Jakarta Persistence 3.2 | Mapeo objeto-relacional y consultas HQL |
| JavaFX 21.0.6 + FXML + Scene Builder | Interfaz gráfica |
| MySQL 8 (`mysql-connector-j`) | Base de datos |
| Lombok | `@Data` en las entidades y `@RequiredArgsConstructor` en controladores y servicios |
| Maven (con *wrapper*) | Construcción y ejecución |
| JUnit 5 | Pruebas unitarias del modelo, los filtros y las validaciones de los servicios |

> **Compatibilidad:** el `pom.xml` fija `source`/`target` 27. Si compilas con otro JDK, ajusta esos valores (JDK 21 o 25 LTS son compatibles con JavaFX 21.0.6).

---

## Arquitectura

La aplicación sigue una arquitectura **por capas**, con el patrón *Repository* del proyecto de ejemplo del profesor (`HelloHibernateG1`). Cada capa solo conoce a la de debajo y las dependencias se **inyectan por constructor**.

```mermaid
flowchart TD
    V["Vistas FXML + style.css<br/>(Scene Builder)"] -->|"eventos @FXML"| C["Controladores JavaFX<br/>(ObservableList + bindings)"]
    C --> S["Servicios<br/>(validan y abren la transacción)"]
    S --> R["Repositorios<br/>(Hibernate: getCurrentSession)"]
    R --> H["SessionFactory<br/>(hibernate.cfg.xml)"]
    H --> DB[("MySQL<br/>empresa · oferta · entrevista · nota · contacto")]
    C -.->|"navega con"| N["SceneNavigator + AppContext<br/>+ SidebarController"]
```

**Reparto de responsabilidades**

- **Repositorios:** solo consultan o guardan con la sesión actual (`getCurrentSession()`); **nunca** abren ni cierran transacciones.
- **Servicios:** cada método público es **una transacción** (`begin` / `commit` / `rollback`, centralizado en la clase `Transaccion`), validan los datos y lanzan `IllegalArgumentException` con un mensaje para el usuario.
- **Controladores:** no contienen consultas; solo llaman a los servicios y actualizan la pantalla.

### Estructura del proyecto

```
src/main
├── java/org/example/ejerciciointegrador
│   ├── Launcher.java              main(): lanza la aplicación JavaFX
│   ├── App.java                   start(): crea repositorios y servicios y abre la 1ª pantalla
│   ├── SessionFactoryProvider     singleton del SessionFactory (lee hibernate.cfg.xml)
│   ├── models/                    entidades JPA: Empresa, Oferta, Entrevista, Nota, Contacto
│   │   └── estadisticas/          records con los resultados de las estadísticas
│   ├── repository/                ← ACCESO A DATOS
│   │   ├── Repository<T,ID>       interfaz genérica: findById, findAll, save, delete
│   │   ├── Empresa/Oferta/Entrevista/Nota/ContactoRepository
│   │   ├── EstadisticasRepository consultas HQL agregadas
│   │   └── FiltroOferta           criterios de búsqueda combinables (record)
│   ├── service/                   ← LÓGICA Y TRANSACCIONES
│   │   ├── Transaccion            ejecuta un bloque en una transacción (commit / rollback)
│   │   ├── Validaciones           utilidades de validación de texto
│   │   ├── Empresa/Oferta/Entrevista/Nota/ContactoService
│   │   ├── EstadisticasService    calcula el panel de estadísticas
│   │   └── CsvImportService       importa el CSV a la BD en una transacción
│   ├── common/
│   │   ├── SceneNavigator         carga FXML, inyecta los controladores y recuerda la vista actual
│   │   ├── AppContext             singleton para pasar datos entre pantallas
│   │   └── Alertas                diálogos de información, error y confirmación
│   └── controllers/               ← INTERFACES (lógica de eventos)
│       ├── SidebarController      menú lateral compartido por todas las pantallas
│       ├── OfertasController, OfertaDetailController, OfertaFormController
│       ├── EmpresasController, EmpresaFormController
│       ├── EntrevistaFormController
│       ├── ContactosController, ContactoFormController
│       └── EstadisticasController
└── resources
    ├── hibernate.cfg.xml          conexión, dialecto, hbm2ddl=validate y entidades mapeadas
    ├── schema.sql                 creación del esquema (se ejecuta a mano en MySQL)
    └── org/example/ejerciciointegrador
        ├── style.css              hoja de estilos «Trackly»
        ├── *.png                  iconos de la interfaz
        └── views/*.fxml           ← vistas diseñadas con Scene Builder

src/test
└── java/...                       pruebas JUnit 5 (modelo, filtros, validaciones y CSV)

docs/                              manual de estilo y prototipo de Figma
ejemplo-candidaturas.csv           CSV de prueba para el botón «Importar CSV»
```

### Capa de acceso a datos (`repository/`, `service/`)

Responde al bloque **Acceso a Datos** del enunciado:

- **Hibernate configurado con `hibernate.cfg.xml`** (MySQL, dialecto, `current_session_context_class=thread`) y un `SessionFactoryProvider` singleton. `hibernate.hbm2ddl.auto=validate`: Hibernate **comprueba** que las tablas coinciden con las entidades, pero no las crea ni las modifica.
- **Todas las entidades mapeadas con anotaciones JPA** (`@Entity`, `@Table`, `@Id`, `@Column`...). Los tipos son *wrapper* (`Long`, `Double`...) y el salario es `BigDecimal` (`DECIMAL(10,2)`).
- **Relaciones:**
  - `Empresa` 1—N `Oferta` y `Empresa` 1—N `Contacto`.
  - `Oferta` 1—N `Entrevista` y `Oferta` 1—N `Nota`.
  - Lado hijo `@ManyToOne`; lado padre `@OneToMany(mappedBy=..., cascade = ALL)`. Los métodos `addOferta`, `addNota`... mantienen sincronizados los dos lados. No se usa `orphanRemoval`, porque una oferta o un contacto pueden cambiar de empresa.
- **Patrón Repository.** `Repository<T, ID>` define `findById` (devuelve `Optional`), `findAll`, `save` (persiste si es nuevo y fusiona si existe) y `delete`.
- **Consultas HQL con parámetros con nombre** y `JOIN FETCH` para evitar el problema N+1. La búsqueda por texto usa una subconsulta `EXISTS` sobre las notas.
- **Edición sin perder datos.** `guardar` carga la entidad gestionada y le copia los campos del formulario, en lugar de hacer `merge` del objeto del formulario (que traería colecciones vacías).
- **Estadísticas con HQL** (`EstadisticasRepository`): ofertas por empresa (`LEFT JOIN` + `GROUP BY`, incluye las empresas con 0 ofertas), reparto por estado y ofertas por mes (`year()` / `month()`). `EstadisticasService` calcula los porcentajes y la **tasa de éxito** (aceptadas ÷ totales) en una sola transacción.
- **Importación del CSV.** `CsvImportService` valida la cabecera y todas las líneas **antes** de tocar la base de datos; después, en una transacción, crea las empresas que no existan y omite las candidaturas ya existentes (mismo título, empresa y fecha), de modo que importar dos veces no duplica datos.
- **Transacciones en varias tablas:** importar el CSV, borrar una empresa (con sus ofertas, contactos, notas y entrevistas) y borrar una oferta (con sus notas y entrevistas), todo con *commit* o *rollback*.

#### Modelo de datos

```mermaid
erDiagram
    EMPRESA ||--o{ OFERTA : "tiene"
    EMPRESA ||--o{ CONTACTO : "tiene"
    OFERTA  ||--o{ ENTREVISTA : "tiene"
    OFERTA  ||--o{ NOTA : "tiene"
    EMPRESA {
        bigint id PK
        string nombre
        string sector
        string web
        date fechaRegistro
    }
    OFERTA {
        bigint id PK
        bigint id_empresa FK
        string titulo
        text descripcion
        string estado
        date fechaPostulacion
        string enlace
        decimal salario
    }
    ENTREVISTA {
        bigint id PK
        bigint id_oferta FK
        datetime fecha
        string tipo
        text notas
        string resultado
    }
    NOTA {
        bigint id PK
        bigint id_oferta FK
        text texto
        datetime fechaCreacion
    }
    CONTACTO {
        bigint id PK
        bigint id_empresa FK
        string nombre
        string cargo
        string email
        string telefono
    }
```

El campo `estado` solo admite `pendiente`, `entrevista`, `rechazado` o `aceptado` (restricción `CHECK`). Las notas ya no son un texto de la oferta, sino una entidad propia con fecha.

### Capa de interfaz (`controllers/`, `views/`)

Responde al bloque **Desarrollo de Interfaces** del enunciado:

- **Todas las pantallas se maquetan con Scene Builder** (archivos `.fxml`), con estilos en `style.css` siguiendo el manual de estilo de `docs/`.
- **Los controladores usan `ObservableList` y *bindings***: cada tabla tiene una lista observable fija que se recarga con `setAll`; los contadores y el título de los paneles se ligan con `Bindings.size(...)`, y los botones de editar y borrar se activan solo cuando hay una fila seleccionada.
- **Navegación con menú lateral.** `sidebar-view.fxml` se incluye con `<fx:include>` en las pantallas principales. `SidebarController` resalta la sección actual (también en las pantallas de detalle y formulario) y la anuncia a los lectores de pantalla. `SceneNavigator.navigateTo(fxml, titulo)` carga cada vista con `FXMLLoader` y crea el controlador con una *controller factory* que le inyecta sus servicios.
- **Paso de datos entre pantallas.** `AppContext` (singleton) guarda el elemento seleccionado (`oferta`, `empresa`, `entrevista`, `contacto`). Si hay un elemento en el contexto el formulario edita; si no, crea.
- **Validación de campos** en los formularios y en los servicios (campos obligatorios, salario no negativo, enlaces que empiecen por `http`, hora `HH:mm`, formato del email, nombre de empresa no repetido...), con mensajes mediante `Alertas`.
- **Empresa al crear una candidatura.** En el formulario de ofertas la empresa se escribe como texto: si ya existe se reutiliza y, si no, se crea automáticamente. En los filtros del listado, el campo de empresa es un desplegable editable.
- **Accesibilidad.** Los iconos y los gráficos llevan `accessibleText`, la sección actual del menú se anuncia como tal, los formularios de ofertas, empresas y contactos tienen botón por defecto (Intro) y el CSS define un estado de foco visible.

#### Pantallas

| Vista FXML | Controlador | Qué hace |
|---|---|---|
| `sidebar-view` | `SidebarController` | Menú lateral: Candidaturas, Empresas, Contactos y Estadísticas |
| `ofertas-view` | `OfertasController` | Listado de candidaturas en `TableView`, filtros, cambio de estado en la tabla e importar CSV |
| `oferta-detail-view` | `OfertaDetailController` | Información completa de la oferta, datos de la empresa y paneles expandibles de **entrevistas** y **notas** (alta, edición y borrado) |
| `oferta-form-view` | `OfertaFormController` | Alta y edición de ofertas |
| `empresas-view` | `EmpresasController` | Listado y gestión de empresas |
| `empresa-form-view` | `EmpresaFormController` | Alta y edición de empresas |
| `contactos-view` | `ContactosController` | Listado de contactos de todas las empresas |
| `contactos-form-view` | `ContactoFormController` | Alta y edición de contactos, con selector de empresa |
| `entrevista-form-view` | `EntrevistaFormController` | Alta y edición de entrevistas |
| `estadisticas-view` | `EstadisticasController` | Total de ofertas, tasa de éxito, gráficos de barras (por empresa y por mes) y tabla por estado |

---

## Requisitos del enunciado (v3.0)

| Requisito | Estado |
|---|---|
| Hibernate configurado con `hibernate.cfg.xml` y MySQL | ✅ |
| Todas las entidades mapeadas con anotaciones JPA | ✅ `models/` |
| Todo el acceso con JDBC sustituido por Hibernate | ✅ no queda código JDBC |
| Relaciones `@OneToMany` Empresa→Oferta, Oferta→Entrevista, Oferta→Nota y Empresa→Contacto | ✅ |
| Nuevas entidades `Contacto` y `Nota` (la nota sustituye al texto de la oferta) | ✅ |
| CRUD completo de contactos y notas | ✅ `ContactoService`, `NotaService` |
| Estadísticas con HQL: ofertas por empresa, % de éxito por estado y ofertas por mes | ✅ `EstadisticasRepository` |
| Panel de estadísticas con gráficos o tablas | ✅ `estadisticas-view` (`BarChart` + tabla) |
| Pantalla de contactos (listado + formulario) | ✅ |
| Panel de notas en el detalle de la oferta | ✅ |
| Navegación refinada (menú lateral) | ✅ `sidebar-view` |
| Controladores con `ObservableList` y *bindings* | ✅ |
| Estilo «Trackly» según el manual de estilo y el prototipo de Figma | ✅ `style.css` y vistas (documentos en `docs/`) |
| Accesibilidad | ✅ texto accesible, botones por defecto y foco visible |
| Asistente de IA | ➖ fuera del alcance de esta entrega |
| Pruebas unitarias | ✅ modelo, filtros, validaciones de servicios e importación del CSV |

---

## Instalación y ejecución

### Requisitos previos

- JDK 27 (el configurado en el `pom.xml`; con JDK 21 o 25 LTS hay que ajustar `source`/`target`)
- MySQL 8 en marcha
- No hace falta instalar Maven: el proyecto incluye el *wrapper* (`mvnw`)

### 1. Crear la base de datos

Hibernate está en modo `validate`, así que **no crea las tablas**: hay que ejecutar `src/main/resources/schema.sql` en MySQL antes de arrancar (con MySQL Workbench, con el cliente de IntelliJ o desde la terminal):

```bash
mysql -u root -p < src/main/resources/schema.sql
```

El script crea la base de datos `integrador` y las cinco tablas (`empresa`, `oferta`, `entrevista`, `nota`, `contacto`).

### 2. Configurar la conexión

Edita `src/main/resources/hibernate.cfg.xml` con los datos de tu MySQL:

```xml
<property name="hibernate.connection.url">jdbc:mysql://localhost:3307/integrador</property>
<property name="hibernate.connection.username">root</property>
<property name="hibernate.connection.password">tu-contraseña</property>
```

La URL de ejemplo usa el puerto **3307** (el del entorno de desarrollo); si tu MySQL escucha en el puerto por defecto, cambia `3307` por `3306`. Para ver en consola las consultas SQL que genera Hibernate, pon `hibernate.show_sql` a `true` en ese mismo fichero.

### 3. Ejecutar

```bash
./mvnw clean javafx:run        # Linux / macOS
mvnw.cmd clean javafx:run      # Windows
```

También se puede ejecutar `Launcher` desde IntelliJ IDEA (su `main` es público). Para ejecutar solo las pruebas unitarias:

```bash
./mvnw test          # Linux / macOS
mvnw.cmd test        # Windows
```

### 4. Importar los datos iniciales

En la pantalla **Candidaturas**, pulsa **Importar CSV** y elige el fichero. En el repositorio tienes `ejemplo-candidaturas.csv` listo para probar. Formato esperado (con cabecera, separador `;`, fechas `dd/MM/yyyy`):

```csv
id;titulo;empresa;estado;fechaPostulacion;enlace;notas
1;Desarrollador Java Junior;Indra;pendiente;26/10/2026;https://empleo.example.com/indra/1001;Enviado por el portal de empleo
2;Backend Developer;Accenture;entrevista;20/10/2026;https://empleo.example.com/accenture/2002;Contacto por LinkedIn con la recruiter
```

La columna `id` se ignora (la asigna MySQL). Las empresas que no existan se crean automáticamente y la columna `notas`, si no está vacía, se guarda como una nota de la oferta.

Si quieres una demostración completa, `sql/datos_demo.sql` rellena lo que esté vacío (sector y web de las empresas, salarios, contactos, notas y entrevistas) sin tocar ni duplicar lo que ya tengas; se puede ejecutar varias veces.

## Solución de problemas

- **`Schema-validation: missing table [...]`:** faltan tablas. Ejecuta `schema.sql` en MySQL (paso 1).
- **`Schema-validation: wrong column type`:** la tabla se creó con un esquema anterior. Elimina las tablas viejas y vuelve a ejecutar `schema.sql`.
- **«Access denied for user root»:** revisa usuario y contraseña en `hibernate.cfg.xml`.
- **`Communications link failure`:** comprueba que MySQL esté arrancado y que el puerto de la URL sea correcto (3307 en el entorno de desarrollo, 3306 si es el estándar).
- **`Unknown database 'integrador'`:** la base de datos no existe; ejecuta `schema.sql`, que la crea.
- **El CSV no importa:** la cabecera debe ser exactamente `id;titulo;empresa;estado;fechaPostulacion;enlace;notas`, con `;` como separador y fechas `dd/MM/yyyy`.

---

## Uso de inteligencia artificial

En este proyecto se ha utilizado inteligencia artificial como herramienta de apoyo:

- **Claude (Anthropic):** se ha usado para desarrollar el proyecto (apoyo en el diseño de la arquitectura, la capa de acceso a datos, los controladores y las vistas) y para redactar este `README.md`. Parte del texto y del código de este repositorio procede de Claude.
- **OpenCode:** se ha utilizado como agente de ayuda en el desarrollo.

El resultado generado se ha adaptado y modificado por el equipo durante el desarrollo.
