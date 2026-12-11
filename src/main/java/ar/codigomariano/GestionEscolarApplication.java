
package ar.codigomariano;

import org.springframework.boot.CommandLineRunner;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import ar.codigomariano.service.AdministradorGeneralService;
import ar.codigomariano.service.PaisService;

import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.service.IdentidadUsuarioService;

@SpringBootApplication
public class GestionEscolarApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionEscolarApplication.class, args);
    }

    @Bean
    CommandLineRunner ejecutar(
            PaisService paisService,
            AdministradorGeneralService administradorGeneralService,
            IdentidadUsuarioService identidadUsuarioService) {
    	
    	

        return args -> {

            // Inicializar Argentina y su organización.
            paisService.inicializarArgentina();

            // Crear el Administrador General si todavía no existe.
            String dni = System.getenv("ADMIN_GENERAL_DNI");
            String contrasena = System.getenv("ADMIN_GENERAL_PASSWORD");
            String nombre = System.getenv("ADMIN_GENERAL_NOMBRE");
            String apellido = System.getenv("ADMIN_GENERAL_APELLIDO");

            if (dni != null && contrasena != null
                    && nombre != null && apellido != null) {

                if (administradorGeneralService.buscarPorDni(dni).isEmpty()) {

                    administradorGeneralService.crearAdministradorGeneral(
                            nombre,
                            apellido,
                            dni,
                            contrasena
                    );

                    System.out.println(
                            "Administrador General creado correctamente."
                    );

                } else {
                    System.out.println(
                            "El Administrador General ya existe."
                    );
                }

            } else {
                System.out.println(
                        "Datos iniciales del administrador no configurados."
                );
            }
            
            IdentidadUsuario identidad = identidadUsuarioService.obtenerOCrearIdentidad(
        	        "87654321",
        	        "Clave123"
        	);

        	System.out.println(
        	        "Usuario de prueba disponible: " + identidad.getDni()
        	);
        };
    }
}
