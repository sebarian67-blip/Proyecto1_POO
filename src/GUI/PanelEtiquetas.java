package GUI;

import Control.Control;
import Logica.Etiqueta;
import java.awt.BorderLayout;

import java.awt.Color;

import java.awt.FlowLayout;
import java.awt.Font;

import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import javax.swing.border.TitledBorder;


public class PanelEtiquetas extends JPanel {

	private static final Color ROJO = new Color(218, 41, 28);
	private static final Color AMARILLO = new Color(255, 199, 44);
	private static final Color OSCURO = new Color(39, 37, 31);
	private static final Color BLANCO = Color.WHITE;
	private static final Color AMARILLO_APAGADO = new Color(255, 236, 179);
	private static final Color GRIS_TEXTO = new Color(140, 140, 140);

	private JList<String> listaEtiquetas;
	private DefaultListModel<String> modeloEtiquetas;
	private JButton btnAgregar;
	private JButton btnEliminar;

	private Control control;
	private List<Etiqueta> etiquetasActuales;
	private boolean editable;

	public PanelEtiquetas() {
		this.etiquetasActuales = new ArrayList<>();
		this.editable = true;
		inicializarComponentes();
	}

	public PanelEtiquetas(Control control) {
		this.control = control;
		this.etiquetasActuales = new ArrayList<>();
		this.editable = true;
		inicializarComponentes();
	}

	private void inicializarComponentes() {
		setLayout(new BorderLayout(5, 5));

		TitledBorder borde = BorderFactory.createTitledBorder("Etiquetas");
		borde.setTitleColor(ROJO);
		borde.setTitleFont(new Font("Arial", Font.BOLD, 14));
		setBorder(borde);
		setBackground(BLANCO);

		modeloEtiquetas = new DefaultListModel<>();
		listaEtiquetas = new JList<>(modeloEtiquetas);

		listaEtiquetas.setFont(new Font("Arial", Font.PLAIN, 14));
		listaEtiquetas.setBackground(BLANCO);
		listaEtiquetas.setForeground(OSCURO);
		listaEtiquetas.setSelectionBackground(AMARILLO);
		listaEtiquetas.setSelectionForeground(OSCURO);
		JScrollPane scroll = new JScrollPane(listaEtiquetas);
		scroll.getViewport().setBackground(BLANCO);
		add(scroll, BorderLayout.CENTER);


		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));

		panelBotones.setBackground(BLANCO);

		btnEliminar = new JButton("Eliminar");
		btnAgregar = new JButton("Agregar");

		estilizarBoton(btnEliminar);
		estilizarBoton(btnAgregar);


		btnAgregar.addActionListener(e -> agregarEtiqueta());
		btnEliminar.addActionListener(e -> eliminarEtiquetaSeleccionada());

		panelBotones.add(btnEliminar);
		panelBotones.add(btnAgregar);
		add(panelBotones, BorderLayout.SOUTH);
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

	public void cargarEtiquetas(List<Etiqueta> etiquetas) {
		etiquetasActuales = new ArrayList<>();
		if (etiquetas != null) {
			for (Etiqueta tag : etiquetas) {
				if (tag != null && tag.getTag() != null) {
					String limpio = tag.getTag().trim();
					if (!limpio.isEmpty() && !contieneEtiqueta(limpio)) {
						etiquetasActuales.add(new Etiqueta(limpio));
					}
				}
			}
		}
		refrescarLista();
	}

	public List<Etiqueta> getEtiquetas() {
		List<Etiqueta> copia = new ArrayList<>();
		for (Etiqueta tag : etiquetasActuales) {
			if (tag != null && tag.getTag() != null) {
				copia.add(new Etiqueta(tag.getTag().trim()));
			}
		}
		return copia;
	}

	public void setEditable(boolean editable) {
		this.editable = editable;
		listaEtiquetas.setEnabled(editable);

		cambiarEstado(btnAgregar, editable);
		cambiarEstado(btnEliminar, editable);
	}

	private void agregarEtiqueta() {
		boolean continuar = editable;
		if (continuar) {
			Control fuente = control;
			if (fuente == null) {
			    fuente = Control.getInstance();
			}
			JComboBox<String> combo = new JComboBox<>();
			combo.setEditable(true); //se puede escribir una nueva o elegir una existente
			for (Etiqueta existente : fuente.verListaEtiquetas()) {
				if (existente != null && existente.getTag() != null) {
					String texto = existente.getTag().trim();
					if (!texto.isEmpty() && !contieneEtiqueta(texto)) { //no se ofrecen las que la receta ya tiene
						combo.addItem(texto);
					}
				}
			}
			combo.setSelectedItem("");

			int opcion = JOptionPane.showConfirmDialog(this,
					new Object[] {"Escribe una etiqueta nueva o elige una existente:", combo},
					"Agregar etiqueta", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
			if (opcion == JOptionPane.OK_OPTION) {
				Object escrito = combo.getEditor().getItem(); //lo que se ve en el cuadro, escrito o elegido
				String limpio = escrito == null ? "" : escrito.toString().trim();
				if (limpio.isEmpty()) {
					JOptionPane.showMessageDialog(this, "La etiqueta no puede estar vacía.",
							"Aviso", JOptionPane.WARNING_MESSAGE);
				} else if (contieneEtiqueta(limpio)) {
					JOptionPane.showMessageDialog(this, "Esa etiqueta ya está agregada en la receta.",
							"Etiqueta duplicada", JOptionPane.INFORMATION_MESSAGE);
				} else {
					etiquetasActuales.add(new Etiqueta(limpio));
					if (control != null) {
						control.addEtiqueta(limpio);
					}
					refrescarLista();
				}
			}
		}
	}

	private void eliminarEtiquetaSeleccionada() {
		boolean continuar = editable;
		if (continuar) {
			int indice = listaEtiquetas.getSelectedIndex();
			if (indice >= 0 && indice < etiquetasActuales.size()) {
				if (!Mensajes.confirmar(this, "¿Quitar la etiqueta " + etiquetasActuales.get(indice).getTag() + "?")) { //se confirma antes de quitarla
					return;
				}
				etiquetasActuales.remove(indice);
				refrescarLista();
			}
		}
	}

	private boolean contieneEtiqueta(String candidato) {
		boolean encontrada = false;
		if (candidato != null) {
			String objetivo = candidato.trim();
			for (Etiqueta actual : etiquetasActuales) {
				if (actual != null && actual.getTag() != null) {
					if (actual.getTag().trim().equalsIgnoreCase(objetivo)) {
						encontrada = true;
					}
				}
			}
		}
		return encontrada;
	}

	private void refrescarLista() {
		modeloEtiquetas.clear();
		for (Etiqueta actual : etiquetasActuales) {
			if (actual != null && actual.getTag() != null) {
				modeloEtiquetas.addElement(actual.getTag().trim());
			}
		}
	}
}