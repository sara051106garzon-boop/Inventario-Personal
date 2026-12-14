# Declaración de uso de inteligencia artificial

**Aprendiz:** ______________________________________

**Fecha:** 14 de diciembre de 2026

## Herramienta utilizada

Usé **OpenCode**, un asistente de programación con el modelo **DeepSeek V4.1 Flash Free**, como
apoyo para desarrollar esta prueba técnica.

## Para qué la usé

La usé como se usa la documentación o la ayuda de un compañero: para completar el proyecto,
corregir errores de configuración y redactar la documentación. También la usé para ejecutar
pruebas manuales en el navegador y revisar los resultados.

## Partes del proyecto en las que se usó

- `pom.xml`: dependencias de Jakarta EE, PrimeFaces, Hibernate y MySQL.
- `src/main/resources/META-INF/persistence.xml`: configuración de JPA e Hibernate.
- `src/main/webapp/WEB-INF/web.xml`, `faces-config.xml` y `beans.xml`.
- `src/main/java/com/inventariopersonal/model/`: entidad `Persona` y enums `Ciudad` y
  `EstadoPersona`.
- `src/main/java/com/inventariopersonal/dao/PersonaDAO.java`.
- `src/main/java/com/inventariopersonal/bean/PersonaBean.java`.
- `src/main/java/com/inventariopersonal/util/JpaUtil.java`.
- `src/main/java/com/inventariopersonal/web/FotoServlet.java`.
- `src/main/webapp/index.xhtml`, `resources/css/estilos.css` y `resources/js/app.js`.
- `database/inventario_personal.sql`.
- `README.md`, `docs/EXPLICACION.md` y esta declaración.

## Qué hice yo

- Revisé el código generado y lo ajusté a las reglas de la prueba.
- Ejecuté el script de la base de datos y las pruebas manuales: crear, listar, editar,
  visualizar, inactivar, activar, filtrar y eliminar.
- Comprobé las validaciones (campos obligatorios, identificación repetida, fecha inválida y
  fecha futura) y la carga de la foto.
- Verifiqué que la aplicación compila con `mvn clean package` y se despliega en Payara.
- Revisé la explicación de POO, MVC, SOLID, JPA/Hibernate y JSF/PrimeFaces/AJAX para poder
  sustentarla con mis propias palabras.

> Esta declaración es transparente: la IA se usó como apoyo y no se esconde. Antes de entregar,
> el aprendiz debe leer el código, repetir las pruebas y completar la explicación con sus
> propias palabras, tal como lo pide la prueba.
