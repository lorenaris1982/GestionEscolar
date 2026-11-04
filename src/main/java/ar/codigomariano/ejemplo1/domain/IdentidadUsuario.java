package ar.codigomariano.ejemplo1.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "identidad_usuario")
public class IdentidadUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String dni;
    
    @Column(nullable = false)
    private String contrasena;

    protected IdentidadUsuario() {
    }

    public IdentidadUsuario(String dni, String contrasena) {
        this.dni = dni;
        this.contrasena = contrasena;
    }

    public Long getId() {
        return id;
    }

    public String getDni() {
        return dni;
    }
    
    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
   
}