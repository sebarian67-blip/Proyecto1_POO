package Control;

import java.util.ArrayList;
import java.util.List;
import Logica.Receta;

public class FiltrarDuracion implements Filtrar {

	// 1: < 30 min | 2: 30 a 60 min (inclusive) | 3: > 60 min
	private int duracion;

	public FiltrarDuracion() {
		this.duracion = 1;
	}

	public FiltrarDuracion(int duracion) {
		this.duracion = duracion;
	}

	public int getDuracion() {
		return duracion;
	}

	public void setDuracion(int duracion) {
		this.duracion = duracion;
	}


	public List<Receta> filtrar(List<Receta> recetas) {
		List<Receta> resultado = new ArrayList<>();

		if (recetas != null) {
			for (Receta receta : recetas) {
				if (receta != null && receta.getTiempo() != null) {
					double tiempoMin = receta.getTiempo() * 60; //el tiempo se guarda en horas, se pasa a minutos para comparar
					boolean cumpleRango = false;

					if (duracion == 1) {
						cumpleRango = tiempoMin < 30.0;
					} else if (duracion == 2) {
						cumpleRango = tiempoMin >= 30.0 && tiempoMin <= 60.0;
					} else if (duracion == 3) {
						cumpleRango = tiempoMin > 60.0;
					}

					if (cumpleRango) {
						resultado.add(receta);
					}
				}
			}
		}

		return resultado;
	}
}