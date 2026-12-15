# Inventario de Personal

Producto mínimo viable (MVP) para administrar el personal que labora en una empresa.
Permite **crear, listar, visualizar, editar, inactivar y eliminar personas**, con foto opcional
y filtro por estado.

Proyecto hecho con **Jakarta EE 10, JSF 4.0, PrimeFaces 14, JPA 3.1 con Hibernate 6.4,
MySQL 8, HTML, CSS y JavaScript**.

---

## 1. Funcionalidades implementadas

### Nivel imprescindible

- Tabla `persona` creada en MySQL con script SQL.
- Entidad JPA `Persona` con sus atributos y comportamientos.
- Lista de personas con `p:dataTable`.
- Formulario para crear personas.

### Nivel deseable

- Edición de personas usando el mismo formulario.
- Ventana de diálogo para visualizar los datos completos.
- Eliminación con confirmación.
- Validaciones de campos obligatorios, longitudes, identificación y fecha.
- Inactivar y activar personas (desde el formulario y desde la lista).
- Todas las acciones usan AJAX; la página no se recarga completa.

### Nivel opcional

- Foto como anexo opcional (JPG, JPEG o PNG, máximo 2 MB), guardada en la base de datos.
  Se valida la extensión, el tamaño y la firma real del archivo; si no cumple, se muestra
  un mensaje claro y no se guarda la persona.
- Filtro por estado: Todas, Activa o Inactiva.
- Estilos propios con CSS y una función de JavaScript.

### Otros detalles

- 10 ciudades de ejemplo en una lista desplegable.
- Identificación única (no se puede repetir).
- Mensajes de éxito y de error.
- Diseño adaptable a pantallas pequeñas.
- Foto visible en la ventana de visualización.

---

## 2. Tecnologías

| Tecnología | Versión / uso |
|---|---|
| Java | 21 |
| Jakarta EE | 10 |
| JSF (Mojarra) | 4.0 |
| PrimeFaces | 14.0.0 |
| JPA | 3.1 |
| Hibernate | 6.4.4.Final |
| MySQL | 8.0 |
| Payara Server | 7.2026.12 (Jakarta EE 10) |
| Maven | 3.9 o superior |

---

## 3. Estructura del proyecto

```
inventario-personal/
├── database/
│   └── inventario_personal.sql       Script de base de datos y datos de ejemplo
├── docs/
│   ├── EXPLICACION.md                Explicación con palabras propias
│   └── DECLARACION_IA.md             Declaración de uso de inteligencia artificial
├── src/main/java/com/inventariopersonal/
│   ├── bean/PersonaBean.java         Controlador de la vista
│   ├── dao/PersonaDAO.java           Consultas y operaciones con JPA
│   ├── model/Persona.java            Entidad JPA
│   ├── model/Ciudad.java             Enum con las 10 ciudades
│   ├── model/EstadoPersona.java      Enum Activa / Inactiva
│   ├── util/JpaUtil.java             Crea la EntityManagerFactory
│   └── web/FotoServlet.java          Sirve la foto de una persona
├── src/main/resources/META-INF/
│   └── persistence.xml               Configuración de JPA + Hibernate + MySQL
├── src/main/webapp/
│   ├── WEB-INF/web.xml               Configuración de JSF y del servlet de fotos
│   ├── WEB-INF/faces-config.xml
│   ├── WEB-INF/beans.xml
│   ├── resources/css/estilos.css     Estilos propios
│   ├── resources/js/app.js           JavaScript propio
│   └── index.xhtml                   Vista principal con PrimeFaces
└── pom.xml
```

---

## 4. Base de datos

### 4.1 Crear la base de datos

Script: `database/inventario_personal.sql`

Opción recomendada en Windows (evita problemas de acentos):

```powershell
cd C:\dev\inventario-personal
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p
```

Dentro del cliente de MySQL:

```sql
source database/inventario_personal.sql;
exit;
```

También se puede ejecutar desde `cmd`:

```bat
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" --default-character-set=utf8mb4 -u root -p < database\inventario_personal.sql
```

El script:

- Crea la base de datos `inventario_personal` con `utf8mb4`.
- Crea la tabla `persona`.
- Inserta 6 personas de ejemplo (activas e inactivas).

### 4.2 Estructura de la tabla

| Campo | Tipo | Restricción |
|---|---|---|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| `nombres` | VARCHAR(100) | NOT NULL |
| `apellidos` | VARCHAR(100) | NOT NULL |
| `identificacion` | VARCHAR(20) | NOT NULL, UNIQUE |
| `fecha_nacimiento` | DATE | NOT NULL |
| `ciudad` | VARCHAR(30) | NOT NULL, una de las 10 ciudades |
| `estado` | VARCHAR(10) | NOT NULL, ACTIVA o INACTIVA |
| `foto` | LONGBLOB | NULL |
| `foto_nombre` | VARCHAR(150) | NULL |
| `foto_tipo` | VARCHAR(100) | NULL |

### 4.3 Credenciales

La conexión está en `src/main/resources/META-INF/persistence.xml`:

```xml
<property name="jakarta.persistence.jdbc.url"
          value="jdbc:mysql://localhost:3306/inventario_personal?..."/>
<property name="jakarta.persistence.jdbc.user" value="root"/>
<property name="jakarta.persistence.jdbc.password" value="sena"/>
```

Si el usuario o la contraseña de MySQL son diferentes, se cambian allí.

---

## 5. Cómo compilar y ejecutar

### Requisitos

- JDK 21 (`C:\Program Files\Java\jdk-21.0.12.1`) para compilar con Maven y ejecutar
  Payara Server 7.2026.12. Con JDK 17, Payara falla con `UnsupportedClassVersionError`
  (versión de clase 65.0).
- Maven.
- MySQL 8 en el puerto 3306.
- Payara Server 7.2026.12 (o cualquier servidor Jakarta EE 10 con JSF 4).

### Paso 1: crear la base de datos

Ver la sección 4.

### Paso 2: compilar

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
cd C:\dev\inventario-personal
mvn clean package
```

Verifica con `mvn -version` que Maven esté usando Java 21. El `pom.xml` fija
`maven.compiler.release = 21`.

El archivo generado es:

```
target/inventario-personal.war
```

### Paso 3: iniciar Payara

Abre PowerShell y revisa primero si los puertos 8080 (aplicación) y 4848 (administración) ya
están en escucha:

```powershell
Get-NetTCPConnection -LocalPort 8080,4848 -State Listen -ErrorAction SilentlyContinue | Select-Object LocalAddress, LocalPort, State, OwningProcess
```

**Si ambos puertos muestran un proceso en `Listen`**, el dominio ya arrancó antes: **omite
`start-domain domain1`** y pasa directamente al Paso 4. Antes de desplegar, configura JDK 21
en esa misma sesión de PowerShell.

**Si no hay filas**, configura JDK 21 y arranca `domain1` (Payara 7.2026.12 no arranca con JDK 17):

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
& "C:\payara-7.2026.12\payara7\glassfish\bin\asadmin.bat" start-domain domain1
```

Si solo uno de los dos puertos está en escucha, o el proceso no responde, no arranques otra
instancia: revisa el `OwningProcess` y aplica la contingencia de las secciones 11.1 y 11.2.

Anteponer `$env:JAVA_HOME\bin` al `Path` garantiza que `asadmin` use el mismo `java` que se
configuró. Verifica con `java -version`: debe mostrar `21.0.12.1`.

Cuando termine el arranque, confirma que el dominio quedó arriba con
`asadmin.bat list-domains` (debe responder `domain1 running`) o abriendo la aplicación en el
navegador. El arranque puede tardar alrededor de 20 a 30 segundos.

Si aparece `UnsupportedClassVersionError` con `class file version 65.0`, se está usando un JDK
anterior (por ejemplo, JDK 17). Cierra esa sesión de PowerShell, vuelve a configurar
`JAVA_HOME` con la ruta de JDK 21 y arranca de nuevo.

### Paso 4: desplegar

```powershell
& "C:\payara-7.2026.12\payara7\glassfish\bin\asadmin.bat" deploy --force=true "C:\dev\inventario-personal\target\inventario-personal.war"
```

Si la aplicación ya estaba desplegada, `--force=true` la reemplaza.

Ejecuta este comando en la misma sesión de PowerShell del paso 3, porque `asadmin` usa el
`JAVA_HOME` que se configuró allí.

### Paso 5: abrir la aplicación

```
http://localhost:8080/inventario-personal/
```

### Otros comandos útiles

```powershell
# Ver el estado del dominio
& "C:\payara-7.2026.12\payara7\glassfish\bin\asadmin.bat" list-domains

# Ver aplicaciones desplegadas
& "C:\payara-7.2026.12\payara7\glassfish\bin\asadmin.bat" list-applications

# Retirar la aplicación
& "C:\payara-7.2026.12\payara7\glassfish\bin\asadmin.bat" undeploy inventario-personal

# Detener Payara
& "C:\payara-7.2026.12\payara7\glassfish\bin\asadmin.bat" stop-domain domain1
```

---

## 6. Pruebas manuales realizadas

Todas estas pruebas se ejecutaron en el navegador con la aplicación desplegada:

- [x] La página principal abre con la lista de 6 personas y los acentos correctos.
- [x] Crear una persona con foto JPG: se guarda en MySQL y se sirve desde `/foto?id=...`.
- [x] Crear y editar con una foto `.jpeg` (nombre típico de WhatsApp): se acepta y se guarda.
- [x] La foto se sirve con el tipo correcto (`image/jpeg` o `image/png`).
- [x] Editar una persona sin seleccionar otra foto: la foto anterior se conserva.
- [x] Subir un archivo de más de 2 MB: se muestra el mensaje de tamaño y no se guarda.
- [x] Subir un archivo que no es JPG/JPEG/PNG: se muestra el mensaje de formato y no se guarda.
- [x] Visualizar: el diálogo muestra los datos y la foto.
- [x] Inactivar y activar: el estado cambia y el botón cambia de texto.
- [x] Filtrar por estado: con la persona de prueba había 4 activas, 3 inactivas y 7 en total,
      y el contador se actualizaba. Al final se restablecieron los 6 datos de ejemplo
      (4 activas y 2 inactivas).
- [x] Eliminar: primero se cancela la confirmación y luego se confirma; la fila desaparece.
- [x] Formulario vacío: muestra los mensajes de campos obligatorios y no guarda.
- [x] Identificación repetida: muestra el error y no guarda.
- [x] Fecha con texto inválido: muestra el error de conversión y no guarda.
- [x] Fecha de nacimiento futura: muestra el mensaje y no guarda.
- [x] Las acciones son AJAX: no se recarga toda la página.

---

## 7. Decisiones de diseño

1. **Identificación única.** Se declaró `UNIQUE` en MySQL y además el bean consulta antes de
   guardar para mostrar un mensaje claro. Así se evita la misma persona dos veces.
2. **Ciudades como enum.** Las 10 ciudades son fijas; un enum evita una tabla adicional y
   errores de escritura. Si algún día cambian, se agrega o quita un valor en `Ciudad.java`.
3. **Estado como enum.** `EstadoPersona` guarda `ACTIVA` o `INACTIVA` en texto. Es más claro
   que un número y la base también tiene una restricción `CHECK`.
4. **Foto en la base de datos.** Se guarda como `LONGBLOB` para que el respaldo de MySQL incluya
   todo. Se limita a 2 MB porque es un MVP; para muchas fotos sería mejor el sistema de archivos
   o un servicio de almacenamiento. Se aceptan `.jpg`, `.jpeg` y `.png`; se valida el tamaño, la
   extensión y la firma real del archivo, y se muestra un mensaje claro cuando algo no cumple.
5. **Validación en dos lugares.** JSF valida en el formulario (`required`, `validateLength`,
   `validateRegex` y `p:datePicker`) y la entidad tiene anotaciones de Bean Validation
   (`@NotNull`, `@Size`, `@Past`, `@Pattern`).
6. **`@ViewScoped` + `@Named`.** El bean vive mientras se está en la página y se integra con CDI.
7. **DAO con `RESOURCE_LOCAL`.** La aplicación abre y cierra sus propios `EntityManager` y
   maneja transacciones en el DAO. No requiere configurar un pool JTA en Payara.
8. **Mejora de bytecode de Hibernate desactivada.** Payara 7.2026.12 y Hibernate 6.4 tienen un conflicto
   de classloader con el transformador de mejora. Como el proyecto no la necesita, se desactiva
   en `persistence.xml` con `hibernate.enhancer.enable* = false`.
9. **`hibernate.hbm2ddl.auto = none`.** El esquema se crea con el script SQL. Así Hibernate no
   cambia el tipo de la columna `foto` ni modifica las restricciones por su cuenta.

---

## 8. Lo que quedó sin hacer

Son mejoras que no hacían parte del mínimo solicitado:

- Pruebas automatizadas con JUnit (las pruebas fueron manuales).
- Inicio de sesión y roles de usuario.
- Paginación o carga diferida de la lista; hoy se cargan todas las personas.
- Botón para quitar la foto (solo se puede reemplazar por otra).
- Historial de cambios o auditoría.
- Validación de edad mínima o mayoría de edad.
- Exportar la lista a PDF o Excel.
- Mostrar el detalle técnico de un error en pantalla (solo se muestra un mensaje general).

---

## 9. Uso de inteligencia artificial

Está declarado en `docs/DECLARACION_IA.md`. En resumen: el proyecto lo desarrollé por mi cuenta,
pero Jakarta EE, JSF, PrimeFaces, JPA y Payara Server eran herramientas totalmente nuevas para
mí. Aunque antes había trabajado y desplegado con otras tecnologías, este stack no lo conocía,
así que utilicé bastante la IA como apoyo para iniciar y desarrollar la aplicación, entender
cómo se integraban sus piezas y construir el paso a paso del despliegue. También me ayudó cuando
Payara no quería iniciar (JDK 21 frente a JDK 17, procesos anteriores ocupando los puertos
8080/4848 con archivos `pid` desactualizados, `BindException`, tiempos de espera de `asadmin`) y
cuando la aplicación no guardaba los datos al subir una foto. En ese último caso revisamos el
formulario `multipart`, el bean, la entidad y la base de datos, y corregimos la validación de
formato/tamaño y los mensajes de error. La IA fue apoyo de aprendizaje y resolución de bloqueos,
sin restar autoría al desarrollo de la aplicación.

## 10. Explicación con palabras propias

Está en `docs/EXPLICACION.md`: POO, MVC, SOLID, JPA/Hibernate, JSF/PrimeFaces/AJAX y decisiones
propias, con ejemplos tomados de este proyecto.

---

## 11. Problemas comunes

| Problema | Solución |
|---|---|
| `Unknown database 'inventario_personal'` | Ejecutar el script SQL. |
| `Access denied for user 'root'` | Cambiar usuario o contraseña en `persistence.xml`. |
| La tabla no existe | Ejecutar el script SQL; Hibernate no crea el esquema. |
| `ClassCircularityError` con Hibernate | Mantener las propiedades `hibernate.enhancer.enable*` en `false`. |
| La foto da error `Data too long for column 'foto'` | Verificar que la columna sea `LONGBLOB` y que `hbm2ddl.auto` sea `none`. |
| `La foto supera el tamaño máximo de 2 MB` | La imagen es más pesada de lo permitido. Reducirla o comprimirla antes de subirla. |
| `El archivo debe ser una imagen JPG, JPEG o PNG` | El archivo no tiene una extensión o un tipo de imagen permitido. Convertirlo a JPG, JPEG o PNG. |
| `El archivo seleccionado no es una imagen JPG o PNG válida` | El archivo tiene extensión de imagen pero su contenido no es una imagen real (por ejemplo, un archivo renombrado). |
| `UnsupportedClassVersionError` / `class file version 65.0` | Payara se está iniciando con un JDK anterior. Configurar `JAVA_HOME` con JDK 21 y anteponer `$env:JAVA_HOME\bin` al `Path` (ver paso 3). |
| `java.net.BindException: Cannot bind to requested socket address /0.0.0.0:8080` | El puerto 8080 ya está en uso. Revisarlo y liberarlo con los comandos de la sección 11.1. |
| `No response from the Domain Administration Server (domain1) after 600 seconds` | `asadmin` no pudo comunicarse con el dominio. Intentar `stop-domain domain1`; si el `pid` está desactualizado y 8080/4848 siguen en `Listen`, usar `Stop-Process -Id <PID> -Force`, reintentar `start-domain domain1` y, si vuelve a fallar, revisar las últimas 30 líneas del log (sección 11.2). |
| Error 404 | La ruta incluye el nombre del proyecto: `/inventario-personal/`. |

### 11.1 Liberar el puerto 8080 en PowerShell

Si al iniciar Payara aparece:

```
java.net.BindException: Cannot bind to requested socket address /0.0.0.0:8080
```

el puerto 8080 ya está siendo usado (por otra instancia de Payara, Tomcat u otro proceso).

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

# 1. Ver qué proceso está escuchando en el puerto 8080
Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue

# 2. Ver el proceso dueño (usa el PID que aparece en OwningProcess)
Get-Process -Id <PID>

# 3. Liberar el puerto
#    Opción A: detener el dominio de Payara
& "C:\payara-7.2026.12\payara7\glassfish\bin\asadmin.bat" stop-domain domain1

#    Opción B: si stop-domain dice que el dominio no está corriendo pero los
#    puertos siguen ocupados, terminar el proceso dueño
Stop-Process -Id <PID> -Force

# 4. Volver a iniciar Payara
& "C:\payara-7.2026.12\payara7\glassfish\bin\asadmin.bat" start-domain domain1
```

Después de liberar el puerto, la aplicación queda disponible en
`http://localhost:8080/inventario-personal/`.

### 11.2 `No response from the Domain Administration Server (domain1) after 600 seconds`

Este mensaje aparece cuando `asadmin` no logra comunicarse con el dominio después de esperar.
En este proyecto ocurrió porque una instancia anterior de Payara seguía ocupando los puertos
8080 y 4848, aunque `list-domains` decía `domain1 not running` por un archivo `pid`
desactualizado. Pasos para recuperar el dominio:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

# 1. Ver qué procesos ocupan los puertos del servidor
Get-NetTCPConnection -LocalPort 8080,4848 -State Listen -ErrorAction SilentlyContinue

# 2. Ver los procesos java y sus líneas de comando
Get-Process -Name java
Get-CimInstance Win32_Process -Filter "Name='java.exe'" |
    Select-Object ProcessId, CommandLine

# 3. Intentar detener la instancia anterior
& "C:\payara-7.2026.12\payara7\glassfish\bin\asadmin.bat" stop-domain domain1

# Si stop-domain falla porque el pid está desactualizado y los puertos siguen en Listen,
# terminar el proceso dueño de los puertos
Stop-Process -Id <PID> -Force

# 4. Confirmar que los puertos quedaron libres (no debe devolver salida)
Get-NetTCPConnection -LocalPort 8080,4848 -State Listen -ErrorAction SilentlyContinue

# 5. Volver a intentar el arranque con JDK 21
& "C:\payara-7.2026.12\payara7\glassfish\bin\asadmin.bat" start-domain domain1

# 6. Si start-domain vuelve a fallar, revisar las últimas 30 líneas del log
Get-Content "C:\payara-7.2026.12\payara7\glassfish\domains\domain1\logs\server.log" -Tail 30
```

Si `start-domain` vuelve a fallar, revisa la causa en las últimas líneas del log con el comando
del paso 6.

No ejecutes varios `start-domain` al mismo tiempo: el primero que toma el puerto 8080 deja a
los demás con `BindException`.
