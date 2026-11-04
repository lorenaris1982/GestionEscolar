
package ar.codigomariano;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import ar.codigomariano.service.AlumnoService;
import ar.codigomariano.service.AdministradorGeneralService;

@SpringBootApplication
public class GestionEscolarApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionEscolarApplication.class, args);
    }

    @Bean
    CommandLineRunner ejecutar(
            AlumnoService alumnoService,
            AdministradorGeneralService administradorGeneralService,
            PasswordEncoder passwordEncoder) {

        return args -> {

            String dni = System.getenv("ADMIN_GENERAL_DNI");
            String contrasena = System.getenv("ADMIN_GENERAL_PASSWORD");
            String nombre = System.getenv("ADMIN_GENERAL_NOMBRE");
            String apellido = System.getenv("ADMIN_GENERAL_APELLIDO");

            if (dni != null && contrasena != null
                    && nombre != null && apellido != null) {

                if (administradorGeneralService
                        .buscarPorDni(dni).isEmpty()) {

                    administradorGeneralService
                            .crearAdministradorGeneral(
                                    nombre,
                                    apellido,
                                    dni,
                                    contrasena);

                    System.out.println(
                            "Administrador General creado correctamente.");
                } else {
                    System.out.println(
                            "El Administrador General ya existe.");
                }

            } else {
                System.out.println(
                        "Datos iniciales del administrador no configurados.");
            }

            System.out.println("=== ALUMNOS EN LA BASE DE DATOS ===");

            alumnoService.listarTodos().forEach(a -> {
                System.out.println(
                        a.getId() + " - " +
                        a.getNombre() + " " +
                        a.getApellido() +
                        " - DNI: " + a.getDni()
                );
            });
        };
    }
}
