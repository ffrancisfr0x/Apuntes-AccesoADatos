package apuntes.repository.hibernate;

import apuntes.model.Duenio;
import apuntes.repository.DuenioRepository;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class DuenioRepositoryHibernate implements DuenioRepository {

    private final SessionFactory sf;

    public DuenioRepositoryHibernate(SessionFactory sf) {
        this.sf = sf;
    }

    @Override
    public List<Duenio> listarTodos() {
        return sf.fromSession(s -> s.createSelectionQuery("from Duenio order by id", Duenio.class).getResultList());
    }

    @Override
    public Optional<Duenio> buscarPorId(int id) {
        return sf.fromSession(s -> Optional.ofNullable(s.find(Duenio.class, id)));
    }

    @Override
    public Optional<Duenio> buscarPorTelefono(String telefono) {
        return sf.fromSession(s -> s.createSelectionQuery("from Duenio d where d.telefono = :tel", Duenio.class)
                .setParameter("tel", telefono)
                .uniqueResultOptional());
    }

    // CASCADE: Duenio tiene cascade = ALL en mascotas, así que UN persist del dueño
    // guarda también todas las mascotas de su lista (un INSERT por cada una).
    @Override
    public Duenio guardarConMascotas(Duenio duenio) {
        sf.inTransaction(s -> s.persist(duenio));
        return duenio;
    }
}
