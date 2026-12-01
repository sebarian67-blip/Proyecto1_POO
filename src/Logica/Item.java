package Logica;

import java.io.Serializable;

public abstract class Item implements Serializable { //para poder guardarlo en datos.dat
	private static final long serialVersionUID = 1L; //identificador de la clase al guardar y cargar
	protected String nombre;
	protected Boolean disponible;
	
	public Item(String nombre) {
		this.nombre = nombre;
		this.disponible = true;
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public Boolean getDisponible() {
		return disponible;
	}
	public void setDisponible() {
		this.disponible = !this.disponible;
		//Este setDisponible es como un botón, si se usa solo pasa a lo contrario de su estado actual.
	}
}