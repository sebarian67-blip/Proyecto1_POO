package Logica;

import java.awt.Image;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;
import javax.swing.ImageIcon;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;


public class Receta implements Serializable { //para poder guardarla en datos.dat
	private static final long serialVersionUID = 1L; //identificador de la clase al guardar y cargar
	private String nombre;
	private Double tiempo;
	private Integer porciones;
	private String procedimiento;
	private transient List<Image> fotos; //transient porque Image no se puede guardar directo, se maneja abajo
	private Dificultad dificultad;
	private List<Utensilio> utensilios;
	private List<Etiqueta> etiquetas;
	private List<Linea> lineas;
	public Receta(String nombre, Double tiempo, Integer porciones, String procedimiento, List<Image> fotos,
			Dificultad dificultad, List<Utensilio> utensilios, List<Etiqueta> etiquetas, List<Linea> lineas) {
		this.nombre = nombre;
		this.tiempo = tiempo;
		this.porciones = porciones;
		this.procedimiento = procedimiento;
		this.fotos = new LinkedList<>(fotos);
		this.dificultad = dificultad;
		this.utensilios = new LinkedList<>(utensilios);
		this.etiquetas = new LinkedList<>(etiquetas);
		this.lineas = new LinkedList<>(lineas);
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public Double getTiempo() {
		return tiempo;
	}
	public void setTiempo(Double tiempo) {
		this.tiempo = tiempo;
	}
	public Integer getPorciones() {
		return porciones;
	}
	public void setPorciones(Integer porciones) {
		this.porciones = porciones;
	}
	public String getProcedimiento() {
		return procedimiento;
	}
	public void setProcedimiento(String procedimiento) {
		this.procedimiento = procedimiento;
	}
	public Dificultad getDificultad() {
		return dificultad;
	}
	public void setDificultad(Dificultad dificultad) {
		this.dificultad = dificultad;
	}
	
	public List<Image> getFotos() {
		return fotos;
	}
	public void setFotos(Image foto) {
		fotos.add(foto);
	}
	public void removeFotos(int pos) {
		fotos.remove(pos);
	}
	public List<Utensilio> getUtensilios() {
		return utensilios;
	}
	public void setUtensilio(Utensilio utensilio) {
		utensilios.add(utensilio);
	}
	public void removeUtensilio(int pos) {
		utensilios.remove(pos);
	}
	public List<Etiqueta> getEtiquetas() {
		return etiquetas;
	}
	public void setEtiqueta(Etiqueta etiqueta) {
		etiquetas.add(etiqueta);
	}
	public void removeEtiqueta(int pos) {
		etiquetas.remove(pos);
	}
	public List<Linea> getIngredientes() {
		return lineas;
	}
	public void setLinea(String cantidad, Ingrediente ingrediente) {
		Linea linea = new Linea(cantidad, ingrediente);
		lineas.add(linea);
	}
	public void deleteIngrediente(int pos) {
		lineas.remove(pos);
	}
	
	//al guardar, las fotos se pasan a ImageIcon porque Image no se puede escribir en el archivo
	//ahora cada foto se guarda como bytes PNG (comprimidos) para que datos.dat no crezca tanto
	private void writeObject(ObjectOutputStream out) throws IOException {
		out.defaultWriteObject();
		List<byte[]> imagenes = new LinkedList<>();
		for (Image foto : fotos) {
			ImageIcon icono = new ImageIcon(foto); //el ImageIcon espera a que la imagen termine de cargar
			int ancho = icono.getIconWidth();
			int alto = icono.getIconHeight();
			if (ancho > 0 && alto > 0) {
				BufferedImage copia = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
				copia.getGraphics().drawImage(icono.getImage(), 0, 0, null);
				ByteArrayOutputStream bytes = new ByteArrayOutputStream();
				ImageIO.write(copia, "png", bytes);
				imagenes.add(bytes.toByteArray());
			}
		}
		out.writeObject(imagenes);
	}

	//al cargar, los ImageIcon se vuelven a convertir en Image
	//ahora se leen los bytes PNG y se reconstruye cada imagen
	@SuppressWarnings("unchecked")
	private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
		in.defaultReadObject();
		List<byte[]> imagenes = (List<byte[]>) in.readObject();
		fotos = new LinkedList<>();
		for (byte[] datos : imagenes) {
			Image imagen = ImageIO.read(new ByteArrayInputStream(datos));
			if (imagen != null) {
				fotos.add(imagen);
			}
		}
	}
}
