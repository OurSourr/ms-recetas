package cl.duoc.ms.recetas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import cl.duoc.ms.recetas.controller.RecetaController;
import cl.duoc.ms.recetas.dto.PasoRecetaResponse;
import cl.duoc.ms.recetas.dto.RecetaDetalleResponse;
import cl.duoc.ms.recetas.dto.RecetaIngredienteResponse;
import cl.duoc.ms.recetas.service.RecetaService;

/**
 * Pruebas unitarias del controlador de recetas.
 *
 * Verifican las respuestas HTTP construidas por el
 * controlador sin iniciar el servidor ni acceder
 * a MySQL o al microservicio de Catálogo.
 */
class RecetaControllerTest {

    private RecetaService recetaService;
    private RecetaController recetaController;

    @BeforeEach
    void configurar() {

        recetaService = mock(RecetaService.class);
        recetaController = new RecetaController(recetaService);
    }

    /**
     * Una receta pública válida debe responder con
     * HTTP 200 y conservar sus ingredientes y pasos
     * de preparación.
     */
    @Test
    void debeRetornarDetallePublicoConEstado200() {

        RecetaDetalleResponse detalle = new RecetaDetalleResponse(
                1,
                "Gin Sour",
                "Cóctel con gin.",
                List.of(
                        new RecetaIngredienteResponse(
                                1,
                                "Gin",
                                new BigDecimal("60"),
                                "ml",
                                true,
                                1),
                        new RecetaIngredienteResponse(
                                2,
                                "Limón",
                                new BigDecimal("30"),
                                "ml",
                                true,
                                2)),
                List.of(
                        new PasoRecetaResponse(
                                1, "Agregar hielo."),
                        new PasoRecetaResponse(
                                2, "Mezclar ingredientes.")));

        when(recetaService.obtenerDetalleRecetaPublicada(1))
                .thenReturn(Optional.of(detalle));

        ResponseEntity<RecetaDetalleResponse> respuesta =
                recetaController.obtenerDetalleRecetaPublicada(1);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertSame(detalle, respuesta.getBody());

        // Verifica los ingredientes de la receta.
        assertEquals(2, respuesta.getBody().ingredientes().size());

        assertEquals(
                "Gin",
                respuesta.getBody().ingredientes().get(0).nombre());

        assertEquals(
                new BigDecimal("60"),
                respuesta.getBody().ingredientes().get(0).cantidad());

        assertEquals(
                "ml",
                respuesta.getBody().ingredientes().get(0).unidad());

        assertEquals(
                true,
                respuesta.getBody().ingredientes().get(0).obligatorio());

        // Verifica los pasos de preparación.
        assertEquals(2, respuesta.getBody().pasos().size());

        verify(recetaService).obtenerDetalleRecetaPublicada(1);
    }

    /**
     * Cuando el servicio no encuentra una receta
     * públicamente visible, el controlador responde 404.
     */
    @Test
    void debeRetornar404CuandoRecetaNoEsVisible() {

        when(recetaService.obtenerDetalleRecetaPublicada(99))
                .thenReturn(Optional.empty());

        ResponseEntity<RecetaDetalleResponse> respuesta =
                recetaController.obtenerDetalleRecetaPublicada(99);

        assertEquals(
                HttpStatus.NOT_FOUND,
                respuesta.getStatusCode());

        assertEquals(null, respuesta.getBody());

        verify(recetaService).obtenerDetalleRecetaPublicada(99);
    }
}