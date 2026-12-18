package ec.edu.itsqmet.gestionventas.repository;

import ec.edu.itsqmet.gestionventas.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    Optional<Producto> findByCodigo(String codigo);

    List<Producto> findByCodigoContainingIgnoreCaseOrNombreContainingIgnoreCase(
            String codigo, String nombre);
}