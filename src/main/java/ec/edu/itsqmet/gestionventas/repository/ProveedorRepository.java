package ec.edu.itsqmet.gestionventas.repository;

import ec.edu.itsqmet.gestionventas.model.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {

    Optional<Proveedor> findByRuc(String ruc);

    List<Proveedor> findByRucContainingOrRazonSocialContainingIgnoreCase(
            String ruc, String razonSocial);
}