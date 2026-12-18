package ec.edu.itsqmet.gestionventas.repository;

import ec.edu.itsqmet.gestionventas.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByCedula(String cedula);

    List<Cliente> findByCedulaContainingOrNombresContainingIgnoreCaseOrApellidosContainingIgnoreCase(
            String cedula, String nombres, String apellidos);
}