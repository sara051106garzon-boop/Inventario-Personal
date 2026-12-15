# Explicación con mis propias palabras

## 1. Programación orientada a objetos (POO)

Una **clase** es un molde y un **objeto** es algo concreto creado a partir de ese molde. En el
proyecto, `Persona` es el molde de una persona y cada fila de MySQL se convierte en un objeto
`Persona`. El **encapsulamiento** está en que sus atributos son `private` y solo se modifican
con métodos públicos. Además de getters y setters, la clase tiene comportamientos propios:
`activar()`, `inactivar()`, `estaActiva()`, `copia()`, `getNombreCompleto()` y
`getFechaNacimientoTexto()`.

La **herencia** y el **polimorfismo** se ven en `FotoServlet`, que hereda de `HttpServlet` y
sobrescribe `doGet`. La **abstracción** se ve en `Ciudad` y `EstadoPersona`, que son enums para
valores fijos del negocio.

## 2. MVC (Modelo, Vista, Controlador)

- **Modelo:** `Persona`, `Ciudad`, `EstadoPersona`, `PersonaDAO` y `JpaUtil`. El DAO es el que
  habla con la base de datos usando JPA.
- **Vista:** `index.xhtml` con componentes de PrimeFaces, más `estilos.css` y `app.js`.
  `FotoServlet` también apoya la vista porque entrega la imagen.
- **Controlador:** `PersonaBean`, que recibe las acciones de la pantalla y llama al DAO.

Al guardar, el formulario llama a `personaBean.guardar()`; el bean valida y llama a
`personaDAO.guardar(persona)`; el DAO abre un `EntityManager`, hace `persist` o `merge` y
confirma la transacción; luego el bean recarga la lista y la vista se actualiza con AJAX. La
vista no tiene SQL ni conoce la base de datos.

## 3. Principios SOLID

El que más se cumple es **SRP (responsabilidad única)**: `Persona` representa los datos,
`PersonaDAO` accede a la base de datos, `PersonaBean` atiende la pantalla, `FotoServlet` entrega
la foto y `JpaUtil` crea la fábrica de conexiones. También hay algo de **OCP** en los enums: si
agrego una ciudad, solo cambio `Ciudad.java` y las consultas siguen funcionando.

No cumplo del todo **DIP**, porque `PersonaBean` hace `new PersonaDAO()` en vez de depender de
una interfaz. Para este proyecto pequeño es más simple, pero si creciera usaría una interfaz e
inyección de dependencias.

## 4. JPA e Hibernate

**JPA** es la especificación de Jakarta EE para trabajar con objetos y bases de datos; define las
anotaciones, el `EntityManager` y JPQL. **Hibernate** es la implementación que genera el SQL y
maneja las transacciones, y se declara en `persistence.xml`.

La entidad `Persona` es el puente con la tabla: `@Entity` y `@Table` indican la tabla, `@Id` y
`@GeneratedValue` la llave automática, `@Column` los campos, `@Enumerated(EnumType.STRING)`
guarda los enums como texto y `@Lob` guarda la foto como `LONGBLOB`. En `PersonaDAO` uso JPQL,
por ejemplo: `SELECT p FROM Persona p ORDER BY p.apellidos, p.nombres`.

## 5. JSF, PrimeFaces y AJAX

JSF maneja el ciclo de vida de la página y conecta los componentes con el bean. Uso
`@Named("personaBean")` y `@ViewScoped` para que el bean viva mientras estoy en la página.
PrimeFaces aporta `p:dataTable`, `p:dialog`, `p:commandButton`, `p:datePicker`,
`p:selectOneMenu`, `p:tag` y `p:confirmDialog`.

**AJAX** permite enviar y actualizar solo una parte de la página. Al guardar uso
`process="@form"` y `update="@form"`; al eliminar, `process="@this"` y `update="@form"`. El
filtro por estado usa `p:ajax` para actualizar la tabla y el contador sin recargar todo.

La foto se sube con `h:inputFile` dentro de un formulario `multipart/form-data`. El bean recibe
un `Part`, valida el tamaño (máximo 2 MB), la extensión (`.jpg`, `.jpeg` o `.png`) y la firma
real de la imagen, y guarda los bytes en `LONGBLOB`. Si algo no cumple, muestra un mensaje claro
y no guarda la persona.

## 6. Decisiones propias

Hice la **identificación única**: puse `UNIQUE` en MySQL y consulto en el bean antes de guardar,
para evitar duplicados y mostrar un mensaje claro en vez de un error de base de datos. Las
**ciudades son un enum** porque son 10 fijas; si cambiaran con frecuencia, usaría una tabla.

Con más tiempo separaría el DAO con una interfaz, agregaría pruebas con JUnit, usaría paginación
y guardaría las fotos en el sistema de archivos. Lo que menos domino es la configuración de
Hibernate dentro de Payara: apareció un `ClassCircularityError` por la mejora de bytecode y lo
resolví desactivándola en `persistence.xml`, porque la aplicación no la necesita.

## 7. Entorno de ejecución

Payara Server 7.2026.12 y el proyecto usan **JDK 21**
(`C:\Program Files\Java\jdk-21.0.12.1`). Con JDK 17 falla con `UnsupportedClassVersionError`
(versión de clase 65.0). El `pom.xml` fija `maven.compiler.release = 21`.

Para compilar:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
mvn clean package
```

Antes de arrancar reviso los puertos 8080 y 4848:

```powershell
Get-NetTCPConnection -LocalPort 8080,4848 -State Listen -ErrorAction SilentlyContinue
```

Si ambos están en `Listen`, el dominio ya está arriba y paso directo al despliegue. Si no,
arranco `domain1` con `asadmin.bat start-domain domain1`. Si aparece un `BindException` o un
timeout de `asadmin`, detengo el dominio con `stop-domain`; si el archivo `pid` está
desactualizado y los puertos siguen ocupados, cierro el proceso con
`Stop-Process -Id <PID> -Force`, reintento el arranque y reviso el log. `list-domains` puede decir `not running` con un
`pid` viejo, así que la comprobación real son los puertos y el log.

## 8. Uso de IA

Está declarado en `docs/DECLARACION_IA.md`. Jakarta EE, JSF, PrimeFaces, JPA y Payara eran
herramientas nuevas para mí, así que usé bastante la IA como apoyo para iniciar y desarrollar la
aplicación, entender cómo se integran sus piezas y construir el paso a paso del despliegue.
También me ayudó a diagnosticar problemas del entorno (JDK, puertos, `pid`, `BindException`,
timeouts) y cuando la aplicación no guardaba los datos al subir una foto. La IA fue apoyo de
aprendizaje y diagnóstico; el desarrollo y las pruebas son míos, y puedo explicar cada parte con
mis propias palabras.
