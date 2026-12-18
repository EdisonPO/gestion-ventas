package ec.edu.itsqmet.gestionventas.controller;

import ec.edu.itsqmet.gestionventas.service.ClienteService;
import ec.edu.itsqmet.gestionventas.service.ProductoService;
import ec.edu.itsqmet.gestionventas.service.ProveedorService;
import ec.edu.itsqmet.gestionventas.service.VentaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    private final ClienteService clienteService;
    private final ProductoService productoService;
    private final ProveedorService proveedorService;
    private final VentaService ventaService;

    public InicioController(ClienteService clienteService, ProductoService productoService,
                            ProveedorService proveedorService, VentaService ventaService) {
        this.clienteService = clienteService;
        this.productoService = productoService;
        this.proveedorService = proveedorService;
        this.ventaService = ventaService;
    }

    // Pagina principal con el resumen de cada modulo
    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("totalClientes", clienteService.contar());
        model.addAttribute("totalProductos", productoService.contar());
        model.addAttribute("totalProveedores", proveedorService.contar());
        model.addAttribute("totalVentas", ventaService.contar());
        model.addAttribute("montoVendido", ventaService.totalVendido());
        return "index";
    }
}