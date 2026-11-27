package cl.duoc.ms.recetas.dto;

/**
 * Representa la información pública de un ingrediente
 * y su categoría asociada.
 *
 * Evita exponer directamente las entidades JPA
 * a los consumidores de la API.
 */
public record IngredienteResponse(
        Integer idIngrediente,
        String nombre,
        String descripcion,
        Integer idCategoria,
        String nombreCategoria) {

    public IngredienteResponse {

        if (idIngrediente == null || idIngrediente <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del ingrediente debe ser positivo.");
        }

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del ingrediente es obligatorio.");
        }

        if (idCategoria == null || idCategoria <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de la categoría debe ser positivo.");
        }

        if (nombreCategoria == null || nombreCategoria.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la categoría es obligatorio.");
        }

        nombre = nombre.trim();
        nombreCategoria = nombreCategoria.trim();
    }
}