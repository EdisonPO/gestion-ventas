package ec.edu.itsqmet.gestionventas.controller;

import ec.edu.itsqmet.gestionventas.model.Cliente;
import ec.edu.itsqmet.gestionventas.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService servicio;

    public ClienteController(ClienteService servicio) {
        this.servicio = servicio;
    }

    // READ: GET /clientes?q=texto
    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("clientes", servicio.listar(q));
        model.addAttribute("q", q);
        return "clientes/lista";
    }

    // CREATE (paso 1): formulario vacio
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("cliente", new Cliente());
        return "clientes/formulario";
    }

    // UPDATE (paso 1): formulario con datos
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        return servicio.buscarPorId(id)
                .map(cliente -> {
                    model.addAttribute("cliente", cliente);
                    return "clientes/formulario";
                })
                .orElseGet(() -> {
                    flash.addFlashAttribute("error", "Cliente no encontrado");
                    return "redirect:/clientes";
                });
    }

    // CREATE y UPDATE (paso 2): valida y guarda
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("cliente") Cliente cliente,
                          BindingResult resultado,
                          RedirectAttributes flash) {
        if (servicio.cedulaDuplicado(cliente)) {
            resultado.rejectValue("cedula", "duplicado", "Ya existe un cliente con esta cédula");
        }
        if (resultado.hasErrors()) {
            return "clientes/formulario";
        }
        boolean esNuevo = (cliente.getId() == null);
        servicio.guardar(cliente);
        flash.addFlashAttribute("mensaje",
                esNuevo ? "Cliente registrado correctamente" : "Cliente actualizado correctamente");
        return "redirect:/clientes";
    }

    // DELETE
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        servicio.eliminar(id);
        flash.addFlashAttribute("mensaje", "Cliente eliminado correctamente");
        return "redirect:/clientes";
    }
}