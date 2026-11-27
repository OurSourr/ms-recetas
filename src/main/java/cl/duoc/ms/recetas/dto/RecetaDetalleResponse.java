package cl.duoc.ms.recetas.dto;

import java.util.List;

/**
 * DTO de respuesta para consultar el detalle
 * de una receta publicada.
 *
 * Mantiene separados los datos públicos
 * de las entidades de persistencia JPA.
 */
public record RecetaDetalleResponse(
        Integer idReceta,
        String titulo,
        String descripcion,
        List<RecetaIngredienteResponse> ingredientes,
        List<PasoRecetaResponse> pasos
) {

    /**
     * Protege las listas de modificaciones externas
     * y exige que las colecciones no sean nulas.
     */
    public RecetaDetalleResponse {
        ingredientes = List.copyOf(ingredientes);
        pasos = List.copyOf(pasos);
    }
}