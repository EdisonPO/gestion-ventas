package ec.edu.itsqmet.gestionventas.service;

import ec.edu.itsqmet.gestionventas.model.Cliente;
import ec.edu.itsqmet.gestionventas.repository.ClienteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClienteService {

    private final ClienteRepository repositorio;

    // Inyeccion de dependencias por constructor
    public ClienteService(ClienteRepository repositorio) {
        this.repositorio = repositorio;
    }

    // READ: listar todos o filtrar por texto
    public List<Cliente> listar(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return repositorio.findAll(Sort.by("apellidos"));
        }
        return repositorio.findByCedulaContainingOrNombresContainingIgnoreCaseOrApellidosContainingIgnoreCase(
                filtro, filtro, filtro);
    }

    // READ: buscar uno por id
    public Optional<Cliente> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    // CREATE y UPDATE: save() inserta si id es null, actualiza si id existe
    public Cliente guardar(Cliente cliente) {
        return repositorio.save(cliente);
    }

    // DELETE
    public void eliminar(Long id) {
        repositorio.deleteById(id);
    }

    // Regla de negocio: no permitir cedula repetida en otro registro
    public boolean cedulaDuplicado(Cliente cliente) {
        return repositorio.findByCedula(cliente.getCedula())
                .filter(existente -> !existente.getId().equals(cliente.getId()))
                .isPresent();
    }

    public long contar() {
        return repositorio.count();
    }
}