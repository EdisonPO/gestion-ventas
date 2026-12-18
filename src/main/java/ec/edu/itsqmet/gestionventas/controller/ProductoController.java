package ec.edu.itsqmet.gestionventas.controller;

import ec.edu.itsqmet.gestionventas.model.Producto;
import ec.edu.itsqmet.gestionventas.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    private final ProductoService servicio;

    public ProductoController(ProductoService servicio) {
        this.servicio = servicio;
    }

    // Opciones del select, disponibles en todas las vistas de este controlador
    @ModelAttribute("categorias")
    public List<String> categorias() {
        return List.of("Electrónica", "Hogar", "Oficina", "Alimentos", "Otros");
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("productos", servicio.listar(q));
        model.addAttribute("q", q);
        return "productos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("producto", new Producto());
        return "productos/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        return servicio.buscarPorId(id)
                .map(producto -> {
                    model.addAttribute("producto", producto);
                    return "productos/formulario";
                })
                .orElseGet(() -> {
                    flash.addFlashAttribute("error", "Producto no encontrado");
                    return "redirect:/productos";
                });
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("producto") Producto producto,
                          BindingResult resultado,
                          RedirectAttributes flash) {
        if (servicio.codigoDuplicado(producto)) {
            resultado.rejectValue("codigo", "duplicado", "Ya existe un producto con este código");
        }
        if (resultado.hasErrors()) {
            return "productos/formulario";
        }
        boolean esNuevo = (producto.getId() == null);
        servicio.guardar(producto);
        flash.addFlashAttribute("mensaje",
                esNuevo ? "Producto registrado correctamente" : "Producto actualizado correctamente");
        return "redirect:/productos";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        servicio.eliminar(id);
        flash.addFlashAttribute("mensaje", "Producto eliminado correctamente");
        return "redirect:/productos";
    }
}