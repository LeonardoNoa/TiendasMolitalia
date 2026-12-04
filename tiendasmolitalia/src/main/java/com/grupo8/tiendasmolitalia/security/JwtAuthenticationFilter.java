package com.grupo8.tiendasmolitalia.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    // Inyección por constructor
    public JwtAuthenticationFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        final String encabezado = request.getHeader("Authorization");
        String token = null;
        String username = null;

        // 1) Extraer el token del encabezado "Bearer ..."
        // Se envuelve en try-catch: si el token está malformado o expirado,
        // no debe tumbar la petición con un error 500.
        if (encabezado != null && encabezado.startsWith("Bearer ")) {
            try {
                token = encabezado.substring(7);
                username = jwtUtil.extraerUsername(token);
            } catch (Exception e) {
                token = null;
                username = null;
            }
        }

        // 2) Si hay usuario y aún no está autenticado en el contexto de seguridad
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                UserDetails usuario = userDetailsService.loadUserByUsername(username);
                if (jwtUtil.validarToken(token, usuario)) {
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                            usuario, null, usuario.getAuthorities());
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (Exception ignored) {
                // Token inválido o usuario eliminado de la BD: se continúa como anónimo
            }
        }

        chain.doFilter(request, response);
    }
}
