package GUI;

import Control.ControlRecetas;
import Control.FiltrarDificultad;
import Control.FiltrarDuracion;
import Control.FiltrarEtiqueta;
import Logica.Dificultad;
import Logica.Etiqueta;
import Logica.Receta;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class VentanaQueCocinar extends JFrame {

	private static final String[] OPCIONES_DURACION = {
		"Menos de 30 min",
		"30 a 60 min",
		"Más de 60 min"
	};

	private ControlRecetas control;

	private JCheckBox chkDuracion;
	private JComboBox<String> cmbDuracion;

	private JCheckBox chkDificultad;
	private JComboBox<Dificultad> cmbDificultad;

	private JCheckBox chkEtiqueta;
	private JComboBox<String> cmbEtiqueta;

	private JButton btnFiltrar;
	private JButton btnLimpiar;
	private JButton btnVer;

	private JTable tablaRecetas;
	private DefaultTableModel modeloTabla;
	private List<Receta> recetasMostradas;

	public VentanaQueCocinar(ControlRecetas control) {
		this.control = control;
		this.recetasMostradas = new ArrayList<>();
		configurarVentana();
		inicializarComponentes();
		cargarOpcionesEtiquetas();
		actualizarResultados();
	}

	private void configurarVentana() {
		setTitle("¿Qué cocinar?");
		setSize(640, 460);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLayout(new BorderLayout(10, 10));
	}

	private void inicializarComponentes() {
		JPanel panelSuperior = new JPanel(new BorderLayout(5, 5));
		panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

		JPanel panelFiltros = new JPanel(new GridLayout(3, 2, 8, 6));
		panelFiltros.setBorder(BorderFactory.createTitledBorder("Filtros"));

		chkDuracion = new JCheckBox("Duración");
		cmbDuracion = new JComboBox<>(OPCIONES_DURACION);
		cmbDuracion.setEnabled(false);
		chkDuracion.addActionListener(e -> cmbDuracion.setEnabled(chkDuracion.isSelected()));

		chkDificultad = new JCheckBox("Dificultad");
		cmbDificultad = new JComboBox<>(Dificultad.values());
		cmbDificultad.setEnabled(false);
		chkDificultad.addActionListener(e -> cmbDificultad.setEnabled(chkDificultad.isSelected()));

		chkEtiqueta = new JCheckBox("Etiqueta");
		cmbEtiqueta = new JComboBox<>();
		cmbEtiqueta.setEnabled(false);
		chkEtiqueta.addActionListener(e -> cmbEtiqueta.setEnabled(chkEtiqueta.isSelected()));

		panelFiltros.add(chkDuracion);
		panelFiltros.add(cmbDuracion);
		panelFiltros.add(chkDificultad);
		panelFiltros.add(cmbDificultad);
		panelFiltros.add(chkEtiqueta);
		panelFiltros.add(cmbEtiqueta);

		JPanel panelAccionesFiltro = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
		btnLimpiar = new JButton("Limpiar");
		btnFiltrar = new JButton("Aplicar filtros");

		btnLimpiar.addActionListener(e -> limpiarFiltros());
		btnFiltrar.addActionListener(e -> actualizarResultados());

		panelAccionesFiltro.add(btnLimpiar);
		panelAccionesFiltro.add(btnFiltrar);

		panelSuperior.add(panelFiltros, BorderLayout.CENTER);
		panelSuperior.add(panelAccionesFiltro, BorderLayout.SOUTH);
		add(panelSuperior, BorderLayout.NORTH);

		modeloTabla = new DefaultTableModel(new Object[]{"Receta", "En alacena"}, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tablaRecetas = new JTable(modeloTabla);
		tablaRecetas.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

		JScrollPane scrollTabla = new JScrollPane(tablaRecetas);
		scrollTabla.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
		add(scrollTabla, BorderLayout.CENTER);

		JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
		btnVer = new JButton("Ver");
		btnVer.addActionListener(e -> verRecetaSeleccionada());
		panelInferior.add(btnVer);
		add(panelInferior, BorderLayout.SOUTH);
	}

	public void cargarOpcionesEtiquetas() {
		cmbEtiqueta.removeAllItems();
		if (control != null && control.verListaRecetas() != null) {
			List<String> tagsUnicos = new ArrayList<>();
			for (Receta receta : control.verListaRecetas()) {
				if (receta != null && receta.getEtiquetas() != null) {
					for (Etiqueta tag : receta.getEtiquetas()) {
						if (tag != null && tag.getTag() != null) {
							String limpio = tag.getTag().trim();
							if (!limpio.isEmpty() && !contieneTextoIgnorandoCaso(tagsUnicos, limpio)) {
								tagsUnicos.add(limpio);
							}
						}
					}
				}
			}
			tagsUnicos.sort(String::compareToIgnoreCase);
			for (String tagTexto : tagsUnicos) {
				cmbEtiqueta.addItem(tagTexto);
			}
		}
	}

	private boolean contieneTextoIgnorandoCaso(List<String> lista, String candidato) {
		boolean encontrada = false;
		if (lista != null && candidato != null) {
			for (String item : lista) {
				if (item != null && item.trim().equalsIgnoreCase(candidato.trim())) {
					encontrada = true;
				}
			}
		}
		return encontrada;
	}

	private void limpiarFiltros() {
		chkDuracion.setSelected(false);
		cmbDuracion.setEnabled(false);

		chkDificultad.setSelected(false);
		cmbDificultad.setEnabled(false);

		chkEtiqueta.setSelected(false);
		cmbEtiqueta.setEnabled(false);

		actualizarResultados();
	}

	public void actualizarResultados() {
		modeloTabla.setRowCount(0);
		recetasMostradas = new ArrayList<>();

		if (control != null && control.verListaRecetas() != null) {
			List<Receta> candidatas = new ArrayList<>(control.verListaRecetas());

			if (chkDuracion.isSelected()) {
				int codigoRango = cmbDuracion.getSelectedIndex() + 1;
				FiltrarDuracion filtroDur = new FiltrarDuracion(codigoRango);
				control.setEstrategiasFiltro(filtroDur);
				candidatas = control.aplicarFiltro(candidatas);
			}

			if (chkDificultad.isSelected()) {
				Dificultad difSeleccionada = (Dificultad) cmbDificultad.getSelectedItem();
				FiltrarDificultad filtroDif = new FiltrarDificultad(difSeleccionada);
				control.setEstrategiasFiltro(filtroDif);
				candidatas = control.aplicarFiltro(candidatas);
			}

			if (chkEtiqueta.isSelected()) {
				String tagSeleccionado = (String) cmbEtiqueta.getSelectedItem();
				if (tagSeleccionado != null) {
					FiltrarEtiqueta filtroTag = new FiltrarEtiqueta(new Etiqueta(tagSeleccionado));
					control.setEstrategiasFiltro(filtroTag);
					candidatas = control.aplicarFiltro(candidatas);
				}
			}

			recetasMostradas = control.ordenarRecetasPorDisponibilidad(candidatas);

			for (Receta receta : recetasMostradas) {
				String nombreReceta = (receta != null && receta.getNombre() != null)
						? receta.getNombre().trim()
						: "";
				String estadoAlacena = control.formatearEstadoAlacena(receta);
				modeloTabla.addRow(new Object[]{nombreReceta, estadoAlacena});
			}
		}
	}

	private void verRecetaSeleccionada() {
		int fila = tablaRecetas.getSelectedRow();
		if (fila >= 0 && fila < recetasMostradas.size()) {
			Receta seleccionada = recetasMostradas.get(fila);
			if (seleccionada != null) {
				// Ajusta el constructor o método de modo VER según la firma final de VentanaReceta
				VentanaReceta ventana = new VentanaReceta(control, seleccionada, true);
				ventana.setVisible(true);
			}
		} else {
			JOptionPane.showMessageDialog(this,
					"Selecciona una receta de la tabla para verla.",
					"Aviso",
					JOptionPane.INFORMATION_MESSAGE);
		}
	}
}