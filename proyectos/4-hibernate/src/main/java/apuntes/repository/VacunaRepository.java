package apuntes.repository;

import apuntes.model.Vacuna;

import java.util.List;
import java.util.Optional;

public interface VacunaRepository {

    List<Vacuna> listarTodas();

    Optional<Vacuna> buscarPorNombre(String nombre);
}
