# Explicación con mis propias palabras

## 1. Programación orientada a objetos (POO)

Una **clase** es un molde que describe qué datos y qué comportamientos tiene algo. Un **objeto**
es una cosa concreta creada a partir de ese molde. En el proyecto, la clase
`com.inventariopersonal.model.Persona` es el molde de una persona, y cada fila que se carga de
MySQL se convierte en un objeto `Persona`.

El **encapsulamiento** se ve en que los atributos de `Persona` son `private` y solo se pueden
cambiar por sus métodos públicos (`getNombres`, `setNombres`, etc.). Eso evita que otra clase
modifique los datos sin control. También agregué comportamientos propios de la persona, no solo
getters y setters:

- `activar()` e `inactivar()` cambian el estado.
- `estaActiva()` responde si está activa.
- `copia()` devuelve una copia para editar sin dañar el objeto que se muestra en la tabla.
- `getNombreCompleto()` y `getFechaNacimientoTexto()` devuelven textos listos para la vista.

Otro pilar que se ve es la **herencia** con **polimorfismo**: `FotoServlet` hereda de
`HttpServlet` y sobrescribe el método `doGet`. El servidor llama a ese método sin saber que es
de mi clase, y eso es polimorfismo. La **abstracción** se ve en `Ciudad` y `EstadoPersona`: son
enums que representan valores fijos del negocio, no texto suelto.

## 2. MVC (Modelo, Vista, Controlador)

- **Modelo:** son los datos y las reglas de acceso a datos. Aquí están
  `Persona.java`, `Ciudad.java`, `EstadoPersona.java`, `PersonaDAO.java` y `JpaUtil.java`.
  `PersonaDAO` es el que habla con la base de datos usando JPA.
- **Vista:** es lo que ve el usuario. Aquí está `src/main/webapp/index.xhtml`, con componentes
  de PrimeFaces, más `resources/css/estilos.css` y `resources/js/app.js`. `FotoServlet` también
  apoya la vista porque entrega la imagen de la persona.
- **Controlador:** es `PersonaBean.java`. Recibe las acciones de la vista (`guardar`,
  `eliminar`, `prepararEdicion`, `cambiarEstado`, `cambiarFiltro`) y llama al DAO.

El recorrido de un guardado es:

1. El usuario llena el formulario en `index.xhtml`.
2. El botón llama a `personaBean.guardar()`.
3. El bean valida y llama a `personaDAO.guardar(persona)`.
4. El DAO abre un `EntityManager`, hace `persist` o `merge` y confirma la transacción.
5. El bean vuelve a cargar la lista y la vista se actualiza con AJAX.

Así la vista no tiene SQL ni conoce la base de datos; solo llama al bean.

## 3. Principios SOLID

El principio que más se cumple es **SRP (responsabilidad única)**:

- `Persona` solo representa los datos y comportamientos de una persona.
- `PersonaDAO` solo se encarga de guardar, listar, buscar y eliminar.
- `PersonaBean` solo atiende la pantalla.
- `FotoServlet` solo entrega la foto.
- `JpaUtil` solo crea la fábrica de conexiones.

También se ve algo de **OCP (abierto/cerrado)** en los enums: si se agrega una ciudad, se
agrega un valor en `Ciudad.java` y el resto del código sigue funcionando sin cambiar las
consultas.

Donde **no** cumplo completamente es en **DIP (inversión de dependencias)**: `PersonaBean`
crea directamente `new PersonaDAO()`, en vez de depender de una interfaz. Para un proyecto
pequeño es más fácil así, pero si creciera, haría una interfaz `PersonaRepositorio` y la
inyectaría. Tampoco uso interfaces para los servicios, así que no puedo decir que aplique los
cinco principios.

## 4. JPA e Hibernate

**JPA** es la especificación de Jakarta EE para trabajar con objetos y bases de datos. Define
las anotaciones (`@Entity`, `@Id`, `@Column`, etc.), el `EntityManager` y el lenguaje JPQL.
**Hibernate** es la implementación que hace el trabajo real: convierte las clases en tablas,
genera el SQL y maneja las transacciones. En `persistence.xml` se declara
`org.hibernate.jpa.HibernatePersistenceProvider` como proveedor.

La entidad `Persona` es el puente entre Java y la tabla `persona`:

- `@Entity` y `@Table(name = "persona")` indican la tabla.
- `@Id` y `@GeneratedValue` indican la llave primaria automática.
- `@Column` indica el nombre y las restricciones de cada campo.
- `@Enumerated(EnumType.STRING)` guarda `Ciudad` y `EstadoPersona` como texto.
- `@Lob` guarda la foto como `LONGBLOB`.

En `PersonaDAO` uso JPQL, por ejemplo:

```java
"SELECT p FROM Persona p ORDER BY p.apellidos, p.nombres"
```

No escribo SQL a mano en el XHTML. Las consultas de la lista, del filtro y de la foto pasan por
el DAO.

## 5. JSF, PrimeFaces y AJAX

JSF es el framework que maneja el ciclo de vida de la página y conecta los componentes con el
bean. Uso `@Named("personaBean")` y `@ViewScoped` para que el bean viva mientras estoy en la
página. PrimeFaces aporta los componentes visuales: `p:dataTable`, `p:dialog`, `p:commandButton`,
`p:datePicker`, `p:selectOneMenu`, `p:tag` y `p:confirmDialog`.

**AJAX** significa que el navegador envía solo una parte de la página y recibe solo la parte que
cambió. En los botones uso dos atributos:

- `process="@form"`: qué se valida y se envía. Al guardar se procesa todo el formulario.
- `update="@form"`: qué se vuelve a dibujar. Al guardar se actualiza el formulario, los mensajes
  y la tabla.

Cuando elimino, el botón usa `process="@this"` y `update="@form"`: no necesito validar el
formulario, solo ejecutar la acción y refrescar la lista. Por eso la página no se recarga
completa: el navegador mantiene el scroll y solo cambia el pedazo actualizado.

El filtro por estado usa `<p:ajax update="tablaPersonas contador"/>`; al cambiar el combo se
vuelve a consultar el DAO y se actualizan la tabla y el contador sin recargar.

La ventana de visualización se abre después del AJAX con
`oncomplete="PF('dialogoVer').show()"`. El JavaScript propio (`irAlFormulario()`) solo hace un
detalle que PrimeFaces no resuelve: llevar al usuario al formulario cuando edita.

La foto se sube con `<h:inputFile>` dentro de un formulario con
`enctype="multipart/form-data"`. El bean recibe el archivo como `Part`, revisa el tamaño
(máximo 2 MB), la extensión (`.jpg`, `.jpeg` o `.png`) y la firma real de la imagen antes de
guardar los bytes en el campo `LONGBLOB`. Si algo no cumple, muestra un mensaje claro y no
guarda la persona. Así se aceptan los `.jpeg` típicos de WhatsApp y no se confía solo en el
tipo que informa el navegador.

## 6. Decisiones propias

**Decisión:** hice la identificación única. En MySQL puse una restricción `UNIQUE` y en el bean
consulto con `buscarPorIdentificacion` antes de guardar. Lo hice porque dos personas no deberían
tener el mismo documento; además, así el usuario recibe un mensaje claro en vez de un error de
base de datos.

**Otra decisión:** las ciudades son un enum y no una tabla aparte. La prueba sugería 10 ciudades
fijas; un enum es más simple y evita una consulta adicional. Si la empresa necesitara agregar
ciudades con frecuencia, cambiaría a una tabla `ciudad`.

**Algo que haría distinto con más tiempo:** separaría el DAO con una interfaz para cumplir mejor
DIP, agregaría pruebas automáticas con JUnit y usaría paginación o carga diferida para listas
grandes. También guardaría las fotos en el sistema de archivos o en un servicio de almacenamiento
en vez de la base de datos, y tendría un botón para quitarlas.

**Lo que menos domino:** la configuración de Hibernate dentro de Payara. Al desplegar apareció un
error de classloader con la mejora de bytecode (`ClassCircularityError`). Lo resolví leyendo el
error y desactivando esa mejora en `persistence.xml`, porque la aplicación no la necesita. Me
gustaría entender mejor ese tema para no depender de esa solución.

## 7. Entorno de ejecución

Payara Server 7.2026.12 y el proyecto se compilan y ejecutan con **JDK 21**
(`C:\Program Files\Java\jdk-21.0.12.1`). No se debe iniciar con JDK 17: el servidor está
compilado para Java 21 (versión de clase 65.0) y falla con `UnsupportedClassVersionError`.
El `pom.xml` fija `maven.compiler.release = 21`.

En PowerShell, configura JDK 21 y compila:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
cd C:\dev\inventario-personal
mvn clean package
```

Antes de arrancar Payara, verifica si los puertos 8080 y 4848 ya están en escucha:

```powershell
Get-NetTCPConnection -LocalPort 8080,4848 -State Listen -ErrorAction SilentlyContinue | Select-Object LocalAddress, LocalPort, State, OwningProcess
```

**Si ambos puertos muestran un proceso en `Listen`**, el dominio ya está arrancado: omite
`start-domain domain1` y pasa directamente al despliegue. Si aún no lo hiciste, configura
JDK 21 en esa misma sesión antes de usar `asadmin`.

**Si no hay filas**, configura JDK 21 y arranca `domain1`:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
& "C:\payara-7.2026.12\payara7\glassfish\bin\asadmin.bat" start-domain domain1
```

Confirma que quedó arriba con `asadmin.bat list-domains` (debe responder `domain1 running`).
Si aparece `java.net.BindException` en `/0.0.0.0:8080`, el puerto sigue ocupado por otra
instancia y hay que liberarlo antes de repetir el arranque.

Si `asadmin` responde `No response from the Domain Administration Server (domain1) after 600
seconds`, normalmente quedó una instancia anterior ocupando 8080/4848 o el arranque falló por
el `BindException`. En ese caso:

1. Intenta detener el dominio con `asadmin.bat stop-domain domain1`.
2. Si el archivo `pid` está desactualizado y 8080/4848 siguen en `Listen`, identifica el PID y
   ejecuta `Stop-Process -Id <PID> -Force`.
3. Vuelve a intentar `start-domain domain1`.
4. Si vuelve a fallar, revisa las últimas 30 líneas del log:

```powershell
Get-Content "C:\payara-7.2026.12\payara7\glassfish\domains\domain1\logs\server.log" -Tail 30
```

`list-domains` puede decir `not running` si el archivo `pid` está desactualizado, así que la
comprobación real son los puertos y el log.

## 8. Uso de IA

Está declarado en `docs/DECLARACION_IA.md`. En resumen: el proyecto lo desarrollé por mi cuenta,
pero Jakarta EE, JSF, PrimeFaces, JPA y Payara Server eran herramientas totalmente nuevas para mí;
antes había trabajado con otras tecnologías, pero no con este stack. Por eso usé bastante la IA
como apoyo para iniciar y desarrollar la aplicación, entender cómo se integran sus piezas y
construir el paso a paso del despliegue. También me ayudó a diagnosticar y resolver problemas
del entorno (JDK 21 frente a JDK 17, procesos anteriores ocupando 8080/4848 con `pid`
desactualizado, `BindException`, tiempos de espera de `asadmin`) y, cuando la aplicación no
guardaba los datos al subir una foto, a revisar el flujo `multipart`, el bean, la entidad y la
base de datos hasta corregirlo y mostrar mensajes claros. La IA fue apoyo de aprendizaje y
resolución de bloqueos, sin restar autoría al desarrollo. El aprendiz revisó el código, ejecutó
las pruebas y puede explicar cada parte con sus propias palabras.