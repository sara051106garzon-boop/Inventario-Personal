# Declaración de uso de inteligencia artificial

## Herramienta utilizada

Desarrollé el proyecto por mi cuenta y utilicé herramientas de inteligencia artificial (incluyendo
asistentes de programación y apoyo técnico) como consulta y apoyo puntual, principalmente para
resolver problemas de despliegue y para estudiar y comprender códigos o conceptos que no
conocía a fondo.

## Para qué la usé

1. **Resolución de problemas de despliegue:** recurrí a la IA cuando la aplicación no quería
   desplegarse correctamente en Payara 7. Entre los inconvenientes que se presentaron estuvieron:
   - Conflictos de versión y entorno de Java (`JAVA_HOME` / JDK 17 vs. JDK 21) al iniciar o
     administrar el dominio.
   - Registros desactualizados o rutas rotas en el dominio de Payara (como cuando se eliminó
     la carpeta dentro de `applications` con el dominio detenido y Payara seguía buscando la
     ruta anterior o conservaba restos en `autodeploy`), lo que requirió hacer `undeploy` y
     desplegar nuevamente con `asadmin deploy --force=true`.
   - Errores de evaluación de expresiones (`ELException`) en JSF al cargar la vista (`index.xhtml`),
     vinculados a cómo se resolvía o compilaba la acción en el bean y a la necesidad de limpiar,
     reempaquetar con Maven (`mvn clean package`) y redesplegar para que los cambios quedaran
     activos.
   - Verificación del entorno de base de datos en MySQL 8.0 (`MySQL80` activo, existencia de la
     base `inventario_personal` y revisión de `persistence.xml` dentro del `.war`).

2. **Estudio de códigos y tecnologías:** utilicé la IA como guía de estudio para leer, entender
   y repasar partes del código y del stack que no manejaba del todo, como la configuración de
   JPA/EclipseLink en `persistence.xml`, el flujo de `PersonaDAO`, `PersonaBean` y `FotoServlet`,
   las vistas con JSF/PrimeFaces y AJAX, y los conceptos de POO, MVC y SOLID detrás del
   proyecto.

## Qué hice yo

- Construí y revisé el desarrollo del proyecto y comprobé su funcionamiento general.
- Ejecuté y validé las pruebas manuales de la aplicación en el navegador (CRUD, validaciones,
  filtro por estado, manejo de foto y actualización por AJAX).
- Verifiqué la compilación con `mvn clean package`, el despliegue en Payara y los datos en
  MySQL.
- Estudié el código y preparé la sustentación con mis propias palabras.

