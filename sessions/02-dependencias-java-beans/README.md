# Sesión 02 — Manejo de dependencias y Java Beans

Estado: demo implementada; tres laboratorios de práctica con enunciados, sin soluciones.

## Problema empresarial y objetivo

Commerce API ya devuelve una bienvenida. Ahora separaremos la atención HTTP de la preparación de sus datos. Al terminar podrás explicar quién crea los objetos, cómo se conectan y por qué el controller recibe un servicio en lugar de construirlo por su cuenta.

## Prerrequisitos y entorno

Haber ejecutado la sesión 01 y reconocer main, @SpringBootApplication, @RestController, @GetMapping y Map. Se utilizan Java 21, Spring Boot **4.1.2**, groupId **edu.jhcp.springboot** y paquete **edu.jhcp.springboot.commerce**. IntelliJ: **Maven home path → Bundled (Maven 3)**.

## Conceptos centrales

| Concepto | Qué significa en esta demo |
| --- | --- |
| Dependencia Maven | Una biblioteca declarada en pom.xml; sus dependencias transitivas llegan a través de ella |
| Dependencia entre objetos | WelcomeController necesita la colaboración de WelcomeService |
| JavaBean tradicional | Convención de objeto Java con propiedades y métodos de acceso, normalmente constructor sin argumentos; no queda administrado por Spring automáticamente |
| Spring bean | Objeto creado o registrado y administrado por el contenedor; no exige seguir todas las convenciones JavaBean |
| IoC | La creación y conexión de componentes se delega al contenedor |
| ApplicationContext | Contenedor que mantiene definiciones y administra beans |
| DI | Forma de proporcionar a un objeto los colaboradores que necesita |
| @Component / @Service | Registran candidatos mediante escaneo; @Service expresa la responsabilidad de servicio |
| @Autowired | Marca un punto de inyección; no registra por sí sola la clase como bean |
| @Configuration / @Bean | Alternativa de registro explícito, introducida como comparación en la guía |

La creación de objetos no desaparece: cambia quién se responsabiliza de ella. Spring construye el servicio antes de entregarlo al constructor del controller. La ejecución de un método del servicio ocurre cuando el controller lo llama.

## Tres formas de inyección

- **Constructor:** para colaboradores obligatorios; hace visibles las dependencias y permite atributos final. Con un único constructor, @Autowired es opcional.
- **Setter:** permite inyectar después de crear el objeto. No implica opcionalidad automáticamente: @Autowired es obligatorio por defecto. Si se usa required=false debe existir un comportamiento válido cuando no hay colaborador.
- **Campo:** @Autowired sobre el atributo. Es breve, pero oculta los requisitos de construcción y complica preparar pruebas sin Spring.

La demo contiene tres controllers independientes que comparten WelcomeService: WelcomeController por constructor (/api/welcome), SetterWelcomeController por setter (/api/welcome/setter) y FieldWelcomeController por campo (/api/welcome/field). Funcionan simultáneamente y devuelven el mismo JSON. El constructor sigue siendo la opción recomendada. Sigue la [guía de comparación y depuración](demo/README.md#comparar-las-tres-formas-de-inyección).

## Flujo de Commerce API

Navegador → WelcomeController → WelcomeService → Map → JSON.

Las tres rutas comparten el mismo JSON de WelcomeService, cuyo mensaje actual incluye el prefijo didáctico [Serivce]. La comparación cambia el mecanismo de inyección, no los datos entre endpoints. No incorporamos JPA, Product, descuentos, seguridad, interfaces artificiales ni diseño REST avanzado.

## Bloque práctico de 60 minutos

| Actividad | Minutos |
| --- | ---: |
| Problema y dos significados de dependencia | 5 |
| Extraer servicio, registrar beans y observar IoC | 15 |
| Comparar constructor, setter, campo y @Autowired | 15 |
| Comprobar y depurar un bean no encontrado | 10 |
| Recapitulación y avance en labs | 15 |
| Total | **60** |

Mantener Problema → Análisis → Diseño → Implementación → Pruebas → Depuración → Mejora. Los labs usan el tiempo sobrante; lo pendiente puede continuarse en casa según el plazo docente.

## Actividades y evidencia

1. Seguir la [demo guiada](demo/README.md), que es un proyecto independiente de la sesión 01.
2. Completar los [tres labs](labs/README.md) sobre esta misma demo.
3. Explicar IoC y DI con los objetos concretos del ejemplo.
4. Reconocer qué anotación registra el servicio y qué mecanismo lo inyecta.
5. Comprobar la respuesta, diagnosticar un fallo de registro y comparar los tres ejemplos sin reemplazarlos, explicando por qué se recomienda constructor.
6. Comparar la prueba sin Spring del controller con la prueba que carga el contexto.

Las pruebas de apoyo usan JUnit Jupiter **6.0.3**, administrado por Boot 4.1.2. El uso real de Boot 4 sustituye la planificación inicial de JUnit 5; no se fuerza una versión anterior. No se exige dominar el código de integración HTTP para completar los labs.

## Referencias

- [Mapa y arquitectura del curso](../../README.md#arquitectura-progresiva-de-commerce-api).
- [Spring: inyección de dependencias](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html).
- [Spring: @Autowired](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired.html).
