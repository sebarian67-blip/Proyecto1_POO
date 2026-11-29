// ADVERTENCIA JOVENES USUARIOS DE TODAS LAS EDADES 
// esto es para ver pruebas mientras desarrollamos pero hay que cargarselo antes
//de darselo a Super Avilés ;)

package Pruebas;

import java.util.ArrayList;
import java.util.List;
import Control.ControlRecetas;
import Logica.Dificultad;
import Logica.Etiqueta;
import Logica.Ingrediente;
import Logica.Linea;
import Logica.Utensilio;

public class DatosPrueba {

	public static void llenar() {
		ControlRecetas control = ControlRecetas.getInstance();
		if (!control.verListaRecetas().isEmpty()) {
			return;
		}
		try {
			crearIngredientesYUtensilios(control);
			crearRecetas(control);
		} catch (Exception e) {
			System.err.println("No se pudieron cargar los datos de prueba: " + e.getMessage());
		}
	}
        private static void crearIngredientesYUtensilios(ControlRecetas control) throws Exception {
		String[] ingredientes = {"Arroz", "Huevo", "Tomate", "Sal", "Harina"};
		for (String nombre : ingredientes) {
			control.addIngrediente(nombre);
		}
		String[] utensilios = {"Olla", "Sartén", "Licuadora", "Horno"};
		for (String nombre : utensilios) {
			control.addUtensilio(nombre);
		}
		buscarIngrediente(control, "Tomate").setDisponible();
		buscarIngrediente(control, "Harina").setDisponible();
		buscarUtensilio(control, "Horno").setDisponible();
	}
        	private static Ingrediente buscarIngrediente(ControlRecetas control, String nombre) {
		for (Ingrediente i : control.verListaIngredientes()) {
			if (i.getNombre().equals(nombre)) {
				return i;
			}
		}
		return null;
	}

	private static Utensilio buscarUtensilio(ControlRecetas control, String nombre) {
		for (Utensilio u : control.verListaUtensilios()) {
			if (u.getNombre().equals(nombre)) {
				return u;
			}
		}
		return null;
	}
        	private static void crearRecetas(ControlRecetas control) throws Exception {
		agregar(control, "Arroz blanco", 0.5, 4,
				"Lavar el arroz, hervir agua con sal, agregar el arroz y cocinar tapado hasta que se seque.",
				Dificultad.FACIL, new String[] {"Olla"},
				new String[] {"almuerzo", "cocina tradicional"},
				new String[][] {{"Arroz", "1 taza"}, {"Sal", "1 cucharadita"}});

		agregar(control, "Huevos revueltos", 0.25, 2,
				"Batir los huevos con sal y cocinarlos en la sartén moviendo constantemente.",
				Dificultad.FACIL, new String[] {"Sartén"},
				new String[] {"desayuno"},
				new String[][] {{"Huevo", "3 unidades"}, {"Sal", "1 pizca"}});

		agregar(control, "Salsa de tomate", 1.0, 4,
				"Licuar los tomates, cocinarlos en la olla a fuego bajo y sazonar con sal.",
				Dificultad.DIFICIL, new String[] {"Licuadora", "Olla"},
				new String[] {"vegetariana", "almuerzo"},
				new String[][] {{"Tomate", "4 unidades"}, {"Sal", "1 cucharadita"}});

		agregar(control, "Pan casero", 2.0, 6,
				"Mezclar la harina con sal y agua, amasar, dejar reposar y hornear.",
				Dificultad.EXPERTO, new String[] {"Horno"},
				new String[] {"cocina tradicional"},
				new String[][] {{"Harina", "500 g"}, {"Sal", "10 g"}});
	}
        private static void agregar(ControlRecetas control, String nombre, double tiempo, int porciones,
		String procedimiento, Dificultad dificultad, String[] nombresUtensilios,
		String[] nombresEtiquetas, String[][] datosLineas) throws Exception {
		List<Utensilio> utensilios = new ArrayList<>();
		for (String u : nombresUtensilios) {
			utensilios.add(buscarUtensilio(control, u));
		}
		List<Etiqueta> etiquetas = new ArrayList<>();
		for (String e : nombresEtiquetas) {
			control.addEtiqueta(e);
			etiquetas.add(new Etiqueta(e));
		}
		List<Linea> lineas = new ArrayList<>();
		for (String[] dato : datosLineas) {
			lineas.add(new Linea(dato[1], buscarIngrediente(control, dato[0])));
		}
		control.addReceta(nombre, tiempo, porciones, procedimiento, new ArrayList<>(),
				dificultad, utensilios, etiquetas, lineas);
	}
}
                