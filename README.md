# Java 21: hilos virtuales con descargas simuladas

Proyecto de práctica para consolidar la concurrencia básica en Java y dar el paso a los **hilos virtuales** de Java 21 (Project Loom).

## Qué hace

Simula la descarga de varios ficheros en paralelo. Cada descarga espera un poco, como haría una operación de red, pero en lugar de ocupar un hilo del sistema operativo se ejecuta en un hilo virtual: se pueden lanzar miles de tareas que esperan sin agotar los hilos reales.

- `Executors.newVirtualThreadPerTaskExecutor()` crea un hilo virtual por tarea.
- `invokeAll` lanza todas las tareas y devuelve los `Future` en el mismo orden.
- `Thread.currentThread().isVirtual()` permite comprobar en los tests que las tareas corren de verdad en hilos virtuales.
- El resultado de cada descarga es un `record` inmutable.

## Tecnologías

- Java 21
- Maven
- JUnit 5

## Cómo ejecutarlo

```bash
mvn test
mvn compile exec:java -Dexec.mainClass="es.ignacio.virtualthreads.DescargadorSimulado"
```

O, sin plugin de ejecución, compilando y lanzando la clase principal:

```bash
mvn compile
java -cp target/classes es.ignacio.virtualthreads.DescargadorSimulado
```

## Qué consolida

Concurrencia con `ExecutorService`, `Callable` y `Future`, y el paso nuevo de los hilos virtuales frente a los pools de hilos clásicos: ideales cuando las tareas pasan mucho tiempo esperando (red, disco, base de datos).
