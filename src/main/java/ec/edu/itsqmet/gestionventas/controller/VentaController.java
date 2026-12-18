package ec.edu.itsqmet.gestionventas.controller;

import ec.edu.itsqmet.gestionventas.model.Venta;
import ec.edu.itsqmet.gestionventas.service.VentaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/ventas")
public class VentaController {

    private final VentaService servicio;

    public VentaController(VentaService servicio) {
        this.servicio = servicio;
    }

    // Opciones del select de metodo de pago
    @ModelAttribute("metodosPago")
    public List<String> metodosPago() {
        return List.of("Efectivo", "Tarjeta", "Transferencia");
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("ventas", servicio.listar(q));
        model.addAttribute("q", q);
        return "ventas/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        Venta venta = new Venta();
        venta.setFecha(LocalDate.now()); // la fecha de hoy por defecto
        model.addAttribute("venta", venta);
        return "ventas/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        return servicio.buscarPorId(id)
                .map(venta -> {
                    model.addAttribute("venta", venta);
                    return "ventas/formulario";
                })
                .orElseGet(() -> {
                    flash.addFlashAttribute("error", "Venta no encontrada");
                    return "redirect:/ventas";
                });
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("venta") Venta venta,
                          BindingResult resultado,
                          RedirectAttributes flash) {
        if (servicio.numeroFacturaDuplicado(venta)) {
            resultado.rejectValue("numeroFactura", "duplicado", "Ya existe una venta con este número de factura");
        }
        if (resultado.hasErrors()) {
            return "ventas/formulario";
        }
        boolean esNuevo = (venta.getId() == null);
        servicio.guardar(venta);
        flash.addFlashAttribute("mensaje",
                esNuevo ? "Venta registrada correctamente" : "Venta actualizada correctamente");
        return "redirect:/ventas";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        servicio.eliminar(id);
        flash.addFlashAttribute("mensaje", "Venta eliminada correctamente");
        return "redirect:/ventas";
    }
}