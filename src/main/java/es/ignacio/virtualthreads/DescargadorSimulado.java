package es.ignacio.virtualthreads;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Proyecto de práctica: lanza muchas tareas que esperan (como descargas)
 * usando hilos virtuales de Java 21, sin crear un hilo del sistema por tarea.
 */
public class DescargadorSimulado {

    public record Resultado(String nombre, int kilobytes, boolean hiloVirtual) {}

    /** Simula descargar un fichero: espera un poco y devuelve su tamaño. */
    public Resultado descargar(String nombre, int kilobytes, long esperaMillis)
            throws InterruptedException {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        if (kilobytes <= 0) {
            throw new IllegalArgumentException("El tamaño debe ser positivo");
        }
        Thread.sleep(esperaMillis);
        return new Resultado(nombre, kilobytes, Thread.currentThread().isVirtual());
    }

    /** Descarga todos los ficheros en paralelo, un hilo virtual por tarea. */
    public List<Resultado> descargarTodos(List<String> nombres)
            throws InterruptedException, ExecutionException {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Callable<Resultado>> tareas = nombres.stream()
                    .<Callable<Resultado>>map(nombre -> () -> descargar(nombre, nombre.length() * 10, 50))
                    .toList();
            List<Future<Resultado>> futuros = executor.invokeAll(tareas);
            // invokeAll devuelve los futuros en el mismo orden que las tareas.
            java.util.List<Resultado> resultados = new java.util.ArrayList<>();
            for (Future<Resultado> futuro : futuros) {
                resultados.add(futuro.get());
            }
            return List.copyOf(resultados);
        }
    }

    public int totalKilobytes(List<Resultado> resultados) {
        return resultados.stream().mapToInt(Resultado::kilobytes).sum();
    }

    public static void main(String[] args) throws Exception {
        DescargadorSimulado descargador = new DescargadorSimulado();
        List<Resultado> resultados = descargador.descargarTodos(
                List.of("informe.pdf", "foto.png", "copia.zip", "notas.txt"));
        resultados.forEach(r -> System.out.printf("%s -> %d KB (hilo virtual: %s)%n",
                r.nombre(), r.kilobytes(), r.hiloVirtual()));
        System.out.println("Total: " + descargador.totalKilobytes(resultados) + " KB");
    }
}
