# Demo — Commerce API con JPA y MySQL

Proyecto independiente implementado. Java 21, Spring Boot **4.1.2**, Maven 3 y paquete **edu.jhcp.springboot.commerce**. Tiempo previsto: 55 minutos, incluyendo pruebas y depuración. El margen del bloque de 60 minutos se usa para labs y puede ser cero.

## Problema → Análisis → Diseño

La tienda necesita leer productos almacenados y su categoría. En sesión 02 Spring entregaba un servicio al controller; ahora también entrega un repositorio al servicio.

```text
GET → ProductController → ProductService → ProductRepository → Hibernate → MySQL
                                                                          │
JSON ← objetos Product con Category ←──────────────────────────────────────┘

categories (1) ───────── (N) products
 id                          category_id (FK)
```

JPA define cómo mapear objetos y tablas. Hibernate implementa ese mapeo y ejecuta SQL. Spring Data JPA crea la implementación del repositorio a partir de una interfaz. MySQL conserva las filas aunque detengamos Java.

Las entidades representan datos; no se registran como servicios con @Service. El constructor sin argumentos de una entidad permite que JPA la instancie: no es inyección de dependencias.

## 1. Preparar MySQL y los datos (10 minutos)

Antes de la clase, tener MySQL 8 activo, un cliente como Workbench y acceso a una cuenta local con permisos para preparar la base. No se necesita una base en memoria.

1. Abrir la conexión local en MySQL Workbench.
2. Abrir y ejecutar completo [schema.sql](../database/schema.sql).
3. Abrir y ejecutar completo [data.sql](../database/data.sql).
4. Actualizar Schemas y comprobar la base commerce_s03, tablas categories y products.
5. Ejecutar SELECT * FROM commerce_s03.categories; y SELECT * FROM commerce_s03.products;.

En una base nueva deben aparecer tres categorías y seis productos. category_id es la clave foránea: muchos productos pueden compartir una categoría, y cada producto debe referenciar una existente.

Los scripts se conservan fuera de src/main/resources y se ejecutan **manualmente**, primero esquema y después datos. No contienen DROP ni TRUNCATE. Repetirlos secuencialmente no duplica las filas semilla ni sobrescribe cambios. CREATE TABLE IF NOT EXISTS tampoco actualiza una tabla preexistente incompatible: revisar su estructura si falla la validación.

## 2. Abrir y configurar en IntelliJ (5 minutos)

1. Desde el monorepo abrir el pom.xml de esta carpeta demo como proyecto Maven independiente. No crear otro repositorio Git ni otra carpeta demo dentro de demo.
2. Revisar Project SDK: **21**.
3. En Settings → Build, Execution, Deployment → Build Tools → Maven, elegir **Bundled (Maven 3)** como Maven home path. Configurar importer y runner con JDK 21.
4. Recargar Maven. El proyecto incorpora Spring Web MVC, Spring Data JPA y MySQL Connector/J; Boot administra sus versiones.
5. Crear o editar la configuración de ejecución de DemoApplication. En Environment variables establecer:

| Variable | Valor |
| --- | --- |
| DB_URL | jdbc:mysql://localhost:3306/commerce_s03 |
| DB_USERNAME | Tu usuario local de MySQL |
| DB_PASSWORD | La contraseña de ese usuario |

Las credenciales pertenecen a la configuración local de ejecución; no se escriben en el repositorio. Un archivo .env no se carga automáticamente. La configuración de Maven que ejecute integración también debe recibir estas variables.

En application.properties:

- ddl-auto=validate: Hibernate comprueba el mapeo al arrancar, sin crear ni modificar tablas.
- spring.sql.init.mode=never: Spring Boot no ejecuta scripts SQL automáticamente.
- open-in-view=false: no mantener el contexto de persistencia durante la respuesta web.
- show-sql=true: observar las consultas que Hibernate ejecuta en esta demo.

El proyecto no contiene un ejecutor que inserte datos al arrancar.

## 3. Entidades, relación y repositorio (15 minutos)

Abrir Category y después Product en el paquete entity. Explicar cada anotación antes de pasar al repositorio:

| Elemento | Significado en esta demo |
| --- | --- |
| @Entity | La clase participa en el mapeo JPA |
| @Table | Nombre de la tabla |
| @Id | Identificador persistente |
| @GeneratedValue(IDENTITY) | MySQL asignaría el ID mediante AUTO_INCREMENT al insertar |
| @Column | Columna y características del mapeo; no valida peticiones HTTP |
| BigDecimal / DECIMAL(10,2) | Precio con representación decimal |
| @ManyToOne | Varios Product pueden apuntar a una Category |
| @JoinColumn | category_id guarda en SQL el ID de la categoría |

**Pregunta de predicción:** si dos productos tienen category_id=2, ¿hay dos categorías distintas? No: ambas filas referencian la misma categoría.

Category no tiene List<Product>. Esto mantiene la navegación en una dirección y evita ciclos al convertir a JSON. La demo usa explícitamente EAGER, valor predeterminado de @ManyToOne, para disponer de la categoría al responder. Puede implicar consultas adicionales: es una simplificación introductoria, no una recomendación general de rendimiento.

Abrir ProductRepository:

- JpaRepository<Product, Long> indica la entidad y el tipo de su ID.
- findAll y findById ya están disponibles.
- findByCategory_IdOrderByIdAsc recorre la propiedad category.id y ordena por id; el guion bajo separa las propiedades. Spring Data deriva la consulta del nombre.
- Aunque JpaRepository también ofrece métodos de escritura, esta demo solo utiliza lectura.

## 4. Servicio y parámetros GET (15 minutos)

Abrir ProductService y ProductController. Ambos reciben sus colaboradores mediante constructor único; @Autowired no es obligatorio en ese constructor.

El servicio decide entre listar todo y filtrar. findById devuelve Optional: puede existir un producto o no. El controller comprueba esa ausencia antes de acceder al valor y utiliza ResponseEntity para elegir 200 o 404.

Ejecutar DemoApplication y esperar el mensaje de arranque. Detener antes las demos de otras sesiones si usan el puerto 8080.

| Petición | Entrada y resultado |
| --- | --- |
| GET http://localhost:8080/api/products | Sin parámetros: lista ordenada por ID |
| GET http://localhost:8080/api/products/1 | @PathVariable: 1 identifica un producto |
| GET http://localhost:8080/api/products?categoryId=2 | @RequestParam: filtra la colección por categoría |
| GET http://localhost:8080/api/products/999 | Con los datos iniciales: 404, sin cuerpo |
| GET http://localhost:8080/api/products?categoryId=999 | Con los datos iniciales: 200 y [] |
| GET http://localhost:8080/api/products/abc | 400: abc no se puede convertir a Long |

**Ninguna petición lleva body.** Pueden usarse el navegador, Postman o Insomnia. En los clientes HTTP seleccionar GET, pegar la URL y dejar Body vacío; para el filtro también puede usarse Params con clave categoryId y valor 2.

El detalle del producto 1 debe representar:

```json
{
  "id": 1,
  "name": "Teclado",
  "price": 89.90,
  "available": true,
  "category": {
    "id": 1,
    "name": "Periféricos"
  }
}
```

El precio puede visualizarse como 89.9 según el visor; es el mismo valor numérico. El listado inicial tiene seis productos; categoría 2 contiene los IDs 3 y 4.

Aquí se devuelven entidades directamente para observar el mapeo. Desde sesión 05 se separará el contrato HTTP mediante DTO. No agregar POST, PUT, PATCH ni DELETE todavía.

## 5. Pruebas → Depuración → Mejora (10 minutos)

Comprobar primero las URLs de la tabla y comparar los resultados con Workbench. Detener y arrancar la aplicación, y verificar que los productos permanecen.

Para depurar, colocar un breakpoint en findProducts del controller y enviar ?categoryId=2. Seguir el valor hasta el repositorio y observar el SQL. Después enviar /api/products/abc: Spring rechaza la conversión antes de ejecutar el método; corregir la URL a /1 y repetir. Registrar síntoma, hipótesis, causa y corrección.

| Síntoma | Qué revisar |
| --- | --- |
| Access denied | DB_USERNAME y DB_PASSWORD de la configuración ejecutada |
| Unknown database | Ejecución de schema.sql y DB_URL |
| Schema-validation: missing table/column | Esquema seleccionado y correspondencia con las entidades |
| Connection refused | Servicio MySQL y puerto 3306 |
| Port 8080 already in use | Otra demo aún está activa |
| Lista vacía inesperada | Datos cargados y valor de categoryId |

Como mejora, explicar por qué devolver [] en una búsqueda vacía y 404 en un detalle ausente son resultados distintos. Conectar esa explicación con los labs, sin construir sus soluciones.

## Ejecución y pruebas automatizadas

Desde esta carpeta demo, con JDK 21 y Maven en PATH. Definir primero las variables de conexión, sustituyendo los valores ficticios.

PowerShell:

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/commerce_s03'
$env:DB_USERNAME = 'tu_usuario'
$env:DB_PASSWORD = 'tu_clave_local'
mvn spring-boot:run
```

Bash:

```bash
export DB_URL='jdbc:mysql://localhost:3306/commerce_s03'
export DB_USERNAME='tu_usuario'
export DB_PASSWORD='tu_clave_local'
mvn spring-boot:run
```

Detener con Stop en IntelliJ o Ctrl+C en terminal. La base permanece en MySQL; no hay borrado automático.

| Comando, desde demo | Qué comprueba |
| --- | --- |
| mvn verify | 9 pruebas aisladas de servicio y HTTP, y empaquetado; no requiere MySQL |
| mvn -Pmysql-it verify | Las anteriores y 4 pruebas de integración contra MySQL real con los scripts y variables preparados |

Las pruebas aisladas usan colaboradores simulados y no demuestran que la base funcione. El perfil mysql-it abre un servidor HTTP en un puerto libre y verifica mapeo, relación, consulta derivada, detalle HTTP y ausencia de resultados. No escribe filas. Los datos semilla deben conservarse para esas pruebas.

Verificación realizada: ambos comandos finalizaron con BUILD SUCCESS usando JDK 21, Maven Bundled 3.9.11 y MySQL 8.4.11; 9 pruebas aisladas y 4 de integración sin fallos. Las herramientas de pruebas están disponibles como apoyo docente; los labs no exigen dominar Mockito.

Continuar con los [laboratorios](../labs/README.md).
