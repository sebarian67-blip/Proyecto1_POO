package GUI;

import Control.ControlRecetas;
import Logica.Etiqueta;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class PanelEtiquetas extends JPanel {

	private JList<String> listaEtiquetas;
	private DefaultListModel<String> modeloEtiquetas;
	private JButton btnAgregar;
	private JButton btnEliminar;

	private ControlRecetas control;
	private List<Etiqueta> etiquetasActuales;
	private boolean editable;

	public PanelEtiquetas() {
		this.etiquetasActuales = new ArrayList<>();
		this.editable = true;
		inicializarComponentes();
	}

	public PanelEtiquetas(ControlRecetas control) {
		this.control = control;
		this.etiquetasActuales = new ArrayList<>();
		this.editable = true;
		inicializarComponentes();
	}

	private void inicializarComponentes() {
		setLayout(new BorderLayout(5, 5));
		setBorder(BorderFactory.createTitledBorder("Etiquetas"));

		modeloEtiquetas = new DefaultListModel<>();
		listaEtiquetas = new JList<>(modeloEtiquetas);
		add(new JScrollPane(listaEtiquetas), BorderLayout.CENTER);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
		btnEliminar = new JButton("-");
		btnAgregar = new JButton("+");

		btnAgregar.addActionListener(e -> agregarEtiqueta());
		btnEliminar.addActionListener(e -> eliminarEtiquetaSeleccionada());

		panelBotones.add(btnEliminar);
		panelBotones.add(btnAgregar);
		add(panelBotones, BorderLayout.SOUTH);
	}

	public void setControl(ControlRecetas control) {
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
		btnAgregar.setEnabled(editable);
		btnEliminar.setEnabled(editable);
	}

	private void agregarEtiqueta() {
		boolean continuar = editable;
		if (continuar) {
			String entrada = JOptionPane.showInputDialog(this, "Nombre de la etiqueta:");
			if (entrada != null) {
				String limpio = entrada.trim();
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