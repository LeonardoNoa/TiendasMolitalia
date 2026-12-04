package com.grupo8.tiendasmolitalia.service;

import com.grupo8.tiendasmolitalia.model.Usuario;
import com.grupo8.tiendasmolitalia.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepo, PasswordEncoder passwordEncoder) {
        this.usuarioRepo = usuarioRepo;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario registrar(String username, String password, String nombreCompleto, String rol) {
        if (usuarioRepo.existsByUsername(username)) {
            return null;
        }
        Usuario usuario = new Usuario(
                username,
                passwordEncoder.encode(password),
                rol,
                nombreCompleto);
        return usuarioRepo.save(usuario);
    }
}