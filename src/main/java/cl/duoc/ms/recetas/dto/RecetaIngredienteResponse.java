package cl.duoc.ms.recetas.dto;

import java.math.BigDecimal;

/**
 * Representa un ingrediente asociado a una receta,
 * incluyendo su cantidad, unidad y obligatoriedad.
 */
public record RecetaIngredienteResponse(
        Integer idIngrediente,
        String nombre,
        BigDecimal cantidad,
        String unidad,
        boolean obligatorio,
        Integer orden
) {
}