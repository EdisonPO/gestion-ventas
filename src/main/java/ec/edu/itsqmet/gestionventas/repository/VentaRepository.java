package ec.edu.itsqmet.gestionventas.repository;

import ec.edu.itsqmet.gestionventas.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    Optional<Venta> findByNumeroFactura(String numeroFactura);

    List<Venta> findByNumeroFacturaContainingOrCedulaClienteContaining(
            String numeroFactura, String cedulaCliente);

    List<Venta> findAllByOrderByFechaDesc();
}