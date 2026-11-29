package Control;

import java.util.ArrayList;
import java.util.List;
import Logica.Dificultad;
import Logica.Receta;

public class FiltrarDificultad implements Filtrar {

	private Dificultad dificultad;

	public FiltrarDificultad() {
	}

	public FiltrarDificultad(Dificultad dificultad) {
		this.dificultad = dificultad;
	}

	public Dificultad getDificultad() {
		return dificultad;
	}

	public void setDificultad(Dificultad dificultad) {
		this.dificultad = dificultad;
	}

	
	public List<Receta> filtrar(List<Receta> recetas) {
		List<Receta> resultado = new ArrayList<>();

		if (recetas != null && dificultad != null) {
			for (Receta receta : recetas) {
				if (receta != null && receta.getDificultad() == dificultad) {
					resultado.add(receta);
				}
			}
		}

		return resultado;
	}
}