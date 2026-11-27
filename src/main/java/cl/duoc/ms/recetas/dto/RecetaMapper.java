package cl.duoc.ms.recetas.dto;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import cl.duoc.ms.recetas.model.PasoReceta;
import cl.duoc.ms.recetas.model.Receta;
import cl.duoc.ms.recetas.model.RecetaIngrediente;

/**
 * Centraliza la conversión de entidades JPA
 * a DTOs utilizados en las respuestas REST.
 */
public final class RecetaMapper {

    private RecetaMapper() {
        // Evita instanciar esta clase de utilidades.
    }

    /**
     * Convierte una receta a su representación resumida.
     */
    public static RecetaResponse toResponse(Receta receta) {
        Objects.requireNonNull(
                receta,
                "La receta no puede ser nula.");

        return new RecetaResponse(
                receta.getIdReceta(),
                receta.getTitulo(),
                receta.getDescripcion());
    }

    /**
     * Convierte un paso de preparación a su DTO.
     */
    public static PasoRecetaResponse toPasoResponse(PasoReceta paso) {
        Objects.requireNonNull(
                paso,
                "El paso de preparación no puede ser nulo.");

        return new PasoRecetaResponse(
                paso.getNumeroPaso(),
                paso.getInstruccion());
    }

    /**
     * Convierte un ingrediente asociado a una receta
     * incluyendo cantidad, unidad y obligatoriedad.
     */
    public static RecetaIngredienteResponse toIngredienteResponse(
            RecetaIngrediente ingrediente) {

        Objects.requireNonNull(
                ingrediente,
                "El ingrediente de la receta no puede ser nulo.");

        return new RecetaIngredienteResponse(
                ingrediente.getIngrediente().getIdIngrediente(),
                ingrediente.getIngrediente().getNombre(),
                ingrediente.getCantidad(),
                ingrediente.getUnidad(),
                ingrediente.isObligatorio(),
                ingrediente.getOrden());
    }

    /**
     * Convierte una receta, sus ingredientes y sus pasos
     * a un DTO de detalle.
     */
    public static RecetaDetalleResponse toDetalleResponse(
            Receta receta,
            List<RecetaIngrediente> ingredientes,
            List<PasoReceta> pasos) {

        Objects.requireNonNull(
                receta,
                "La receta no puede ser nula.");

        Objects.requireNonNull(
                ingredientes,
                "La lista de ingredientes no puede ser nula.");

        Objects.requireNonNull(
                pasos,
                "La lista de pasos no puede ser nula.");

        List<RecetaIngredienteResponse> ingredientesResponse = ingredientes.stream()
                .sorted(Comparator.comparing(RecetaIngrediente::getOrden))
                .map(RecetaMapper::toIngredienteResponse)
                .toList();

        List<PasoRecetaResponse> pasosResponse = pasos.stream()
                .map(RecetaMapper::toPasoResponse)
                .toList();

        return new RecetaDetalleResponse(
                receta.getIdReceta(),
                receta.getTitulo(),
                receta.getDescripcion(),
                ingredientesResponse,
                pasosResponse);
    }
}