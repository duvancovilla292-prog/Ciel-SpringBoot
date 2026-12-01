# Demo — IoC e inyección de dependencias en Commerce API

Proyecto independiente: **commerce-api-s02-demo**. El código incluye tres controllers de bienvenida para comparar constructor, setter y campo. Para reconstruir la demo en clase, usa la sesión 01 como referencia visual y aplica los pasos dentro de esta demo; no edites la sesión 01 ni copies sus carpetas .idea/ o target/.

## 1. Problema y análisis — 5 minutos

En sesión 01, WelcomeController preparaba los datos y atendía HTTP. Ahora queremos que un servicio prepare la bienvenida y el controller solo atienda la petición y delegue.

Distingue dos dependencias:

- Maven: spring-boot-starter-webmvc es una biblioteca declarada en el POM; Spring MVC y Tomcat llegan mediante dependencias transitivas.
- Entre objetos: WelcomeController necesita WelcomeService. Añadir un JAR no equivale a inyectar un objeto.

En IntelliJ abre la ventana Maven y despliega Dependencies para reconocer el starter y sus dependencias. No añadas bibliotecas para esta demostración.

## 2. Abrir y configurar el proyecto

1. Detén la demo de sesión 01 para liberar el puerto 8080.
2. Desde IntelliJ abre **sessions/02-dependencias-java-beans/demo/pom.xml**, elige **Open as Project** y una ventana nueva.
3. Verifica JDK y nivel de lenguaje **21**.
4. En **Settings → Build, Execution, Deployment → Build Tools → Maven → Maven home path**, selecciona **Bundled (Maven 3)**, no Use Maven wrapper.
5. En Importing y Runner selecciona Java 21; aplica y ejecuta **Reload All Maven Projects**.
6. Revisa el POM: Spring Boot **4.1.2**, groupId **edu.jhcp.springboot**, artifactId **commerce-api-s02-demo**. Se conserva la base web y de pruebas de la sesión 01.
7. La raíz del proyecto es **demo/**. Si lo reconstruyes desde Initializr, Name es demo y Location la carpeta de sesión; verifica que no quede demo/demo/. No crees otro repositorio Git.

No hay Maven Wrapper en esta demo: usa Maven integrado en IntelliJ. Los comandos de terminal requieren Maven 3 instalado y disponible como mvn.

## 3. Diseño e implementación guiada — 15 minutos

### Extraer el servicio

Abre [WelcomeService.java](src/main/java/edu/jhcp/springboot/commerce/service/WelcomeService.java). Su paquete es edu.jhcp.springboot.commerce.service.

- @Service hace que el escaneo registre un bean. Es una especialización de @Component que comunica la responsabilidad de servicio.
- getWelcome() devuelve los tres campos de bienvenida; el mensaje actual incluye el prefijo didáctico [Serivce].
- El servicio no conoce rutas HTTP y no convierte manualmente el mapa en JSON.
- No guarda estado de cada visitante ni crea otros servicios.

Antes de ver el controller, pregunta: «¿Quién debe construir WelcomeService?». En Java podríamos usar new, pero dentro de un componente Spring delegamos esa responsabilidad al contenedor.

### Conectar el controller

Abre [WelcomeController.java](src/main/java/edu/jhcp/springboot/commerce/controller/WelcomeController.java).

1. Declara un atributo privado final de tipo WelcomeService.
2. Recíbelo en el constructor y asígnalo al atributo.
3. Haz que welcome() retorne el resultado de welcomeService.getWelcome().
4. Mantén @RestController y @GetMapping("/api/welcome").

El constructor expresa una dependencia obligatoria. Spring encuentra el bean WelcomeService y lo entrega al crear WelcomeController. En este escenario solo hay un candidato de ese tipo. No necesitamos new WelcomeService() en el controller.

### Observar el contenedor

En [DemoApplication.java](src/main/java/edu/jhcp/springboot/commerce/DemoApplication.java), SpringApplication.run devuelve el contexto. Se consulta WelcomeService dos veces y se compara la identidad de los objetos.

Ejecuta main con el botón Run. En consola aparecerá:

> ¿El contexto entrega el mismo WelcomeService? true

Es el alcance singleton predeterminado: una instancia por definición de bean y contexto, no una instancia universal en toda la JVM. La consulta getBean es solo una observación didáctica; no se traslada a los controllers, que reciben sus colaboradores por DI.

IoC es el principio: Spring controla creación y conexión. DI es el mecanismo que permite entregar el servicio al controller. El escaneo parte del paquete de DemoApplication e incluye sus subpaquetes controller y service.

## Comparar las tres formas de inyección

Dedica **15 minutos** a tres ejemplos independientes, disponibles al mismo tiempo. Cada controller tiene su propia ruta y recibe el mismo bean WelcomeService. No reemplaces el código de WelcomeController ni dupliques sus rutas.

| Controller | Punto de inyección | Ruta GET |
| --- | --- | --- |
| WelcomeController | Constructor único | /api/welcome |
| SetterWelcomeController | Setter con @Autowired | /api/welcome/setter |
| FieldWelcomeController | Campo con @Autowired | /api/welcome/field |

### A. Constructor: dependencia explícita

Abre [WelcomeController.java](src/main/java/edu/jhcp/springboot/commerce/controller/WelcomeController.java). Spring entrega WelcomeService como argumento del único constructor. El atributo final queda asignado durante la construcción.

Puedes añadir temporalmente @Autowired al constructor, importando org.springframework.beans.factory.annotation.Autowired. Comprueba que la respuesta es la misma y retira la anotación redundante. Con un único constructor existe DI aunque no aparezca @Autowired.

La prueba WelcomeControllerTest entrega un colaborador de prueba directamente al constructor, sin arrancar Spring. Esta es la forma recomendada para dependencias obligatorias.

### B. Setter: construir y después inyectar

Abre [SetterWelcomeController.java](src/main/java/edu/jhcp/springboot/commerce/controller/SetterWelcomeController.java).

1. Observa el atributo privado sin final: recibirá su valor después de construir el objeto.
2. El constructor sin argumentos permite observar ese primer momento.
3. @Autowired en setWelcomeService indica que Spring debe llamar a ese método y entregarle el bean registrado.
4. welcome() delega en el servicio cuando llega GET /api/welcome/setter.

Para seguir el orden en IntelliJ:

1. Coloca un breakpoint de método en el constructor sin argumentos (clic derecho sobre el margen de su declaración y selecciona el breakpoint de método).
2. Coloca otro breakpoint en la asignación this.welcomeService = welcomeService del setter y uno en el return de welcome().
3. Detén la ejecución anterior y arranca DemoApplication con **Debug**.
4. Al entrar al constructor, inspecciona this.welcomeService: todavía es null.
5. Pulsa **Resume Program**. En el setter, distingue el argumento recibido del atributo, todavía sin asignar; avanza con **Step Over** para observar la asignación.
6. Continúa hasta que el servidor arranque. Abre http://localhost:8080/api/welcome/setter.
7. El breakpoint del método HTTP muestra el servicio ya disponible. Continúa para que el navegador reciba la respuesta.
8. Retira o desactiva los breakpoints antes de consultar las otras rutas.

El constructor y el setter se ejecutan durante la creación de este bean; el método HTTP se ejecuta por cada petición. No asumas un orden de creación entre los tres controllers.

**Setter no significa opcional:** @Autowired usa required=true por defecto. Si se utilizara required=false y no hubiera un bean, Spring omitiría la llamada al setter. Esta bienvenida necesita su servicio, por lo que dejar el atributo null no es una alternativa válida.

SetterWelcomeControllerTest demuestra la diferencia fuera de Spring: construye el controller, llama explícitamente al setter y verifica que se utiliza ese colaborador. Una anotación no hace que un objeto creado manualmente se autoconfigure.

### C. Campo: breve, pero menos explícito

Abre [FieldWelcomeController.java](src/main/java/edu/jhcp/springboot/commerce/controller/FieldWelcomeController.java). @Autowired sobre el atributo indica que Spring debe asignarlo después de construir el objeto. Consulta http://localhost:8080/api/welcome/field.

No hay un constructor que exponga la dependencia ni un setter público para entregarla. Crear este controller directamente con new fuera de Spring dejaría el campo null. Esta forma se conserva como ejemplo comparativo, no como recomendación para los colaboradores obligatorios.

### Registro, búsqueda e inyección son cosas diferentes

- @Service registra WelcomeService mediante el escaneo de componentes.
- getBean obtiene una referencia del contexto: es una búsqueda explícita, no inyección manual.
- Constructor, setter y campo son puntos por los que Spring entrega un colaborador.
- @Autowired solicita la inyección; no registra una clase como bean ni intercepta cada new de Java.
- Los tres controllers son objetos diferentes que comparten una misma instancia de WelcomeService, por su alcance singleton predeterminado.

Como comparación conceptual, @Configuration y un método @Bean también permiten registrar un objeto. No agregues ese registro además de @Service para este servicio: introducirías dos candidatos del mismo tipo. El uso de new dentro de una fábrica @Bean es compatible con IoC porque el objeto retornado queda administrado por Spring.


## 4. Pruebas y depuración — 10 minutos

### Comprobar que el comportamiento se conserva

Abre [http://localhost:8080/api/welcome](http://localhost:8080/api/welcome). Espera HTTP 200, Content-Type application/json y:

```json
{
  "application": "Commerce API",
  "message": "[Serivce] Bienvenido a nuestra tienda",
  "status": "running"
}
```

El orden de las propiedades puede variar. La ruta / puede devolver 404, porque no hemos mapeado la raíz. Comprueba también /api/welcome/setter y /api/welcome/field: deben devolver HTTP 200 y los mismos datos.

### Provocar un fallo de registro

1. Detén la aplicación.
2. Retira temporalmente @Service de WelcomeService.
3. Arranca y lee el error: Spring no encuentra un bean del tipo requerido. main también consulta ese bean, pero la creación de alguno de los controllers falla antes de completar el arranque.
4. Comprueba que la clase existe: el problema no es Maven ni el archivo Java, sino su registro.
5. Restaura @Service, verifica que está bajo el paquete raíz y reinicia.
6. Vuelve a consultar las tres rutas y explica la causa y la corrección.

No «soluciones» el problema añadiendo new en el controller o marcando la dependencia obligatoria como opcional.

### Pruebas de apoyo

Desde IntelliJ usa Maven → Lifecycle → test o verify. También puedes ejecutar las clases de prueba desde sus iconos Run.

- WelcomeControllerTest construye un controller con un servicio de prueba y verifica la delegación sin arrancar Spring.
- SetterWelcomeControllerTest comprueba la delegación al colaborador entregado mediante el setter.
- DemoApplicationTests verifica el bean compartido y las tres rutas mediante peticiones HTTP reales a un servidor con puerto aleatorio.
- Las anotaciones del constructor de una prueba JUnit participan en la integración Spring Test; no deben confundirse con la regla de constructor único de un bean de aplicación.
- JUnit Jupiter **6.0.3** procede de la gestión de versiones de Boot 4.1.2; no añadimos versiones manuales.

Comandos equivalentes, desde esta carpeta demo/, para PowerShell o una terminal Unix con Maven 3 y Java 21 configurados:

```text
mvn test
mvn verify
mvn spring-boot:run
```

Usa Ctrl+C para detener la ejecución en terminal o Stop en IntelliJ. No ejecutes dos copias en el mismo puerto.

## 5. Mejora y práctica — hasta 15 minutos

Explica qué cambió en la organización y qué permaneció igual en el contrato HTTP. Señala las responsabilidades que ahora son explícitas. Continúa con los [tres labs](../labs/README.md) durante el tiempo restante; lo pendiente se retoma en casa.

## Estructura de la demo

```text
demo/
├── README.md
├── pom.xml
└── src/
    ├── main/
    │   ├── java/edu/jhcp/springboot/commerce/
    │   │   ├── DemoApplication.java
    │   │   ├── controller/
    │   │   │   ├── WelcomeController.java
    │   │   │   ├── SetterWelcomeController.java
    │   │   │   └── FieldWelcomeController.java
    │   │   └── service/WelcomeService.java
    │   └── resources/application.properties
    └── test/java/edu/jhcp/springboot/commerce/
        ├── DemoApplicationTests.java
        └── controller/
            ├── WelcomeControllerTest.java
            └── SetterWelcomeControllerTest.java
```

target/ es generado e ignorado; no se entrega. No se usa base de datos ni hay datos persistentes que limpiar.

## Fuentes

- [Spring: DI por constructor y setter](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html).
- [Spring: @Autowired y dependencias requeridas](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html).
