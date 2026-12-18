package ec.edu.itsqmet.gestionventas.service;

import ec.edu.itsqmet.gestionventas.model.Venta;
import ec.edu.itsqmet.gestionventas.repository.VentaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class VentaService {

    private final VentaRepository repositorio;

    public VentaService(VentaRepository repositorio) {
        this.repositorio = repositorio;
    }

    // READ: las ventas mas recientes primero
    public List<Venta> listar(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return repositorio.findAllByOrderByFechaDesc();
        }
        return repositorio.findByNumeroFacturaContainingOrCedulaClienteContaining(filtro, filtro);
    }

    public Optional<Venta> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    // CREATE y UPDATE: el total se calcula antes de guardar
    public Venta guardar(Venta venta) {
        venta.calcularTotal();
        return repositorio.save(venta);
    }

    public void eliminar(Long id) {
        repositorio.deleteById(id);
    }

    public boolean numeroFacturaDuplicado(Venta venta) {
        return repositorio.findByNumeroFactura(venta.getNumeroFactura())
                .filter(existente -> !existente.getId().equals(venta.getId()))
                .isPresent();
    }

    public long contar() {
        return repositorio.count();
    }

    // Suma de todas las ventas registradas
    public BigDecimal totalVendido() {
        return repositorio.findAll().stream()
                .map(Venta::getTotal)
                .filter(t -> t != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}