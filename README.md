# Sistema Web de Gestión Veterinaria y Control Clínico de Mascotas

Aplicación web desarrollada en **Java** con **Spring Boot**, **Spring Data JPA**, **Thymeleaf** y **MySQL** para administrar de forma integral las operaciones de una clínica veterinaria: registro de mascotas, administración de propietarios, agenda de citas sin empalmes horarios, historial médico, cartilla de vacunación con alertas de refuerzos y panel principal con búsqueda transversal.

---

## Requisitos Previos

Antes de compilar y ejecutar el proyecto, asegúrate de contar con las siguientes herramientas instaladas:

* **Java Development Kit (JDK):** Versión 21. El `pom.xml` configura la compilación para Java 21; Java 17 no es compatible con esta configuración.
* **Apache Maven:** Versión 3.8+ (o utilizar el wrapper `./mvnw` / `mvnw.cmd` incluido en `registro_mascotas/`).
* **MySQL Server:** Versión 8.0 o superior en ejecución (por ejemplo, mediante XAMPP, MySQL Workbench o servicio local).

---

## Instalación y Configuración

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/AnaPaola-Benitez/Sistema-web-de-gestion-veterinaria-y-control-clinico-de-mascotas.git
   cd Sistema-web-de-gestion-veterinaria-y-control-clinico-de-mascotas/registro_mascotas
   ```

2. **Verificar que Maven utiliza Java 21:**
   Dentro de `registro_mascotas/`, ejecuta:
   ```bash
   mvn -version
   ```
   Si utilizas el wrapper incluido, ejecuta `./mvnw --version` en Linux/macOS o `.\mvnw.cmd --version` en Windows. La salida debe indicar `Java version: 21`. Si muestra otra versión, configura `JAVA_HOME` con la ruta de la carpeta raíz de tu instalación del JDK 21 (no la carpeta `bin`) antes de compilar o ejecutar las pruebas.

3. **Configurar la base de datos en MySQL:**
   Crea la base de datos vacía en MySQL o phpMyAdmin (Hibernate generará automáticamente las tablas al iniciar la aplicación):
   ```sql
   CREATE DATABASE IF NOT EXISTS mascotas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
   Hibernate también crea la restricción que impide citas no canceladas en la misma fecha y hora. Si una base existente contiene horarios duplicados, la aplicación detendrá el arranque con un mensaje para revisar esas citas antes de continuar; no se cancelan ni eliminan registros automáticamente.

4. **Verificar credenciales en `application.properties`:**
   Revisa el archivo `registro_mascotas/src/main/resources/application.properties` y ajusta el puerto, usuario o contraseña de MySQL según tu entorno local:
   ```properties
   spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
   spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/mascotas}
   spring.datasource.username=${DB_USERNAME:root}
   spring.datasource.password=${DB_PASSWORD:}

   spring.jpa.show-sql=true
   spring.jpa.hibernate.ddl-auto=update
   ```

---

## Compilación, Ejecución y Pruebas

Todos los comandos Maven deben ejecutarse dentro del directorio `registro_mascotas/` (en Windows puedes sustituir `mvn` por `.\mvnw.cmd`):

* **Compilar el proyecto:**
  ```bash
  mvn clean compile
  ```

* **Ejecutar la aplicación web:**
  ```bash
  mvn spring-boot:run
  ```
  Una vez iniciada, abre tu navegador en:
  * Panel principal: `http://localhost:8080/` o `http://localhost:8080/panel`
  * Gestión de mascotas: `http://localhost:8080/mascotas`
  * Gestión de propietarios: `http://localhost:8080/propietarios`
  * Agenda de citas: `http://localhost:8080/citas`
  * Vacunación pendiente: `http://localhost:8080/vacunacion/pendientes`

* **Ejecutar las pruebas automatizadas sin MySQL (JUnit 5):**
  ```bash
  mvn test
  ```
  Estas pruebas no requieren MySQL. Este comando no incluye la prueba de integración `RegistroMascotasApplicationIT`.
  La regresión de concurrencia de citas utiliza una base H2 aislada en memoria y sincroniza dos transacciones después de consultar la disponibilidad. Comprueba dos altas, dos reprogramaciones y un alta contra una reprogramación para el mismo horario: solo una operación se confirma y la otra recibe el mensaje de conflicto. También verifica horarios distintos, cancelaciones y reutilización de horarios.

* **Ejecutar la prueba de integración del contexto de Spring Boot:**
  Primero asegúrate de que MySQL 8 esté en ejecución, que exista la base de datos `mascotas` y que las credenciales estén configuradas como se indica en los pasos de instalación. Después ejecuta:
  ```bash
  mvn -Dtest=RegistroMascotasApplicationIT test
  ```
  En Windows, con el wrapper incluido:
  ```powershell
  .\mvnw.cmd -Dtest=RegistroMascotasApplicationIT test
  ```
  La prueba carga el contexto completo de Spring Boot y comprueba su conexión con MySQL; no es necesario iniciar la aplicación en otra terminal. Se invoca explícitamente porque el nombre terminado en `IT` no forma parte de la selección predeterminada de `mvn test`.

* **Generar la documentación técnica HTML con Javadoc:**
  ```bash
  mvn javadoc:javadoc
  ```
  Los archivos HTML generados se crean en `registro_mascotas/target/site/apidocs/` (o `target/reports/apidocs/`) y se publican en la carpeta `docs/` de la raíz del repositorio.

---

## Estructura de Carpetas

```text
Sistema-web-de-gestion-veterinaria-y-control-clinico-de-mascotas/
├── docs/                                         # Documentación HTML generada con Javadoc y diagrama de clases UML
├── README.md                                     # Guía general de instalación, uso y arquitectura del proyecto
└── registro_mascotas/                            # Proyecto Maven (Spring Boot)
    ├── pom.xml                                   # Dependencias y configuración de compilación Maven
    ├── mvnw / mvnw.cmd                           # Maven Wrapper multiplataforma
    └── src/
        ├── main/
        │   ├── java/arqui/registro_mascotas/
        │   │   ├── App.java                      # Punto de entrada de Spring Boot
        │   │   ├── ManejadorDeExcepciones.java   # Manejo global de excepciones (@ControllerAdvice)
        │   │   ├── Modelo/                       # Entidades JPA y enumeraciones (Mascota, Propietario, Cita, EstadoCita, AtencionClinica, RegistroVacunacion)
        │   │   ├── BD/                           # Repositorios Spring Data JPA (RepositorioMascotas, RepositorioPropietario, RepositorioCita, RepositorioHistorialMedico, RepositorioVacunacion)
        │   │   ├── Servicio/                     # Lógica de negocio, transacciones y validaciones (ServicioMascota, ServicioPropietario, ServicioCita, ServicioHistorialMedico, ServicioVacunacion, ServicioPanel)
        │   │   └── Controlador/                  # Controladores Spring MVC (ControladorPanel, ControladorMascotas, ControladorPropietario, ControladorCita, ControladorHistorialMedico, ControladorVacunacion)
        │   └── resources/
        │       ├── application.properties        # Configuración de conexión a MySQL e Hibernate
        │       └── templates/                    # Vistas Thymeleaf estilizadas con Tailwind CSS
        │           ├── fragments/                # Barra de navegación reutilizable (navbar.html)
        │           ├── panel/                    # Panel principal y búsqueda transversal
        │           ├── mascotas/                 # Alta, edición, listado y confirmación de eliminación
        │           ├── propietarios/             # Alta, edición, listado y consulta de mascotas por titular
        │           ├── citas/                    # Programación, edición y agenda de citas
        │           ├── historial/                # Registro y consulta de atenciones clínicas
        │           ├── vacunacion/               # Cartilla de vacunación y refuerzos pendientes
        │           └── error.html                # Vista de notificación de errores
        └── test/
            └── java/arqui/registro_mascotas/     # Suite de pruebas unitarias e integración con JUnit 5
```

---

## Decisiones Técnicas Principales

1. **Arquitectura en Capas (MVC – Servicio – Repositorio):**
   Se separaron estrictamente las responsabilidades en cuatro paquetes principales (`Controlador`, `Servicio`, `BD` y `Modelo`). Los controladores gestionan únicamente las rutas HTTP y el enlace con las vistas Thymeleaf, mientras que las reglas de negocio y transacciones (`@Transactional`) residen en la capa `Servicio`.
2. **Persistencia con Spring Data JPA e Hibernate:**
   El uso de interfaces que extienden `JpaRepository` elimina consultas SQL repetitivas y garantiza integridad referencial mediante llaves foráneas explícitas (`fk_mascotas_propietario`, `fk_cita_mascota`, `fk_atencion_mascota`, `fk_vacuna_mascota`).
3. **Baja Lógica de Propietarios e Integridad Referencial de Mascotas:**
   * Los propietarios no se eliminan físicamente; el método `darDeBaja()` marca `activo = false` para conservar la trazabilidad histórica de sus mascotas y expedientes clínicos.
   * La eliminación individual o múltiple de mascotas captura `DataIntegrityViolationException` para informar de forma controlada si existen citas, vacunas o atenciones médicas vinculadas.
4. **Control de Disponibilidad de Citas:**
   Antes de programar o reprogramar una cita, `ServicioCita` verifica que no exista otra cita activa (`estado != CANCELADA`) en la misma fecha y hora, excluyendo el propio identificador durante una edición.
   La restricción única `uk_citas_horario_activo` en la base de datos impide que dos solicitudes simultáneas ocupen el mismo horario aunque ambas lo hayan consultado libre. La columna generada `horario_ocupado` vale `1` para las citas no canceladas y `NULL` para las canceladas, lo que permite conservarlas y reutilizar su horario. El servicio usa `saveAndFlush` dentro de la transacción y convierte únicamente la colisión de esta restricción en el mensaje de horario ocupado; una reprogramación rechazada revierte sus cambios. Al arrancar, `VerificadorHorarioCitas` comprueba que el índice esté instalado y detiene el arranque si falta.
5. **Renderizado en el Servidor con Thymeleaf y Tailwind CSS:**
   Las plantillas HTML comparten una barra de navegación modular (`fragments/navbar.html`), validan campos opcionales antes de renderizar y reciben retroalimentación inmediata ante errores de negocio sin perder los datos capturados en los formularios.
6. **Manejo Centralizado de Excepciones:**
   `ManejadorDeExcepciones` (`@ControllerAdvice`) captura excepciones inesperadas en tiempo de ejecución y presenta una pantalla uniforme (`error.html`) con enlaces de recuperación hacia el panel principal y el catálogo de mascotas.
