# Laboratorios — Sesión 02

Tres ejercicios para practicar IoC y DI dentro del **mismo proyecto demo de esta sesión**. No crees otro proyecto ni modifiques la sesión 01. Estos enunciados no incluyen soluciones.

## Repaso

Spring administra objetos llamados beans. @Service registra un componente de servicio mediante escaneo; @Autowired marca un punto de inyección. El controller necesita un colaborador y el contenedor se lo entrega. Con un constructor único no es necesario escribir @Autowired.

IoC responde «¿quién crea y conecta los componentes?»; DI responde «¿cómo recibe un componente sus colaboradores?». Una dependencia Maven es una biblioteca, no el objeto que se inyecta.

La demo separó WelcomeController de WelcomeService y conservó GET /api/welcome. Consulta la [guía](../demo/README.md) para repasar constructor, setter y campo.

## Organización y tiempo

La práctica completa de clase dura 60 minutos, compartidos con la demo. Comienza el lab 1 si queda tiempo; retoma los pendientes en casa. Las estimaciones siguientes describen esfuerzo de práctica, no bloques adicionales garantizados en clase. El docente indicará fecha y medio de entrega.

Conserva el puerto configurado, los paquetes bajo edu.jhcp.springboot.commerce y Maven **Bundled (Maven 3)**. No añadas dependencias, persistencia, seguridad ni interfaces sin necesidad. Los datos deben ser ficticios y fijos.

Antes de cada ejercicio: formula el problema, identifica responsabilidades, implementa, comprueba, registra un fallo y propone una mejora. Mantén funcionando /api/welcome y la versión final por constructor de WelcomeController.

## Lab 1 — Información de la tienda por constructor · Básico

**Tiempo orientativo:** 15 minutos. Adecuado para comenzar en clase.

**Problema:** queremos reutilizar los datos de la tienda sin mezclarlos con el código HTTP.

**Tareas:**

1. Crea StoreService en el paquete service y regístralo como bean de servicio.
2. Define un método que devuelva name, description y city como textos.
3. Crea StoreController en controller, recibe StoreService por constructor y conserva la referencia en un atributo final.
4. Atiende GET /api/store delegando en el servicio; no construyas los datos en el controller.
5. Añade comentarios breves que expliquen quién crea el servicio y cómo llega al constructor.

**Pistas:** un Spring bean no necesita un setter para cada atributo. Una instancia creada con new en el controller eludiría el objetivo de DI. Con un único constructor puedes omitir @Autowired.

**Criterios:** /api/store devuelve 200 y los tres campos no vacíos; /api/welcome sigue funcionando. El controller no utiliza new StoreService() ni recibe ApplicationContext para buscarlo manualmente.

**Depuración y mejora:** revisa el paquete y la anotación si el bean no se encuentra. Explica por qué la dependencia puede ser final. Una mejora posible es aclarar el nombre del método sin cambiar la respuesta.

## Lab 2 — Contacto mediante setter · Básico

**Tiempo orientativo:** 15–20 minutos. Puede continuarse en casa.

**Problema:** queremos reconocer la inyección que sucede después de construir el objeto.

**Tareas:**

1. Crea ContactService como bean con un método que devuelva email, phone y address, todos de tipo texto y ficticios.
2. Crea ContactController y un setter público anotado con @Autowired para recibir el servicio. En este ejercicio el atributo no será final.
3. Atiende GET /api/contact delegando en ContactService.
4. Coloca un breakpoint en el setter y arranca con Debug. Observa cuándo se asigna el servicio y luego continúa la ejecución.
5. Explica qué ocurriría si alguien construyera el controller con new y llamara al endpoint sin pasar por Spring ni invocar el setter.

**Pistas:** importa Autowired desde org.springframework.beans.factory.annotation. No confundas el setter Java con la instrucción que permite a Spring inyectar el bean.

**Criterios:** /api/contact devuelve 200 y los tres textos; el setter recibe un objeto no nulo al arrancar con Spring. Conserva las otras rutas.

**Depuración y mejora:** retira temporalmente @Autowired del setter, reinicia y observa el fallo al consultar el endpoint; después restáurala. Explica por qué @Autowired(required = false) no sería una solución: esta operación necesita el servicio y no tiene un comportamiento alternativo sin él.

No utilices datos personales reales. Usa un correo ficticio con dominio example.com y un teléfono como texto.

## Lab 3 — De campo a constructor y diagnóstico de IoC · Intermedio

**Tiempo orientativo:** 25 minutos. Trabajo sugerido para casa si no alcanza el tiempo de clase.

**Problema:** una implementación breve oculta una dependencia; queremos hacerla explícita y comprender cómo probarla.

**Tareas:**

1. Crea ScheduleService como bean con days, openingTime y closingTime de texto. Usa un horario fijo coherente.
2. Crea ScheduleController con GET /api/schedule e inyecta inicialmente el servicio en un campo con @Autowired.
3. Comprueba la respuesta y explica por qué el atributo no recibe valor cuando construyes el controller directamente con new fuera de Spring.
4. Refactoriza **ese mismo controller** a inyección por constructor con atributo final. Retira la inyección por campo; no crees una segunda ruta.
5. Comprueba que el JSON no cambió.
6. Retira temporalmente @Service de ScheduleService y reinicia. Registra el mensaje de dependencia no encontrada y restaura el registro.
7. Siguiendo la idea de WelcomeControllerTest, escribe una prueba pequeña que construya ScheduleController con un colaborador de prueba y compruebe que devuelve los datos de ese colaborador, sin cargar Spring.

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
