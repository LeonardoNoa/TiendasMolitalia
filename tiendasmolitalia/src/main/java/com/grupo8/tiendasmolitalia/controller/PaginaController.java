package com.grupo8.tiendasmolitalia.controller;

import com.grupo8.tiendasmolitalia.model.Producto;
import com.grupo8.tiendasmolitalia.repository.ProductoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PaginaController {

        private final ProductoRepository productoRepo;

        public PaginaController(ProductoRepository productoRepo) {
                this.productoRepo = productoRepo;
        }

        // Página principal: productos disponibles en la vitrina
        @GetMapping("/")
        public String inicio(Model modelo) {
                modelo.addAttribute("productosDestacados", productoRepo.findByDisponibleTrue());
                return "index";
        }

        // Catálogo público
        @GetMapping("/catalogo")
        public String catalogo(Model modelo) {
                modelo.addAttribute("productos", productoRepo.findByDisponibleTrue());
                return "catalogo";
        }

        // Mi cuenta (login)
        @GetMapping("/cuenta")
        public String cuenta() {
                return "cuenta";
        }

        // Panel de administración (requiere rol ADMIN)
        @GetMapping("/admin")
        public String admin(Model modelo) {
                if (!modelo.containsAttribute("productoNuevo")) {
                        modelo.addAttribute("productoNuevo", new Producto());
                }
                modelo.addAttribute("productos", productoRepo.findAll());
                return "admin";
        }

        // Alta de producto desde el formulario del admin
        @PostMapping("/productos/nuevo")
        public String agregarProducto(Producto producto, RedirectAttributes redirect) {
                if (producto.getNombre() == null || producto.getNombre().isBlank()
                                || producto.getPrecio() == null || producto.getPrecio() <= 0) {
                        redirect.addFlashAttribute("mensaje", "⚠️ Nombre y precio válidos son obligatorios");
                        return "redirect:/admin";
                }
                if (producto.getDisponible() == null)
                        producto.setDisponible(true);
                productoRepo.save(producto);
                redirect.addFlashAttribute("mensaje", "✅ Producto guardado: " + producto.getNombre());
                return "redirect:/admin";
        }

        // Muestra el formulario de edición precargado
        @GetMapping("/admin/editar/{id}")
        public String editar(@PathVariable Long id, Model modelo) {
                Producto p = productoRepo.findById(id).orElse(new Producto());
                modelo.addAttribute("productoEditar", p);
                return "admin-editar";
        }

        // Guarda los cambios del producto editado
        @PostMapping("/productos/actualizar")
        public String actualizar(Producto producto, RedirectAttributes redirect) {

                // Blindaje: si no llega el id, no se intenta buscar en la BD
                if (producto.getId() == null) {
                        redirect.addFlashAttribute("mensaje", "⚠️ No se recibió el identificador del producto");
                        return "redirect:/admin";
                }

                Producto existente = productoRepo.findById(producto.getId()).orElse(null);
                if (existente == null) {
                        redirect.addFlashAttribute("mensaje", "⚠️ El producto ya no existe");
                        return "redirect:/admin";
                }

                // Solo actualizamos los campos enviados por el formulario
                existente.setNombre(producto.getNombre());
                existente.setMarca(producto.getMarca());
                existente.setCategoria(producto.getCategoria());
                existente.setPrecio(producto.getPrecio());
                existente.setImagen(producto.getImagen());

                if (existente.getDisponible() == null) {
                        existente.setDisponible(true);
                }

                productoRepo.save(existente);
                redirect.addFlashAttribute("mensaje", "✅ Producto actualizado: " + existente.getNombre());
                return "redirect:/admin";
        }

        // Baja de producto
        @GetMapping("/productos/eliminar/{id}")
        public String eliminarProducto(@PathVariable Long id, RedirectAttributes redirect) {
                productoRepo.deleteById(id);
                redirect.addFlashAttribute("mensaje", "✅ Producto eliminado");
                return "redirect:/admin";
        }
}
