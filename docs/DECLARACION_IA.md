# Declaración de uso de inteligencia artificial

## Autoría del proyecto

Desarrollé el proyecto de inventario de personal por mi cuenta: el modelo de datos, la lógica de
negocio, las vistas, las validaciones y las pruebas manuales son trabajo propio. Sin embargo,
las herramientas y el flujo de despliegue eran totalmente nuevos para mí; nunca había desplegado
una aplicación de esta manera. Por eso me apoyé en la inteligencia artificial para construir el
paso a paso del despliegue, entender conceptos y configuraciones que no conocía a fondo y lograr
desplegar la aplicación en Payara Server 7.2026.12 con MySQL 8.0.

La IA fue un apoyo de aprendizaje y de resolución de bloqueos, no un sustituto del desarrollo:
la autoría de la aplicación sigue siendo mía.

## Para qué la usé

1. **Construcción del paso a paso de despliegue:** utilicé la IA para armar y ordenar la
   secuencia de comandos y configuraciones necesarias para llevar la aplicación desde el código
   hasta Payara Server 7.2026.12 con MySQL 8.0, entendiendo qué hace cada paso (compilación con
   Maven, preparación de la base de datos, arranque del dominio, despliegue del `.war` y
   verificación).

2. **Apoyo de OpenCode en el arranque de Payara y el diagnóstico:** en una etapa posterior,
   cuando Payara no quería iniciar y yo no sabía la razón, OpenCode me ayudó a diagnosticar y
   resolver conflictos del entorno. Entre los problemas que revisamos estuvieron:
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

3. **Estudio de códigos y tecnologías:** usé la IA como guía de estudio para leer, entender y
   repasar partes del código y del stack que no manejaba del todo, como la configuración de
   JPA/Hibernate en `persistence.xml`, el flujo de `PersonaDAO`, `PersonaBean` y `FotoServlet`,
   las vistas con JSF/PrimeFaces y AJAX, y los conceptos de POO, MVC y SOLID detrás del
   proyecto.

4. **Redacción y organización de la documentación:** la IA me ayudó a ordenar, corregir y dejar
   coherentes el `README.md`, la explicación conceptual y esta misma declaración, para que los
   pasos documentados coincidieran con lo que realmente funcionó en el entorno.

## Qué hice yo

- Construí y revisé el desarrollo del proyecto y comprobé su funcionamiento general.
- Ejecuté y validé las pruebas manuales de la aplicación en el navegador (CRUD, validaciones,
  filtro por estado, manejo de foto y actualización por AJAX).
- Verifiqué la compilación con `mvn clean package`, el despliegue en Payara y los datos en
  MySQL.
- Estudié el código y preparé la sustentación con mis propias palabras.
