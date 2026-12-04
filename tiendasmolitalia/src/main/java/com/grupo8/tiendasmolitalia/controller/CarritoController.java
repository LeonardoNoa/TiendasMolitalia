package com.grupo8.tiendasmolitalia.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Página del carrito de compras.
 * La gestión del carrito (agregar productos, cantidades, subtotal,
 * IGV 18% y total) se realiza en el frontend con localStorage +
 * static/js/script.js. Este controlador solo entrega la plantilla.
 */
@Controller
public class CarritoController {

    // Muestra la página del carrito
    @GetMapping("/carrito")
    public String verCarrito() {
        return "carrito";
    }
}
