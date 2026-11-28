package GUI;

import Control.ControlRecetas;
import Excepciones.FotoNoExisteException;
import Excepciones.RecetaNoExisteException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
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
import javax.swing.filechooser.FileNameExtensionFilter;

public class PanelFotos extends JPanel {

	private static final int ANCHO_MINIATURA = 120;
	private static final int ALTO_MINIATURA = 90;

	private JPanel contenedorMiniaturas;
	private JButton btnAgregar;
	private JButton btnEliminar;

	private ControlRecetas control;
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

	public PanelFotos(ControlRecetas control) {
		this.control = control;
		this.posicionReceta = -1;
		this.fotosActuales = new ArrayList<>();
		this.indiceSeleccionado = -1;
		this.editable = true;
		inicializarComponentes();
	}

	private void inicializarComponentes() {
		setLayout(new BorderLayout(5, 5));
		setBorder(BorderFactory.createTitledBorder("Fotos"));

		contenedorMiniaturas = new JPanel();
		contenedorMiniaturas.setLayout(new BoxLayout(contenedorMiniaturas, BoxLayout.Y_AXIS));

		JScrollPane scrollPane = new JScrollPane(contenedorMiniaturas);
		scrollPane.setPreferredSize(new Dimension(160, 220));
		add(scrollPane, BorderLayout.CENTER);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
		btnEliminar = new JButton("-");
		btnAgregar = new JButton("+");

		btnAgregar.addActionListener(e -> agregarFoto());
		btnEliminar.addActionListener(e -> eliminarFotoSeleccionada());

		panelBotones.add(btnEliminar);
		panelBotones.add(btnAgregar);
		add(panelBotones, BorderLayout.SOUTH);

		refrescarMiniaturas();
	}

	public void setControl(ControlRecetas control) {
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
		btnAgregar.setEnabled(editable);
		btnEliminar.setEnabled(editable);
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

	private void eliminarFotoSeleccionada() {
		boolean continuar = editable;
		if (continuar) {
			if (indiceSeleccionado >= 0 && indiceSeleccionado < fotosActuales.size()) {
				int indiceBorrar = indiceSeleccionado;
				fotosActuales.remove(indiceBorrar);

				if (control != null && posicionReceta >= 0) {
					try {
						control.borrarFoto(posicionReceta, indiceBorrar);
					} catch (FotoNoExisteException ex) {
						JOptionPane.showMessageDialog(this, ex.getMessage(),
								"Aviso", JOptionPane.WARNING_MESSAGE);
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
			lblVacio.setAlignmentX(CENTER_ALIGNMENT);
			contenedorMiniaturas.add(Box.createVerticalGlue());
			contenedorMiniaturas.add(lblVacio);
			contenedorMiniaturas.add(Box.createVerticalGlue());
		} else {
			for (int i = 0; i < fotosActuales.size(); i++) {
				final int indiceActual = i;
				Image foto = fotosActuales.get(i);
				Image escalada = foto.getScaledInstance(
						ANCHO_MINIATURA, ALTO_MINIATURA, Image.SCALE_SMOOTH);

				JLabel lblFoto = new JLabel(new ImageIcon(escalada));
				lblFoto.setAlignmentX(CENTER_ALIGNMENT);
				lblFoto.setPreferredSize(new Dimension(ANCHO_MINIATURA + 8, ALTO_MINIATURA + 8));
				lblFoto.setMaximumSize(new Dimension(ANCHO_MINIATURA + 8, ALTO_MINIATURA + 8));

				if (i == indiceSeleccionado) {
					lblFoto.setBorder(BorderFactory.createLineBorder(Color.BLUE, 2));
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