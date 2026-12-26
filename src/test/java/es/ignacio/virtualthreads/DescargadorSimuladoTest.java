package es.ignacio.virtualthreads;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class DescargadorSimuladoTest {

    private final DescargadorSimulado descargador = new DescargadorSimulado();

    @Test
    void descargaTodosEnHilosVirtualesYEnOrden() throws Exception {
        List<DescargadorSimulado.Resultado> resultados =
                descargador.descargarTodos(List.of("a.txt", "bb.txt", "ccc.txt"));

        assertEquals(List.of("a.txt", "bb.txt", "ccc.txt"),
                resultados.stream().map(DescargadorSimulado.Resultado::nombre).toList());
        assertTrue(resultados.stream().allMatch(DescargadorSimulado.Resultado::hiloVirtual));
    }

    @Test
    void sumaElTotalDeKilobytes() throws Exception {
        List<DescargadorSimulado.Resultado> resultados =
                descargador.descargarTodos(List.of("a.txt", "bb.txt"));

        // 5 letras * 10 + 6 letras * 10 = 110 KB
        assertEquals(110, descargador.totalKilobytes(resultados));
    }

    @Test
    void listaVaciaDevuelveListaVacia() throws Exception {
        assertTrue(descargador.descargarTodos(List.of()).isEmpty());
    }

    @Test
    void rechazaDatosNoValidos() {
        assertThrows(IllegalArgumentException.class, () -> descargador.descargar("", 10, 0));
        assertThrows(IllegalArgumentException.class, () -> descargador.descargar("a.txt", 0, 0));
    }
}
