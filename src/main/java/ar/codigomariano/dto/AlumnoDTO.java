package ar.codigomariano.dto;

public class AlumnoDTO {

	private Long id;
	private String nombre;
	private String apellido;
	private String dni;
	private String fechaNacimiento;
	private String mail;
	private String telefono;
	private String numeroLegajo;
	private String curso;
	private String division;
	private String turno;
	
	public AlumnoDTO(
			Long id,
			String nombre,
			String apellido,
			String dni,
			String fechaNacimiento,
			String mail,
			String telefono,
			String numeroLegajo,
			String curso,
			String division,
			String turno) {
		
		this.id = id;
		this.nombre = nombre;
		this.apellido = apellido;
		this.dni = dni;
		this.fechaNacimiento = fechaNacimiento;
		this.mail = mail;
		this.telefono = telefono;
		this.numeroLegajo = numeroLegajo;
		this.curso = curso;
		this.division = division;
		this.turno = turno;
					
		
	} 
	 public Long getID() {
		return id;
		
	}
	 
	 public String getNombre() {
		 return nombre;
		 
	 }
	 public String getApellido() {
		 return apellido;
		 
	 }
	 
	 public String getDni() {
		 return dni;
		 
	 }
	 
	 public String getFechaNacimiento() {
		 return fechaNacimiento;
		 
	 }
	 
	 public String getMail() {
		 return mail;
		 
	 }
	 
	 public String getTelefono() {
		 return telefono;
		 
	 }
	 
	 public String getNumeroLegajo() {
		 return numeroLegajo;
		 
	 }
	 
	 public String getCurso() {
		 return curso;
		 
	 }
	 
	 public String getDivision() {
		 return division;
		 
	 }
	 
	 public String getTurno() {
		 return turno;
		 
	 }
}
