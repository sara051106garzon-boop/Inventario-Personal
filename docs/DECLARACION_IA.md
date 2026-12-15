# Declaración de uso de inteligencia artificial

## Autoría y contexto

El proyecto de inventario de personal lo desarrollé yo. La aplicación, sus decisiones, el modelo
de datos, la lógica de negocio y las pruebas son trabajo propio. Sin embargo, este stack era
totalmente nuevo para mí: no conocía a fondo **Jakarta EE, JSF, PrimeFaces, JPA ni Payara
Server**. Aunque antes había trabajado y desplegado aplicaciones con otras herramientas, nunca
lo había hecho con estas, así que utilicé bastante la inteligencia artificial como apoyo para
iniciar y desarrollar la aplicación, investigar cómo funcionaba cada pieza y entender mejor qué
estaba utilizando para construirla.

La IA fue un apoyo de aprendizaje y de resolución de bloqueos, no un sustituto del desarrollo:
la autoría de la aplicación sigue siendo mía.

## Para qué la usé

1. **Inicio y desarrollo con un stack nuevo:** me apoyé en la IA para entender cómo se integran
   Jakarta EE, JSF, PrimeFaces, JPA/Hibernate y Payara Server en una aplicación web, cómo se
   organiza el proyecto y cómo se conectan la vista, el bean, el DAO y la entidad. También la usé
   para resolver dudas de configuración y para revisar el código mientras aprendía las
   herramientas.

2. **Construcción del paso a paso del despliegue:** la IA me ayudó a armar y ordenar la secuencia
   de comandos y configuraciones para llevar la aplicación desde el código hasta Payara Server
   7.2026.12 con MySQL 8.0, entendiendo qué hace cada paso (compilación con Maven, preparación de
   la base de datos, arranque del dominio, despliegue del `.war` y verificación).

3. **Arranque de Payara y diagnóstico del entorno:** cuando Payara no quería iniciar y yo no sabía
   la razón, OpenCode me ayudó a diagnosticar y resolver los conflictos del entorno. Entre los
   problemas que revisamos estuvieron:
   - El uso de JDK 21 frente a JDK 17: Payara 7.2026.12 está compilado para Java 21 y falla con
     `UnsupportedClassVersionError` (versión de clase 65.0) si se inicia con un JDK anterior.
   - Procesos anteriores de Payara ocupando los puertos 8080 y 4848, con archivos `pid`
     desactualizados, lo que hacía que `list-domains` dijera `not running` aunque el proceso
     siguiera vivo.
   - `java.net.BindException: Cannot bind to requested socket address /0.0.0.0:8080` al intentar
     arrancar sobre un puerto ya ocupado.
   - Tiempos de espera de `asadmin` (`No response from the Domain Administration Server...`)
     causados por esos arranques fallidos.
   - Registros desactualizados o rutas rotas en el dominio de Payara (por ejemplo, restos en
     `applications` o `autodeploy`), que requirieron `undeploy` y volver a desplegar con
     `asadmin deploy --force=true`.
   - Errores de evaluación de expresiones (`ELException`) en JSF al cargar `index.xhtml`, que
     obligaron a limpiar, reempaquetar con `mvn clean package` y redesplegar para que los
     cambios quedaran activos.
   - La verificación del entorno de base de datos en MySQL 8.0 (`MySQL80` activo, existencia de
     la base `inventario_personal` y revisión de `persistence.xml` dentro del `.war`).

4. **Subida de fotos:** también tuve problemas al intentar subir fotos, porque la aplicación no me
   dejaba guardar los datos al seleccionar una imagen. Con el apoyo de la IA, incluyendo OpenCode,
   revisamos el formulario `multipart`, el componente de archivo, el bean, la entidad y la base de
   datos hasta entender la causa y corregirla. Ajustamos la validación de formato y tamaño
   (aceptando `.jpg`, `.jpeg` y `.png`), el manejo de nombres de archivo largos, la comprobación
   de que el archivo fuera realmente una imagen y los mensajes de error para que el usuario sepa
   qué pasó cuando una foto no cumple las condiciones.

5. **Estudio de códigos y tecnologías:** usé la IA como guía de estudio para leer, entender y
   repasar partes del código y del stack que no manejaba del todo, como la configuración de
   JPA/Hibernate en `persistence.xml`, el flujo de `PersonaDAO`, `PersonaBean` y `FotoServlet`,
   las vistas con JSF/PrimeFaces y AJAX, y los conceptos de POO, MVC y SOLID detrás del
   proyecto.

6. **Redacción y organización de la documentación:** la IA me ayudó a ordenar, corregir y dejar
   coherentes el `README.md`, la explicación conceptual y esta misma declaración, para que los
   pasos documentados coincidieran con lo que realmente funcionó en el entorno.

## Qué hice yo

- Desarrollé y revisé la aplicación, tomé las decisiones del proyecto y comprobé su
  funcionamiento general.
- Ejecuté y validé las pruebas manuales en el navegador (CRUD, validaciones, filtro por estado,
  subida y reemplazo de foto, y actualización por AJAX).
- Verifiqué la compilación con `mvn clean package`, el despliegue en Payara y los datos en
  MySQL.
- Estudié el código y preparé la sustentación con mis propias palabras.

## Conclusión

En resumen: desarrollé la aplicación y utilicé la IA como apoyo intensivo para aprender
herramientas nuevas, construir el proceso de despliegue, diagnosticar fallos de arranque y de
subida de fotos, y documentar el proyecto de forma clara y coherente.
