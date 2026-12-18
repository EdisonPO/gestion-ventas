package ec.edu.itsqmet.gestionventas.controller;

import ec.edu.itsqmet.gestionventas.model.Proveedor;
import ec.edu.itsqmet.gestionventas.service.ProveedorService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/proveedores")
public class ProveedorController {

    private final ProveedorService servicio;

    public ProveedorController(ProveedorService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("proveedores", servicio.listar(q));
        model.addAttribute("q", q);
        return "proveedores/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("proveedor", new Proveedor());
        return "proveedores/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        return servicio.buscarPorId(id)
                .map(proveedor -> {
                    model.addAttribute("proveedor", proveedor);
                    return "proveedores/formulario";
                })
                .orElseGet(() -> {
                    flash.addFlashAttribute("error", "Proveedor no encontrado");
                    return "redirect:/proveedores";
                });
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("proveedor") Proveedor proveedor,
                          BindingResult resultado,
                          RedirectAttributes flash) {
        if (servicio.rucDuplicado(proveedor)) {
            resultado.rejectValue("ruc", "duplicado", "Ya existe un proveedor con este RUC");
        }
        if (resultado.hasErrors()) {
            return "proveedores/formulario";
        }
        boolean esNuevo = (proveedor.getId() == null);
        servicio.guardar(proveedor);
        flash.addFlashAttribute("mensaje",
                esNuevo ? "Proveedor registrado correctamente" : "Proveedor actualizado correctamente");
        return "redirect:/proveedores";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        servicio.eliminar(id);
        flash.addFlashAttribute("mensaje", "Proveedor eliminado correctamente");
        return "redirect:/proveedores";
    }
}