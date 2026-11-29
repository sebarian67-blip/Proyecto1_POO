package Pruebas;

import GUI.VentanaPrincipal;

public class PruebaMain {

	public static void main(String[] args) {
		DatosPrueba.llenar();
		new VentanaPrincipal().setVisible(true);
	}
}