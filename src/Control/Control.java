package Control;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream; // clases para leer y escribir archivos y objetos

import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import java.util.ArrayList;
import java.util.List;
import Logica.Etiqueta;
import Logica.Ingrediente;
import Logica.Item;
import Logica.Linea;
import Logica.Receta;
import Logica.Utensilio;
import Logica.Dificultad;
import Excepciones.FotoNoExisteException;
import Excepciones.RecetaNoExisteException;
import Excepciones.RecetaNoValidaException;
import java.awt.Image;

public class Control {

	private List<Ingrediente> ingredientes;
	private List<Receta> recetas;
	private List<Etiqueta> etiquetas;
	private List<Utensilio> utensilios;
	private Filtrar estrategiaFiltro; // [Axel] Estrategia activa para aplicar filtros
  private static Control instance; //para el singleton
  private static final String ARCHIVO = "datos.dat"; //esto guarda el nombre del archivo en un solo lugar, está en la carpeta del proyecto.
	
	private Control(List<Ingrediente> ingredientes, List<Receta> recetas, List<Etiqueta> etiquetas,
			List<Utensilio> utensilios) {
		super();
		this.ingredientes = ingredientes;
		this.recetas = recetas;
		this.etiquetas = etiquetas;
		this.utensilios = utensilios;
	}
	public static Control getInstance() { //para crear las cuestiones por primera vez vacías
		if (instance == null) {
			instance = new Control(new ArrayList<>(), new ArrayList<>(),
					new ArrayList<>(), new ArrayList<>());
			instance.cargar();
			Runtime.getRuntime().addShutdownHook(new Thread(() -> instance.guardar()));
		}
		return instance;
                
               
	}
        
      
        @SuppressWarnings("unchecked")
        private void cargar() {
            File archivo = new File(ARCHIVO);
            if (!archivo.exists()) {
                    return;
            }
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(archivo))) {
                    ingredientes = (List<Ingrediente>) in.readObject();
                    utensilios = (List<Utensilio>) in.readObject();
                    etiquetas = (List<Etiqueta>) in.readObject();
                    recetas = (List<Receta>) in.readObject();
                    ordenarItems(); //por si el archivo se guardó antes de que se ordenara
            } catch (Exception e) { 
                    System.err.println("No se pudo cargar el archivo de datos: " + e.getMessage());
                    ingredientes = new ArrayList<>();
                    utensilios = new ArrayList<>();
                    etiquetas = new ArrayList<>();
                    recetas = new ArrayList<>();
                    File respaldo = new File(ARCHIVO + ".bak");
                    respaldo.delete();
                    archivo.renameTo(respaldo);
            }
        }
            
            
        public void guardar() {
            File temporal = new File(ARCHIVO + ".tmp"); //primero se guarda en un archivo aparte
            try {                                        								//para no dañar datos.dat si algo falla
                    try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(temporal))) {
                            out.writeObject(ingredientes);
                            out.writeObject(utensilios);
                            out.writeObject(etiquetas);
                            out.writeObject(recetas);
                    }
                    Files.move(temporal.toPath(), new File(ARCHIVO).toPath(),
                                    StandardCopyOption.REPLACE_EXISTING); 			//si todo salió bien, reemplaza el archivo viejo
            } catch (IOException e) {
                    System.err.println("Upsis, no se pudo guardar el archivo de datos: " + e.getMessage());
                    temporal.delete();
            }
        }

	public void addReceta(String nombre, Double tiempo, Integer porciones, String procedimiento,
			List<Image> fotos, Dificultad dificultad, List<Utensilio> utensilios,
			List<Etiqueta> etiquetas, List<Linea> lineas) throws RecetaNoValidaException{
		StringBuilder errores = new StringBuilder();
		if (nombre == null || nombre.trim().isEmpty()) {
			errores.append("El nombre está vacío.\n");
		} else {
			for (Receta receta : recetas) {
				if (receta.getNombre() != null &&
					nombre != null &&
 					receta.getNombre().trim().equalsIgnoreCase(nombre.trim())) {
					errores.append("Ya existe una receta con este nombre.\n");
					break;
				}
			}
		}
		if (lineas == null || lineas.isEmpty()) {
			errores.append("La receta debe tener al menos un ingrediente. \n");
		}
		if (procedimiento == null || procedimiento.trim().isEmpty()) {
			errores.append("La receta no tiene procedimiento. \n");
		}
		if (errores.length() > 0) {
			throw new RecetaNoValidaException(errores.toString());
		}
		if (fotos == null) {
			fotos = new ArrayList<>();
		}
		if (utensilios == null) {
			utensilios = new ArrayList<>();
		}
		if (etiquetas == null) {
			etiquetas = new ArrayList<>();
		}
		Receta nuevaReceta = new Receta(nombre.trim(), tiempo, porciones, procedimiento,
				fotos, dificultad, utensilios, etiquetas, lineas);
		
		recetas.add(nuevaReceta);
		recetas.sort((r1, r2) -> r1.getNombre().compareToIgnoreCase(r2.getNombre()));
	}
	
	public void editReceta(int pos, String nombre, Double tiempo, Integer porciones, String procedimiento, List<Image> fotos,
			Dificultad dificultad, List<Utensilio> utensilios, List<Etiqueta> etiquetas, List<Linea> lineas)
			throws RecetaNoValidaException, RecetaNoExisteException{
		if (!verificarExistenciaReceta(pos)) {
			throw new RecetaNoExisteException("La receta no existe.");
		}
		StringBuilder errores = new StringBuilder();
		if (revisarNull(nombre)) {
			errores.append("El nombre está vacío.\n");
		} else {
			for (int i = 0; i < recetas.size(); i++) {
				if (i != pos) {
					Receta actual = recetas.get(i);
					if (actual.getNombre() != null &&
						nombre != null && 	
						actual.getNombre().trim().equalsIgnoreCase(nombre.trim())) {
						errores.append("Ya existe una receta con este nombre. \n");
						break;
					}
				}
			}
		}
		if (lineas == null || lineas.isEmpty()) {
			errores.append("La receta debe tener al menos un ingrediente.\n");
		}
		if (revisarNull(procedimiento)) {
			errores.append("La receta no tiene procedimiento.\n");
		}
		if (errores.length() > 0) {
			throw new RecetaNoValidaException(errores.toString());
		}
		List<Image> nuevasFotos = (fotos == null)
				? new ArrayList<>() : new ArrayList<>(fotos);
		List<Utensilio> nuevosUtensilios = (utensilios == null)
				? new ArrayList<>() : new ArrayList<>(utensilios);
		List<Etiqueta> nuevasEtiquetas = (etiquetas == null)
				? new ArrayList<>() : new ArrayList<>(etiquetas);
		List<Linea> nuevasLineas = new ArrayList<>(lineas);
		
		Receta receta = recetas.get(pos);
		receta.setNombre(nombre.trim());
		receta.setTiempo(tiempo);
		receta.setPorciones(porciones);
		receta.setProcedimiento(procedimiento);
		receta.setDificultad(dificultad);
		
		receta.getFotos().clear();
		receta.getFotos().addAll(nuevasFotos);
		
		receta.getUtensilios().clear();
		receta.getUtensilios().addAll(nuevosUtensilios);
		
		receta.getEtiquetas().clear();
		receta.getEtiquetas().addAll(nuevasEtiquetas);
		
		receta.getIngredientes().clear();
		receta.getIngredientes().addAll(nuevasLineas);
		
		recetas.sort((r1, r2) ->
		    r1.getNombre().compareToIgnoreCase(r2.getNombre()));
		
		limpiarEtiquetasSinUso();
	}
	
	public Receta verReceta(int pos) throws RecetaNoExisteException{
		if (verificarExistenciaReceta(pos)) {  
			return recetas.get(pos);
		} else throw new RecetaNoExisteException("La receta no existe.");
		//RecetaNoExisteException es una excepcion propia que está en el package excepciones
	}
        public List<Receta> verListaRecetas() {
            return recetas;
	}
        
        
        public void borrarReceta(int pos) throws RecetaNoExisteException {
            if (!verificarExistenciaReceta(pos)) {
		throw new RecetaNoExisteException("La receta no existe.");
		}
            recetas.remove(pos);
            limpiarEtiquetasSinUso();
	}
        
	public List<Ingrediente> verListaIngredientes() { //devuelve la lista de recetas para que las ventanas la muestren
		return ingredientes;
	}
	public void addIngrediente(String nombre) throws Exception {
		if (revisarNull(nombre))
			throw new Exception("Nombre no valido");
		String limpio = nombre.trim();
		for (Ingrediente i : ingredientes) {
			if (i.getNombre() != null && i.getNombre().trim().equalsIgnoreCase(limpio))
				throw new Exception("El ingrediente ya existe");
		}
		Ingrediente ingrediente = new Ingrediente(limpio);
		ingredientes.add(ingrediente);
		ordenarItems(); //se reordena para que el nuevo quede en su lugar alfabético
	}
	
	public void editIngrediente(int pos, String nombre) throws Exception {
		if (!verificarExistenciaIngrediente(pos))
			throw new Exception("Posicion no valida");
		if (revisarNull(nombre)) //el nombre nuevo no puede quedar vacío
			throw new Exception("Nombre no valido");
		String limpio = nombre.trim();
		for (int i = 0; i < ingredientes.size(); i++) { //no puede repetir el nombre de otro ingrediente
			if (i != pos && ingredientes.get(i).getNombre().trim().equalsIgnoreCase(limpio))
				throw new Exception("El ingrediente ya existe");
		}
		Ingrediente temp = ingredientes.get(pos);
		temp.setNombre(limpio);
		ordenarItems(); //se reordena porque el nombre cambió
	}
	
	public void eliminarIngrediente(int pos) throws Exception {
		if (!verificarExistenciaIngrediente(pos)) {  //para borrar hay que revisar que el indice sea correcto
			throw new Exception("Posicion no valida");
		}
		if (verificarItemUsado(ingredientes.get(pos), 1)) {
			throw new Exception ("No se puede eliminar un ingrediente en uso"); //y que el item no sea usado en una receta
		}
		ingredientes.remove(pos);
	}
	
	public void marcarDisponibleIngrediente(int pos) throws Exception {
		if (!verificarExistenciaIngrediente(pos)) {
			throw new Exception("Posicion no valida");
		}
		ingredientes.get(pos).setDisponible();
	}
	
	public List<Utensilio> verListaUtensilios() {
		return utensilios;
	}
	
	public void addUtensilio(String nombre) throws Exception {
		if (revisarNull(nombre))
			throw new Exception ("Nombre del Utensilio no valido");
		String limpio = nombre.trim();
		for (Utensilio u : utensilios) {
			if (u.getNombre() != null && u.getNombre().trim().equalsIgnoreCase(limpio))
				throw new Exception("El utensilio ya esta");
		}
		Utensilio temp = new Utensilio(limpio);
		utensilios.add(temp);
		ordenarItems(); //se reordena para que el nuevo quede en su lugar alfabético
	}
	
	public void editUtensilio(int pos, String nombre) throws Exception {
		if (!verificarExistenciaUtensilio(pos))
			throw new Exception ("Posicion de utensilios no valida");
		if (revisarNull(nombre)) //el nombre nuevo no puede quedar vacío
			throw new Exception ("Nombre del Utensilio no valido");
		String limpio = nombre.trim();
		for (int i = 0; i < utensilios.size(); i++) { //no puede repetir el nombre de otro utensilio
			if (i != pos && utensilios.get(i).getNombre().trim().equalsIgnoreCase(limpio))
				throw new Exception("El utensilio ya esta");
		}
		utensilios.get(pos).setNombre(limpio);
		ordenarItems(); //se reordena porque el nombre cambió
	}
	
	public void eliminarUtensilio(int pos) throws Exception {
		if (!verificarExistenciaUtensilio(pos))
			throw new Exception ("Posicion de utensilios no valida"); //para borrar hay que revisar que el indice sea correcto
		if (verificarItemUsado(utensilios.get(pos), 2)) {
			throw new Exception ("No se puede borrar un utensilio usado"); //y que el item no sea usado en una receta
		}
		utensilios.remove(pos);
	}
	
	public void marcarDisponibleUtensilio(int pos) throws Exception {
		if (!verificarExistenciaUtensilio(pos))
			throw new Exception ("Posicion de utensilios no valida");
		utensilios.get(pos).setDisponible();
	}
	
	//AQUI VAN PAR REVISAR LA VALIDES DE LAS COSAS CON BOOLEANOS
	private boolean revisarNull(String texto) {
		return texto == null || texto.trim().isEmpty();
	}
	
	//ordena ingredientes y utensilios alfabéticamente, como piden los casos de uso de ver lista
	private void ordenarItems() {
		ingredientes.sort((i1, i2) -> i1.getNombre().compareToIgnoreCase(i2.getNombre()));
		utensilios.sort((u1, u2) -> u1.getNombre().compareToIgnoreCase(u2.getNombre()));
	}
	
	private boolean verificarExistenciaIngrediente(int pos) {
		return pos >= 0 && pos < ingredientes.size();
	}
	
	private boolean verificarExistenciaUtensilio(int pos) {
		return pos >= 0 && pos < utensilios.size();
	}
	
	public boolean verificarItemUsado(Item item, int caso) { //como ingrediente y utensilio son Item, se hace solo un metodo
															  //para revisar que son usados o no
            if (caso == 1) {
		for (Receta r : recetas) {
                    List<Linea> temp = r.getIngredientes();
				for (Linea l : temp) {
					if (l.getIngrediente() == item)
						return true;
				}
			}
			
		}
		else if (caso == 2) {
			for (Receta r : recetas) {
				List<Utensilio> tempU = r.getUtensilios();
				if (tempU.contains(item))
				return true;
			}
		}
		return false;
	}
	
	private boolean verificarExistenciaReceta(int pos) {
            return pos >= 0 && pos < recetas.size(); //solo da true si la posición está entre 0 y el tamaño de la lista, con esto verReceta ya lanza bien su RecetaNoExisteException
	}

	// [Axel] Asigna la estrategia de filtrado actual
	public void setEstrategiasFiltro(Filtrar filtro) {
		this.estrategiaFiltro = filtro;
	}

	// [Axel] Aplica la estrategia actual sobre la lista recibida
	public List<Receta> aplicarFiltro(List<Receta> recetasFiltrar) {
		List<Receta> resultado = new ArrayList<>();
		if (recetasFiltrar != null) {
			if (estrategiaFiltro != null) {
				resultado = estrategiaFiltro.filtrar(recetasFiltrar);
			} else {
				resultado.addAll(recetasFiltrar);
			}
		}
		return resultado;
	}

	// [Axel] Agrega una etiqueta sin duplicados ni vacíos
	public void addEtiqueta(String nombre) {
		if (etiquetas != null && nombre != null) {
			String limpio = nombre.trim();
			if (!limpio.isEmpty()) {
				boolean existe = false;
				for (Etiqueta actual : etiquetas) {
					if (actual != null && actual.getTag() != null) {
						if (actual.getTag().trim().equalsIgnoreCase(limpio)) {
							existe = true;
						}
					}
				}
				if (!existe) {
					etiquetas.add(new Etiqueta(limpio));
					etiquetas.sort((e1, e2) -> e1.getTag().compareToIgnoreCase(e2.getTag()));
				}
			}
		}
	}
	public List<Etiqueta> verListaEtiquetas() {
		return etiquetas;
	}

	// [Axel] Valida si la posición de etiqueta existe
	public boolean verificarExistenciaEtiqueta(int pos) {
		return etiquetas != null && pos >= 0 && pos < etiquetas.size();
	}

	// [Axel] Elimina una etiqueta si no está en uso por recetas
	public void eliminarEtiqueta(int pos) {
		if (verificarExistenciaEtiqueta(pos)) {
			Etiqueta objetivo = etiquetas.get(pos);
			boolean enUso = false;
			if (recetas != null && objetivo != null && objetivo.getTag() != null) {
				String tagObjetivo = objetivo.getTag().trim();
				for (Receta receta : recetas) {
					if (receta != null && receta.getEtiquetas() != null) {
						for (Etiqueta tagReceta : receta.getEtiquetas()) {
							if (tagReceta != null && tagReceta.getTag() != null) {
								if (tagReceta.getTag().trim().equalsIgnoreCase(tagObjetivo)) {
									enUso = true;
								}
							}
						}
					}
				}
			}
			if (!enUso) {
				etiquetas.remove(pos);
			}
		}
	}

	// [Axel] Depura etiquetas globales que ya no usa ninguna receta
	public void limpiarEtiquetasSinUso() {
		if (etiquetas != null) {
			List<Etiqueta> vigentes = new ArrayList<>();
			for (Etiqueta actual : etiquetas) {
				if (actual != null && actual.getTag() != null) {
					String tagActual = actual.getTag().trim();
					boolean usada = false;
					if (recetas != null) {
						for (Receta receta : recetas) {
							if (receta != null && receta.getEtiquetas() != null) {
								for (Etiqueta tagReceta : receta.getEtiquetas()) {
									if (tagReceta != null && tagReceta.getTag() != null) {
										if (tagReceta.getTag().trim().equalsIgnoreCase(tagActual)) {
											usada = true;
										}
									}
								}
							}
						}
					}
					if (usada) {
						vigentes.add(actual);
					}
				}
			}
			etiquetas.clear();
			etiquetas.addAll(vigentes);
			etiquetas.sort((e1, e2) -> e1.getTag().compareToIgnoreCase(e2.getTag()));
		}
	}

	// [Axel] Valida si existe la foto en la receta y posición indicadas
	public boolean verificarExistenciaFoto(int posReceta, int posFoto) {
		boolean valida = false;
		if (recetas != null && posReceta >= 0 && posReceta < recetas.size()) {
			Receta receta = recetas.get(posReceta);
			if (receta != null && receta.getFotos() != null) {
				if (posFoto >= 0 && posFoto < receta.getFotos().size()) {
					valida = true;
				}
			}
		}
		return valida;
	}

	// [Axel] Agrega una imagen a una receta existente
	public void addFoto(int posReceta, Image foto) throws RecetaNoExisteException {
		if (!verificarExistenciaReceta(posReceta)) {
			throw new RecetaNoExisteException("La receta no existe.");
		}
		if (foto == null) {
			throw new IllegalArgumentException("Debe haber una fotografía.");
		}
		recetas.get(posReceta).setFotos(foto);
	}

	// [Axel] Elimina una foto de una receta o lanza FotoNoExisteException
	public void borrarFoto(int posReceta, int posFoto) throws RecetaNoExisteException, FotoNoExisteException {
		if (!verificarExistenciaReceta(posReceta)) {
			throw new RecetaNoExisteException("La receta no existe.");
		}
		
		if (!verificarExistenciaFoto(posReceta, posFoto)) {
			throw new FotoNoExisteException("La foto indicada no existe en la receta.");
		}
		Receta receta = recetas.get(posReceta);
		receta.removeFotos(posFoto);
	}

	// [Axel] Cuenta ingredientes y utensilios no disponibles de una receta
	public int calcularFaltantesReceta(Receta receta) {
		int faltantes = 0;

		if (receta != null) {
			List<Linea> lineas = receta.getIngredientes();
			if (lineas != null) {
				for (Linea linea : lineas) {
					if (linea == null || linea.getIngrediente() == null) {
						faltantes++;
					} else if (!Boolean.TRUE.equals(linea.getIngrediente().getDisponible())) {
						faltantes++;
					}
				}
			}

			List<Utensilio> utensiliosReceta = receta.getUtensilios();
			if (utensiliosReceta != null) {
				for (Utensilio utensilio : utensiliosReceta) {
					if (utensilio == null || !Boolean.TRUE.equals(utensilio.getDisponible())) {
						faltantes++;
					}
				}
			}
		}

		return faltantes;
	}

	// [Axel] Formatea el estado para la columna "En alacena"
	public String formatearEstadoAlacena(Receta receta) {
		int faltantes = calcularFaltantesReceta(receta);
		String estado;

		if (faltantes == 0) {
			estado = "Todo";
		} else {
			estado = faltantes + " faltan";
		}

		return estado;
	}

	// [Axel] Ordena por menor faltante y desempata por nombre
	public List<Receta> ordenarRecetasPorDisponibilidad(List<Receta> baseRecetas) {
		List<Receta> ordenadas = new ArrayList<>();

		if (baseRecetas != null) {
			ordenadas.addAll(baseRecetas);
			ordenadas.sort((r1, r2) -> {
				int faltantes1 = calcularFaltantesReceta(r1);
				int faltantes2 = calcularFaltantesReceta(r2);
				int comparacion;

				if (faltantes1 != faltantes2) {
					comparacion = Integer.compare(faltantes1, faltantes2);
				} else {
					String nombre1 = (r1 != null && r1.getNombre() != null) ? r1.getNombre().trim() : "";
					String nombre2 = (r2 != null && r2.getNombre() != null) ? r2.getNombre().trim() : "";
					comparacion = nombre1.compareToIgnoreCase(nombre2);
				}

				return comparacion;
			});
		}

		return ordenadas;
	}
}