package com.grupo8.tiendasmolitalia.controller;

import com.grupo8.tiendasmolitalia.model.Usuario;
import com.grupo8.tiendasmolitalia.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class RegistroController {

    private final UsuarioService usuarioService;

    public RegistroController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/registro")
    public String paginaRegistro() {
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@RequestParam String username,
            @RequestParam String password,
            @RequestParam(required = false) String nombreCompleto,
            RedirectAttributes redirect) {

        // Validaciones del lado del servidor
        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            redirect.addFlashAttribute("error", "El usuario y la contraseña son obligatorios");
            return "redirect:/auth/registro";
        }
        if (password.length() < 4) {
            redirect.addFlashAttribute("error", "La contraseña debe tener al menos 4 caracteres");
            return "redirect:/auth/registro";
        }

        Usuario nuevo = usuarioService.registrar(
                username.trim(),
                password,
                nombreCompleto == null ? "" : nombreCompleto.trim(),
                "ROLE_USER");

        if (nuevo == null) {
            redirect.addFlashAttribute("error", "Ese nombre de usuario ya existe, elige otro");
            return "redirect:/auth/registro";
        }

        redirect.addFlashAttribute("registroOk", "Cuenta creada correctamente. Ya puedes iniciar sesión");
        return "redirect:/cuenta";
    }
}
