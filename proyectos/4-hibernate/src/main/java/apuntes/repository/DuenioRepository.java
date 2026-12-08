package apuntes.repository;

import apuntes.model.Duenio;

import java.util.List;
import java.util.Optional;

public interface DuenioRepository {

    List<Duenio> listarTodos();

    Optional<Duenio> buscarPorId(int id);

    Optional<Duenio> buscarPorTelefono(String telefono);

    Duenio guardarConMascotas(Duenio duenio);      // cascade: guarda también sus mascotas
}
