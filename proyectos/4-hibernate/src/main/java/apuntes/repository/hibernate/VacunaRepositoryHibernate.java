package apuntes.repository.hibernate;

import apuntes.model.Vacuna;
import apuntes.repository.VacunaRepository;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class VacunaRepositoryHibernate implements VacunaRepository {

    private final SessionFactory sf;

    public VacunaRepositoryHibernate(SessionFactory sf) {
        this.sf = sf;
    }

    @Override
    public List<Vacuna> listarTodas() {
        return sf.fromSession(s -> s.createSelectionQuery("from Vacuna order by nombre", Vacuna.class).getResultList());
    }

    @Override
    public Optional<Vacuna> buscarPorNombre(String nombre) {
        return sf.fromSession(s -> s.createSelectionQuery("from Vacuna v where lower(v.nombre) = lower(:n)", Vacuna.class)
                .setParameter("n", nombre)
                .uniqueResultOptional());
    }
}
