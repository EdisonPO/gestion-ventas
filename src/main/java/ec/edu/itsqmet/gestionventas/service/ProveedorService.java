package ec.edu.itsqmet.gestionventas.service;

import ec.edu.itsqmet.gestionventas.model.Proveedor;
import ec.edu.itsqmet.gestionventas.repository.ProveedorRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProveedorService {

    private final ProveedorRepository repositorio;

    public ProveedorService(ProveedorRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Proveedor> listar(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return repositorio.findAll(Sort.by("razonSocial"));
        }
        return repositorio.findByRucContainingOrRazonSocialContainingIgnoreCase(filtro, filtro);
    }

    public Optional<Proveedor> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    public Proveedor guardar(Proveedor proveedor) {
        return repositorio.save(proveedor);
    }

    public void eliminar(Long id) {
        repositorio.deleteById(id);
    }

    // Regla de negocio: no permitir RUC repetido en otro registro
    public boolean rucDuplicado(Proveedor proveedor) {
        return repositorio.findByRuc(proveedor.getRuc())
                .filter(existente -> !existente.getId().equals(proveedor.getId()))
                .isPresent();
    }

    public long contar() {
        return repositorio.count();
    }
}