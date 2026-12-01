package Logica;

import java.io.Serializable;

public class Etiqueta implements Serializable { //para poder guardarla en datos.dat
	private static final long serialVersionUID = 1L; //identificador de la clase al guardar y cargar
	private String tag;
	public Etiqueta(String tag) {
		this.tag = tag;
	}
	public String getTag() {
		return tag;
	}
	public void setTag(String tag) {
		this.tag = tag;
	}

}