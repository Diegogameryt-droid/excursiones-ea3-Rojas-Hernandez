package cl.duoc.excursiones.dao;

import cl.duoc.excursiones.model.Excursion;

import java.util.List;

/**
 * Contrato de acceso a datos de las excursiones. Dice QUÉ se puede hacer, no CÓMO.
 * Si una operación no puede completarse, lanza {@link PersistenciaException}.
 */
public interface ExcursionDAO {

    /** Todas las excursiones almacenadas, cada una como objeto de su tipo (Trekking o Kayak). */
    List<Excursion> obtenerTodos() throws PersistenciaException;

    /** Guarda una excursión nueva y le asigna el id generado. */
    void insertar(Excursion excursion) throws PersistenciaException;

    /** Modifica la excursión que tiene el id de {@code excursion}. */
    void actualizar(Excursion excursion) throws PersistenciaException;

    /** Elimina la excursión con ese id. */
    void eliminar(int id) throws PersistenciaException;
}
