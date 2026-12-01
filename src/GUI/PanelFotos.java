package GUI;

import Control.Control;
import Excepciones.FotoNoExisteException;
import Excepciones.RecetaNoExisteException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import java.awt.Font;
import java.awt.Image;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import javax.swing.border.TitledBorder;

import javax.swing.filechooser.FileNameExtensionFilter;

public class PanelFotos extends JPanel {

	private static final int ANCHO_MINIATURA = 250;
	private static final int ALTO_MINIATURA = 200;
	private static final int LADO_MAXIMO = 800;


	private static final Color ROJO = new Color(218, 41, 28);
	private static final Color AMARILLO = new Color(255, 199, 44);
	private static final Color OSCURO = new Color(39, 37, 31);
	private static final Color BLANCO = Color.WHITE;
	private static final Color AMARILLO_APAGADO = new Color(255, 236, 179);
	private static final Color GRIS_TEXTO = new Color(140, 140, 140);


	private JPanel contenedorMiniaturas;
	private JButton btnAgregar;
	private JButton btnEliminar;

	private Control control;
	private int posicionReceta;
	private List<Image> fotosActuales;
	private int indiceSeleccionado;
	private boolean editable;

	public PanelFotos() {
		this.posicionReceta = -1;
		this.fotosActuales = new ArrayList<>();
		this.indiceSeleccionado = -1;
		this.editable = true;
		inicializarComponentes();
	}

	public PanelFotos(Control control) {
		this.control = control;
		this.posicionReceta = -1;
		this.fotosActuales = new ArrayList<>();
		this.indiceSeleccionado = -1;
		this.editable = true;
		inicializarComponentes();
	}

	private void inicializarComponentes() {
		setLayout(new BorderLayout(5, 5));

		TitledBorder borde = BorderFactory.createTitledBorder("Fotos");
		borde.setTitleColor(ROJO);
		borde.setTitleFont(new Font("Arial", Font.BOLD, 14));
		setBorder(borde);
		setBackground(BLANCO);


		contenedorMiniaturas = new JPanel();
		contenedorMiniaturas.setLayout(new BoxLayout(contenedorMiniaturas, BoxLayout.Y_AXIS));

		contenedorMiniaturas.setBackground(BLANCO);

		JScrollPane scrollPane = new JScrollPane(contenedorMiniaturas);
		scrollPane.setPreferredSize(new Dimension(160, 220));
		scrollPane.getViewport().setBackground(BLANCO);
		add(scrollPane, BorderLayout.CENTER);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
		panelBotones.setBackground(BLANCO);
		btnEliminar = new JButton("Eliminar foto");
		btnAgregar = new JButton("Agregar foto");
		estilizarBoton(btnEliminar);
		estilizarBoton(btnAgregar);
		btnAgregar.addActionListener(e -> agregarFoto());
		btnEliminar.addActionListener(e -> eliminarFotoSeleccionada());

		panelBotones.add(btnEliminar);
		panelBotones.add(btnAgregar);
		add(panelBotones, BorderLayout.SOUTH);

		refrescarMiniaturas();
	}

	private void estilizarBoton(JButton boton) {
		boton.setFont(new Font("Arial", Font.BOLD, 15));
		boton.setBackground(AMARILLO);
		boton.setForeground(OSCURO);
		boton.setOpaque(true);
		boton.setContentAreaFilled(true);
		boton.setBorderPainted(false);
		boton.setFocusPainted(false);
	}

	private void cambiarEstado(JButton boton, boolean disponible) {
		boton.setEnabled(disponible);
		boton.setBackground(disponible ? AMARILLO : AMARILLO_APAGADO);
		boton.setForeground(disponible ? OSCURO : GRIS_TEXTO);
	}

	public void setControl(Control control) {
		this.control = control;
	}

	public void setPosicionReceta(int posicionReceta) {
		this.posicionReceta = posicionReceta;
	}

	public void cargarFotos(List<Image> fotos) {
		fotosActuales = new ArrayList<>();
		if (fotos != null) {
			for (Image foto : fotos) {
				if (foto != null) {
					fotosActuales.add(foto);
				}
			}
		}
		if (!fotosActuales.isEmpty()) {
			indiceSeleccionado = 0;
		} else {
			indiceSeleccionado = -1;
		}
		refrescarMiniaturas();
	}

	public List<Image> getFotos() {
		return new ArrayList<>(fotosActuales);
	}

	public void setEditable(boolean editable) {
		this.editable = editable;
		cambiarEstado(btnAgregar, editable);
		cambiarEstado(btnEliminar, editable);
	}

	private void agregarFoto() {
		boolean continuar = editable;
		if (continuar) {
			JFileChooser selector = new JFileChooser();
			selector.setDialogTitle("Seleccionar imagen");
			FileNameExtensionFilter filtroImagen = new FileNameExtensionFilter(
					"Imágenes (JPG, JPEG, PNG, GIF)", "jpg", "jpeg", "png", "gif");
			selector.setFileFilter(filtroImagen);

			int resultado = selector.showOpenDialog(this);
			if (resultado == JFileChooser.APPROVE_OPTION) {
				File archivo = selector.getSelectedFile();
				if (archivo != null) {
					ImageIcon iconoOriginal = new ImageIcon(archivo.getAbsolutePath());
					Image imagenCargada = iconoOriginal.getImage();

					if (imagenCargada != null && imagenCargada.getWidth(null) > 0) {
						
						imagenCargada = reducirImagen(imagenCargada); //esto va a evitar que sea muy grande, DIOS MÍO QUE SE ACABE EL SEMESTRE YA TENGO SUEÑOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO
						fotosActuales.add(imagenCargada);
						indiceSeleccionado = fotosActuales.size() - 1;

						if (control != null && posicionReceta >= 0) {
							try {
								control.addFoto(posicionReceta, imagenCargada);
							} catch (RecetaNoExisteException ex) {
								JOptionPane.showMessageDialog(this, ex.getMessage(),
										"Aviso", JOptionPane.WARNING_MESSAGE);
							}
						}
						refrescarMiniaturas();
					} else {
						JOptionPane.showMessageDialog(this,
								"No se pudo cargar la imagen seleccionada.",
								"Error", JOptionPane.ERROR_MESSAGE);
					}
				}
			}
		}
	}
	//reduce la foto si es muy grande, para que datos.dat no crezca de más
	private Image reducirImagen(Image original) {
		int ancho = original.getWidth(null);
		int alto = original.getHeight(null);
		int ladoMayor = Math.max(ancho, alto);
		if (ladoMayor <= LADO_MAXIMO) {
			return original;
		}
		double escala = (double) LADO_MAXIMO / ladoMayor;
		int nuevoAncho = Math.max(1, (int) Math.round(ancho * escala));
		int nuevoAlto = Math.max(1, (int) Math.round(alto * escala));

		BufferedImage reducida = new BufferedImage(nuevoAncho, nuevoAlto, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = reducida.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		g.drawImage(original, 0, 0, nuevoAncho, nuevoAlto, null);
		g.dispose();
		return reducida;
	}

	private void eliminarFotoSeleccionada() {
		boolean continuar = editable;
		if (continuar) {
			if (indiceSeleccionado >= 0 && indiceSeleccionado < fotosActuales.size()) {
				if (!Mensajes.confirmar(this, "¿Borrar esta foto?")) { //el caso de uso pide confirmar antes de borrar
					return;
				}
				int indiceBorrar = indiceSeleccionado;
				fotosActuales.remove(indiceBorrar);

				if (control != null && posicionReceta >= 0) {
					try {
						control.borrarFoto(posicionReceta, indiceBorrar);
					} catch (FotoNoExisteException ex) {
						JOptionPane.showMessageDialog(this, ex.getMessage(),
								"Aviso", JOptionPane.WARNING_MESSAGE);
					} catch (RecetaNoExisteException e) {
						JOptionPane.showMessageDialog(this, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
					}
				}

				if (fotosActuales.isEmpty()) {
					indiceSeleccionado = -1;
				} else if (indiceBorrar >= fotosActuales.size()) {
					indiceSeleccionado = fotosActuales.size() - 1;
				} else {
					indiceSeleccionado = indiceBorrar;
				}
				refrescarMiniaturas();
			} else {
				JOptionPane.showMessageDialog(this, "Selecciona una foto para eliminar.",
						"Aviso", JOptionPane.INFORMATION_MESSAGE);
			}
		}
	}

	private void refrescarMiniaturas() {
		contenedorMiniaturas.removeAll();

		if (fotosActuales.isEmpty()) {
			JLabel lblVacio = new JLabel("Sin fotos");
			lblVacio.setFont(new Font("Arial", Font.ITALIC, 14));
			lblVacio.setForeground(GRIS_TEXTO);
			lblVacio.setAlignmentX(CENTER_ALIGNMENT);
			contenedorMiniaturas.add(Box.createVerticalGlue());
			contenedorMiniaturas.add(lblVacio);
			contenedorMiniaturas.add(Box.createVerticalGlue());
		} else {
			for (int i = 0; i < fotosActuales.size(); i++) {
				final int indiceActual = i;
				Image foto = fotosActuales.get(i);
				int anchoOriginal = foto.getWidth(null);
				int altoOriginal = foto.getHeight(null);
				int anchoMiniatura = ANCHO_MINIATURA;
				int altoMiniatura = ALTO_MINIATURA;
				if (anchoOriginal > 0 && altoOriginal > 0) {
					//se escala por el lado que más limita, así la foto conserva su proporción
					double escala = Math.min((double) ANCHO_MINIATURA / anchoOriginal,
							(double) ALTO_MINIATURA / altoOriginal);
					anchoMiniatura = Math.max(1, (int) Math.round(anchoOriginal * escala));
					altoMiniatura = Math.max(1, (int) Math.round(altoOriginal * escala));
				}
				Image escalada = foto.getScaledInstance(
						anchoMiniatura, altoMiniatura, Image.SCALE_SMOOTH);

				JLabel lblFoto = new JLabel(new ImageIcon(escalada));
				lblFoto.setAlignmentX(CENTER_ALIGNMENT);
				lblFoto.setPreferredSize(new Dimension(ANCHO_MINIATURA + 8, ALTO_MINIATURA + 8));
				lblFoto.setMaximumSize(new Dimension(ANCHO_MINIATURA + 8, ALTO_MINIATURA + 8));

				if (i == indiceSeleccionado) {
					lblFoto.setBorder(BorderFactory.createLineBorder(ROJO, 2));
				} else {
					lblFoto.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
				}

				lblFoto.addMouseListener(new java.awt.event.MouseAdapter() {
					@Override
					public void mouseClicked(java.awt.event.MouseEvent e) {
						indiceSeleccionado = indiceActual;
						refrescarMiniaturas();
					}
				});

				contenedorMiniaturas.add(Box.createVerticalStrut(6));
				contenedorMiniaturas.add(lblFoto);
			}
		}

		contenedorMiniaturas.revalidate();
		contenedorMiniaturas.repaint();
	}
}