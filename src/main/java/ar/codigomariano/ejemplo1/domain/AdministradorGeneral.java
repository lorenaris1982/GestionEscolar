
package ar.codigomariano.ejemplo1.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "administrador_general")
public class AdministradorGeneral extends Usuario {

    @Column(nullable = false)
    private String contrasena;

    // Constructor requerido por JPA
    public AdministradorGeneral() {
        super();
    }

    // Constructor para crear un administrador
    public AdministradorGeneral(
            String nombre,
            String apellido,
            String dni,
            String contrasena) {

        super(nombre, apellido, dni);
        this.contrasena = contrasena;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public void mostrarRol() {
        System.out.println("Administrador General");
    }
}

