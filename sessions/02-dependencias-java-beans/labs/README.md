# Laboratorios — Sesión 02

Tres ejercicios para practicar IoC y DI dentro del **mismo proyecto demo de esta sesión**. No crees otro proyecto ni modifiques la sesión 01. Estos enunciados no incluyen soluciones.

## Repaso

Spring administra objetos llamados beans. @Service registra un componente de servicio mediante escaneo; @Autowired marca un punto de inyección. El controller necesita un colaborador y el contenedor se lo entrega. Con un constructor único no es necesario escribir @Autowired.

IoC responde «¿quién crea y conecta los componentes?»; DI responde «¿cómo recibe un componente sus colaboradores?». Una dependencia Maven es una biblioteca, no el objeto que se inyecta.

La demo separó WelcomeController de WelcomeService y conservó GET /api/welcome. Consulta la [guía](../demo/README.md) para repasar constructor, setter y campo.

## Organización y tiempo

### Nivel de los ejercicios

Resuelve los labs con los conceptos básicos practicados en clase: clases y métodos Java, Map con datos fijos, @RestController, @GetMapping, @Service y las formas de inyección por constructor, setter y campo con @Autowired donde corresponda. Prioriza nombres claros y comentarios breves que expliquen la inyección. No se requieren patrones avanzados, nuevas dependencias, bases de datos ni seguridad. El lab 3 combina estos mismos conceptos y toma como guía la prueba sencilla incluida en la demo.

### Soluciones de referencia del docente

La carpeta local `Solucion/` dentro de estos labs contiene un único proyecto Maven ejecutable con las soluciones de referencia de los tres laboratorios. Está excluida mediante .gitignore y no forma parte del repositorio público. Las soluciones mantienen el nivel básico de la clase: servicios con datos fijos, controllers separados y comentarios sobre la inyección. Su README local explica la ejecución, los endpoints, la transición de campo a constructor del lab 3 y las pruebas. Los estudiantes continúan trabajando sobre el demo de sesión 02.

### Tiempo disponible

La práctica completa de clase dura 60 minutos, compartidos con la demo. Comienza el lab 1 si queda tiempo; retoma los pendientes en casa. Las estimaciones siguientes describen esfuerzo de práctica, no bloques adicionales garantizados en clase. El docente indicará fecha y medio de entrega.

Conserva el puerto configurado, los paquetes bajo edu.jhcp.springboot.commerce y Maven **Bundled (Maven 3)**. No añadas dependencias, persistencia, seguridad ni interfaces sin necesidad. Los datos deben ser ficticios y fijos.

Antes de cada ejercicio: formula el problema, identifica responsabilidades, implementa, comprueba, registra un fallo y propone una mejora. Mantén funcionando /api/welcome y la versión final por constructor de WelcomeController.

## Lab 1 — Información de la tienda por constructor · Básico

**Tiempo orientativo:** 15 minutos. Adecuado para comenzar en clase.

**Problema:** queremos reutilizar los datos de la tienda sin mezclarlos con el código HTTP.

**Tareas:**

1. Crea la clase **StoreService** en el paquete edu.jhcp.springboot.commerce.service y anótala con **@Service** para que Spring la registre.
2. Dentro del servicio crea el método público **getStore()**, sin parámetros, que retorne **Map<String, String>**. Prepara datos fijos con las claves y valores de la tabla siguiente.
3. Crea **StoreController** en edu.jhcp.springboot.commerce.controller y anótalo con **@RestController**.
4. Declara un atributo privado **storeService**, de tipo StoreService y **final**. Crea un constructor público **StoreController** que reciba ese servicio y lo asigne al atributo. No necesitas @Autowired porque será el único constructor.
5. Crea el método público **store()**, sin parámetros, con retorno **Map<String, String>**, y anótalo con **@GetMapping("/api/store")**.
6. Haz que store() retorne el resultado de **getStore()** del servicio inyectado. El controller no debe preparar otro mapa ni crear el servicio.
7. Añade un comentario que explique quién crea el bean y cómo llega al constructor; ejecuta la aplicación y consulta la ruta.

**Datos que debe retornar el servicio:**

| Clave | Valor de práctica |
| --- | --- |
| name | Commerce API Store |
| description | Tienda de accesorios de tecnología |
| city | Bucaramanga |

El servicio retorna un mapa Java; Spring MVC lo convierte en JSON al responder. No escribas el JSON como una cadena de texto.

**Pistas:** un Spring bean no necesita un setter para cada atributo. Una instancia creada con new en el controller eludiría el objetivo de DI. Con un único constructor puedes omitir @Autowired.

**Criterios:** /api/store devuelve 200 y los tres campos no vacíos; /api/welcome sigue funcionando. El controller no utiliza new StoreService() ni recibe ApplicationContext para buscarlo manualmente.

**Depuración y mejora:** revisa el paquete y la anotación si el bean no se encuentra. Explica por qué la dependencia puede ser final. Una mejora posible es aclarar el nombre del método sin cambiar la respuesta.

## Lab 2 — Contacto mediante setter · Básico

**Tiempo orientativo:** 15–20 minutos. Puede continuarse en casa.

**Problema:** queremos reconocer la inyección que sucede después de construir el objeto.

**Tareas:**

1. Crea **ContactService** en el paquete service y anótalo con **@Service**.
2. Crea su método público **getContact()**, sin parámetros y con retorno **Map<String, String>**. Utiliza los datos ficticios de la tabla siguiente.
3. Crea **ContactController** en el paquete controller y anótalo con **@RestController**.
4. Declara un atributo privado **contactService**, de tipo ContactService, **sin final**. No lo inicialices creando un servicio.
5. Crea el método público **setContactService**, que reciba un parámetro de tipo ContactService, retorne **void** y asigne el parámetro al atributo. Anota **este método** con **@Autowired**; en este lab la inyección va sobre el setter, no sobre el campo.
6. No es necesario escribir un constructor vacío: si no declaras ningún constructor, Java proporciona uno sin argumentos. Spring primero construye el controller y después llama al setter.
7. Crea el método público **contact()**, sin parámetros y con retorno **Map<String, String>**. Anótalo con **@GetMapping("/api/contact")** y retorna los datos obtenidos mediante **getContact()** del servicio inyectado.
8. Coloca un breakpoint en la asignación del setter y arranca con Debug. Compara el parámetro recibido y el atributo antes y después de ejecutar esa asignación. Continúa el arranque y consulta la ruta.
9. Explica qué ocurriría si alguien construyera el controller con new y llamara a contact() sin pasar por Spring ni invocar el setter.

**Datos que debe retornar el servicio:**

| Clave | Valor de práctica |
| --- | --- |
| email | contacto@example.com |
| phone | +57 000 000 0000 |
| address | Calle Ejemplo 123, local ficticio |

**Pistas:** importa Autowired desde org.springframework.beans.factory.annotation. No confundas el setter Java con la instrucción que permite a Spring inyectar el bean.

**Criterios:** /api/contact devuelve 200 y los tres textos; el setter recibe un objeto no nulo al arrancar con Spring. Conserva las otras rutas.

**Depuración y mejora:** retira temporalmente @Autowired del setter, reinicia y observa el fallo al consultar el endpoint; después restáurala. Explica por qué @Autowired(required = false) no sería una solución: esta operación necesita el servicio y no tiene un comportamiento alternativo sin él.

No utilices datos personales reales. Usa un correo ficticio con dominio example.com y un teléfono como texto.

## Lab 3 — De campo a constructor y diagnóstico de IoC · Intermedio

**Tiempo orientativo:** 25 minutos. Trabajo sugerido para casa si no alcanza el tiempo de clase.

**Problema:** una implementación breve oculta una dependencia; queremos hacerla explícita y comprender cómo probarla.

**Tareas:**

**Primera etapa: inyección por campo.**

1. Crea **ScheduleService** en el paquete service y anótalo con **@Service**.
2. Crea el método público **getSchedule()**, sin parámetros, que retorne **Map<String, String>** con los datos de la tabla siguiente.
3. Crea **ScheduleController** en el paquete controller y anótalo con **@RestController**.
4. Declara un atributo privado **scheduleService**, de tipo ScheduleService, sin final y anotado con **@Autowired**. En esta etapa no agregues un constructor que reciba el servicio ni un setter.
5. Crea el método público **schedule()**, sin parámetros, con retorno **Map<String, String>**. Anótalo con **@GetMapping("/api/schedule")** y delega en **getSchedule()**.
6. Consulta la ruta y guarda el resultado. Explica por qué el campo seguiría sin valor si crearas el controller con new fuera de Spring.

**Datos que debe retornar el servicio:**

| Clave | Valor de práctica |
| --- | --- |
| days | Lunes a viernes |
| openingTime | 08:00 |
| closingTime | 18:00 |

**Segunda etapa: convertir el mismo controller a constructor.**

1. Retira **@Autowired** del campo scheduleService y convierte el atributo en **final**.
2. Crea un constructor público **ScheduleController** que reciba ScheduleService y asigne el colaborador al atributo. Con un único constructor puedes omitir @Autowired.
3. Conserva el método schedule(), la ruta y los datos. No crees otro controller ni otra ruta para esta segunda etapa.
4. Comprueba que el JSON anterior y el nuevo contienen los mismos valores.
5. Retira temporalmente **@Service** de ScheduleService, reinicia y registra el fallo de dependencia no encontrada. Restaura la anotación antes de continuar.

**Tercera etapa: comprobar la delegación sin Spring.**

1. Crea **ScheduleControllerTest** en src/test/java, dentro del paquete edu.jhcp.springboot.commerce.controller. Toma WelcomeControllerTest de la demo como guía.
2. Dentro de la prueba define una clase auxiliar **TestScheduleService** que extienda ScheduleService. Sobrescribe **getSchedule()** con **@Override** para retornar un mapa con days = Sábado, openingTime = 09:00 y closingTime = 12:00.
3. Crea un método de prueba **returnsTheScheduleProvidedByItsCollaborator()**, con retorno void y anotación **@Test** de JUnit Jupiter.
4. En esa prueba crea el colaborador auxiliar y pásalo al constructor de ScheduleController. Invoca **schedule()** y utiliza **assertEquals** para comparar el resultado con el horario de sábado.
5. No anotes esta prueba con @SpringBootTest: el objetivo es comprobar la delegación sin arrancar Spring. Ejecuta Maven test con el controller en su versión final por constructor.

**Pistas:** utiliza una respuesta distintiva en el colaborador de prueba para detectar si el controller ignora la dependencia. JUnit Jupiter ya está disponible en el proyecto; no agregues otra versión. No cambies las pruebas existentes para ocultar fallos.

**Criterios:** la versión entregada usa constructor; /api/schedule mantiene sus campos y las otras rutas funcionan. La prueba pasa sin arrancar el contexto. El registro distingue claramente clase Java, bean registrado y punto de inyección.

**Mejora:** redacta dos ventajas del constructor frente al campo y explica por qué crear manualmente un colaborador en una prueba es válido aunque no lo hagamos dentro del controller de producción.

## Comprobaciones y entrega

| Ruta | Resultado esperado |
| --- | --- |
| /api/welcome | Respuesta original de bienvenida, HTTP 200 |
| /api/store | Nombre, descripción y ciudad; HTTP 200 |
| /api/contact | Correo, teléfono y dirección; HTTP 200 |
| /api/schedule | Días, apertura y cierre; HTTP 200 |

Usa http://localhost:8080 seguido de la ruta, o adapta el puerto configurado. Verifica Content-Type application/json; el orden de propiedades no afecta la validez.

Entrega los cambios en la demo de sesión 02 y un registro breve con:

- Ruta, estado HTTP y JSON observado para cada ejercicio.
- Diferencias entre las tres formas de inyección y función de @Autowired.
- Un error con síntoma, causa, corrección y resultado de repetir la comprobación.
- Resultado de Maven test o verify desde la demo, incluida la prueba del lab 3.

Ejecuta las pruebas con los controllers en su estado final: Welcome, Store y Schedule por constructor; Contact por setter para conservar el ejemplo comparativo. No entregues archivos de IDE, target/, out/ ni secretos. Detén la aplicación al finalizar.

Evaluación: funcionalidad 40 %, comprobaciones 25 %, claridad 20 % y depuración/mejora 15 %, según las [normas del curso](../../../README.md#normas-de-laboratorios).
