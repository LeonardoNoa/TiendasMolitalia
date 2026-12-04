package com.grupo8.tiendasmolitalia;

import com.grupo8.tiendasmolitalia.model.Producto;
import com.grupo8.tiendasmolitalia.model.Usuario;
import com.grupo8.tiendasmolitalia.repository.ProductoRepository;
import com.grupo8.tiendasmolitalia.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class TiendasmolitaliaApplication {

	public static void main(String[] args) {
		SpringApplication.run(TiendasmolitaliaApplication.class, args);
	}

	@Bean
	CommandLineRunner cargarDatosIniciales(
			ProductoRepository productoRepo,
			UsuarioRepository usuarioRepo,
			PasswordEncoder passwordEncoder) {
		return args -> {
			if (!usuarioRepo.existsByUsername("admin")) {
				Usuario admin = new Usuario(
						"admin",
						passwordEncoder.encode("admin123"),
						"ROLE_ADMIN",
						"Administrador del Sistema");
				usuarioRepo.save(admin);
				System.out.println("✅ ADMIN CREADO → admin / admin123");
			}

			if (!usuarioRepo.existsByUsername("cliente")) {
				Usuario cliente = new Usuario(
						"cliente",
						passwordEncoder.encode("cliente123"),
						"ROLE_USER",
						"Usuario Cliente");
				usuarioRepo.save(cliente);
				System.out.println("✅ CLIENTE CREADO → cliente / cliente123");
			}

			if (productoRepo.count() == 0) {
				productoRepo.save(new Producto("Wafer Costa", 1.80, "Golosinas", "Costa", "wafer"));
				productoRepo.save(new Producto("Chocolate Vizzio", 5.20, "Golosinas", "Otra", "chocolate"));
				productoRepo.save(new Producto("Harina Molitalia", 1.10, "Abarrotes", "Molitalia", "harina"));
				System.out.println("✅ Productos de ejemplo cargados");
			}
		};
	}
}