# Laboratorios — Sesión 03

Tres ejercicios sobre la **misma demo de la sesión**, sin crear otro proyecto. Se entregan enunciados, no soluciones. Practicar en el tiempo restante del bloque de 60 minutos y continuar en casa; el docente indicará la fecha de entrega.

## Lo aprendido

JPA mapea objetos a tablas; Hibernate implementa ese trabajo y Spring Data JPA proporciona el repositorio. Product referencia una Category mediante @ManyToOne y una FK. Controller y service usan inyección por constructor. Los GET consultan MySQL sin body: @PathVariable identifica un recurso y @RequestParam permite filtrar.

Preparar la [demo](../demo/README.md) y ejecutar schema.sql y data.sql antes de comenzar. Conservar los datos semilla de IDs 1–6 y las categorías 1–3. No incorporar HTTP de escritura, relaciones bidireccionales, DTO, seguridad ni librerías adicionales.

## Lab 1 — Del registro SQL al JSON (básico, 15–20 minutos)

**Problema:** el equipo de catálogo quiere comprobar que los productos publicados coinciden con los almacenados.

**Análisis y diseño:** escoger un producto semilla y predecir dónde aparece cada columna en el JSON. ¿category_id se convierte en un número aislado o en un objeto Category?

**Tareas:**

1. Consultar el producto y su categoría en Workbench usando SQL conocido.
2. Obtenerlo por su ID en el navegador o cliente HTTP.
3. Elaborar una tabla columna SQL → atributo Java → dato JSON para ID, nombre, precio, disponibilidad y categoría.
4. Reiniciar la aplicación y repetir la consulta para comprobar persistencia.
5. Identificar qué entidad contiene @JoinColumn y explicar por qué.

**Pruebas:** el producto 1 devuelve 200, nombre Teclado y categoría Periféricos. Consultar además un ID inexistente y registrar el 404. No modificar datos para provocar este caso.

**Depuración:** si el valor difiere, revisar primero la base seleccionada y la URL, antes de cambiar el mapeo. **Mejora:** añadir comentarios explicativos propios en Product sobre la diferencia entre PK y FK.

## Lab 2 — Identificador y ausencia (básico, 15–20 minutos)

**Problema:** soporte necesita distinguir un producto inexistente de una URL mal escrita.

**Análisis y diseño:** predecir cuáles peticiones llegan a findById y cuáles son rechazadas antes. Dibujar el recorrido controller → service → repository.

**Tareas:**

1. Ejecutar las peticiones de la tabla y registrar estado, cuerpo y explicación.
2. Colocar un breakpoint en el controller; observar el valor de id.
3. Seguir Optional para un ID existente y uno inexistente; explicar por qué se comprueba isPresent antes de get.
4. Escribir una instrucción breve para soporte que permita corregir una URL inválida.

| Entrada GET | Resultado esperado con la semilla |
| --- | --- |
| /api/products/3 | 200; producto Audífonos |
| /api/products/999 | 404; sin cuerpo |
| /api/products/abc | 400; conversión inválida |

No se exige un formato específico para el cuerpo del 400; el manejo global de errores se estudiará después.

**Depuración:** anotar en cuál caso no se alcanza el breakpoint y por qué. **Mejora:** proponer un mensaje más útil para soporte, solo como explicación documental.

## Lab 3 — Categorías y consultas derivadas (intermedio, 25–30 minutos)

**Problema:** el catálogo necesita comprobar la clasificación de los productos y ofrecer una búsqueda adicional sencilla.

**Análisis y diseño:** partir del filtro por categoryId explicado en clase. Antes de programar, identificar qué cambia para buscar productos por coincidencia exacta de nombre.

**Tareas:**

1. Probar el filtro de categorías 1, 2, 3 y 999; contrastar los IDs con una consulta SQL.
2. Explicar la diferencia entre /api/products/2 y /api/products?categoryId=2.
3. Incorporar una consulta derivada por igualdad de name, siguiendo la convención findBy + nombre de propiedad vista en clase.
4. Conectar esa consulta a un método de servicio y a un GET /api/products/by-name?name=Teclado. Mantener el listado y los filtros existentes.
5. Devolver una lista: puede haber nombres repetidos. Elegir nombres de variables explícitos y mantener DI por constructor.

| Entrada GET | Resultado esperado con la semilla |
| --- | --- |
| /api/products?categoryId=2 | 200; IDs 3 y 4, ambos con categoría 2 |
| /api/products?categoryId=999 | 200; [] |
| /api/products/by-name?name=Teclado | 200; lista con el producto 1 |
| /api/products/by-name?name=ProductoInexistente | 200; [] |

La igualdad de texto sigue las reglas de comparación de MySQL; no se exige distinguir mayúsculas o acentos. No usar consultas por fragmentos ni SQL nativo.

**Pistas:** el nombre del método usa el atributo Java, no el nombre de una variable de URL. Un resultado vacío no es una excepción. Si el mapeo de la nueva URL falla, revisar la ruta y @RequestParam.

**Depuración:** documentar un error de nombre de propiedad o parámetro y su corrección. **Mejora:** explicar por qué una lista es adecuada cuando dos productos pueden tener el mismo nombre.

## Entrega

Entregar los cambios del lab 3 en la demo y un registro breve de los tres ejercicios: predicción, petición, resultado observado, explicación y un fallo corregido. No incluir credenciales, target/ ni archivos de IDE. Para reanudar en casa, anotar el último caso completado.

Aplicar la [rúbrica del curso](../../../README.md#evaluación-orientativa): cumplimiento 40 %, pruebas y evidencia 25 %, claridad 20 % y depuración/mejora 15 %. No se requiere generar otro proyecto, pruebas automatizadas nuevas ni una solución de referencia.
