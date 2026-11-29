package Control;

import java.util.ArrayList;
import java.util.List;
import Logica.Etiqueta;
import Logica.Receta;

public class FiltrarEtiqueta implements Filtrar {

	private Etiqueta etiqueta;

	public FiltrarEtiqueta() {
	}

	public FiltrarEtiqueta(Etiqueta etiqueta) {
		this.etiqueta = etiqueta;
	}

	public Etiqueta getEtiqueta() {
		return etiqueta;
	}

	public void setEtiqueta(Etiqueta etiqueta) {
		this.etiqueta = etiqueta;
	}

	
	public List<Receta> filtrar(List<Receta> recetas) {
		List<Receta> resultado = new ArrayList<>();

		if (recetas != null && etiqueta != null && etiqueta.getTag() != null) {
			String tagBuscado = etiqueta.getTag().trim();

			if (!tagBuscado.isEmpty()) {
				for (Receta receta : recetas) {
					if (receta != null && receta.getEtiquetas() != null) {
						boolean tieneEtiqueta = false;

						for (Etiqueta actual : receta.getEtiquetas()) {
							if (actual != null && actual.getTag() != null) {
								if (actual.getTag().trim().equalsIgnoreCase(tagBuscado)) {
									tieneEtiqueta = true;
								}
							}
						}

						if (tieneEtiqueta) {
							resultado.add(receta);
						}
					}
				}
			}
		}

		return resultado;
	}
}