package cl.duoc.ms.recetas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import cl.duoc.ms.recetas.model.Ingrediente;

/**
 * Repositorio de persistencia para los ingredientes.
 */
public interface IngredienteRepository
        extends JpaRepository<Ingrediente, Integer> {

    /**
     * Recupera únicamente los ingredientes activos,
     * incluyendo sus categorías asociadas.
     *
     * Evita consultas adicionales y errores de
     * inicialización diferida al construir los DTOs.
     *
     * @return lista de ingredientes activos
     */
    @EntityGraph(attributePaths = "categoria")
    List<Ingrediente> findByActivoTrue();
}