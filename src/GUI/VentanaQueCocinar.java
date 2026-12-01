package GUI;

import Control.Control;
import Control.FiltrarDificultad;
import Control.FiltrarDuracion;
import Control.FiltrarEtiqueta;
import Logica.Dificultad;
import Logica.Etiqueta;
import Logica.Receta;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class VentanaQueCocinar extends JFrame {

	// [NUEVO] Identificador de serialización para evitar advertencias del compilador
	private static final long serialVersionUID = 1L;

	private static final String[] OPCIONES_DURACION = {
		"Menos de 30 min",
		"30 a 60 min",
		"Más de 60 min"
	};

	private static final Color ROJO = new Color(218, 41, 28);
	private static final Color AMARILLO = new Color(255, 199, 44);
	private static final Color OSCURO = new Color(39, 37, 31);
	private static final Color BLANCO = Color.WHITE;

	private Control control;

	private JCheckBox chkDuracion;
	private JComboBox<String> cmbDuracion;

	private JCheckBox chkDificultad;
	private JComboBox<Dificultad> cmbDificultad;

	private JCheckBox chkEtiqueta;
	private JComboBox<String> cmbEtiqueta;

	private JButton btnFiltrar;
	private JButton btnLimpiar;
	private JButton btnVer;
	private JButton btnVolver;

	private JTable tablaRecetas;
	private DefaultTableModel modeloTabla;
	private List<Receta> recetasMostradas;

	public VentanaQueCocinar(Control control) {
		this.control = control;
		this.recetasMostradas = new ArrayList<>();
		configurarVentana();
		inicializarComponentes();
		cargarOpcionesEtiquetas();
		actualizarResultados();
	}

	private void configurarVentana() {
		setTitle("Recetas del Tío Cannelón (¿QUÉ COCINAR?)");
		setSize(640, 460);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLayout(new BorderLayout(10, 10));

		getContentPane().setBackground(BLANCO);
	}

	private void inicializarComponentes() {
		JPanel panelSuperior = new JPanel(new BorderLayout(5, 5));
		panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
		panelSuperior.setBackground(BLANCO);

		JPanel panelFiltros = new JPanel(new GridLayout(3, 2, 8, 6));
		panelFiltros.setBorder(crearBordeTitulo("Filtros"));
		panelFiltros.setBackground(BLANCO);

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

		estilizarCheck(chkDuracion);
		estilizarCheck(chkDificultad);
		estilizarCheck(chkEtiqueta);
		estilizarCombo(cmbDuracion);
		estilizarCombo(cmbDificultad);
		estilizarCombo(cmbEtiqueta);

		panelFiltros.add(chkDuracion);
		panelFiltros.add(cmbDuracion);
		panelFiltros.add(chkDificultad);
		panelFiltros.add(cmbDificultad);
		panelFiltros.add(chkEtiqueta);
		panelFiltros.add(cmbEtiqueta);

		JPanel panelAccionesFiltro = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
		panelAccionesFiltro.setBackground(BLANCO);

		btnLimpiar = new JButton("Limpiar");
		btnFiltrar = new JButton("Aplicar filtros");

		estilizarBoton(btnLimpiar);
		estilizarBoton(btnFiltrar);

		btnLimpiar.addActionListener(e -> limpiarFiltros());
		btnFiltrar.addActionListener(e -> actualizarResultados());

		panelAccionesFiltro.add(btnLimpiar);
		panelAccionesFiltro.add(btnFiltrar);

		panelSuperior.add(panelFiltros, BorderLayout.CENTER);
		panelSuperior.add(panelAccionesFiltro, BorderLayout.SOUTH);
		add(panelSuperior, BorderLayout.NORTH);

		// la primera columna es la casilla; solo puede haber una marcada a la vez
		modeloTabla = new DefaultTableModel(new Object[]{"", "Receta", "En alacena"}, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public Class<?> getColumnClass(int columna) {
				return columna == 0 ? Boolean.class : String.class;
			}

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};

		// la fila marcada se pinta de amarillo, las demás de blanco
		tablaRecetas = new JTable(modeloTabla) {
			private static final long serialVersionUID = 1L;

			@Override
			public Component prepareRenderer(TableCellRenderer renderer, int fila, int columna) {
				Component celda = super.prepareRenderer(renderer, fila, columna);
				boolean marcada = Boolean.TRUE.equals(getValueAt(fila, 0));
				celda.setBackground(marcada ? AMARILLO : BLANCO);
				celda.setForeground(OSCURO);
				return celda;
			}
		};
		tablaRecetas.setRowSelectionAllowed(false); // la selección la lleva la casilla
		tablaRecetas.setRowHeight(26);
		tablaRecetas.setFont(new Font("Arial", Font.PLAIN, 15));
		tablaRecetas.getColumnModel().getColumn(0).setMinWidth(40);
		tablaRecetas.getColumnModel().getColumn(0).setMaxWidth(40);

		tablaRecetas.getTableHeader().setFont(new Font("Arial", Font.BOLD, 15));
		tablaRecetas.getTableHeader().setBackground(ROJO);
		tablaRecetas.getTableHeader().setForeground(BLANCO);
		tablaRecetas.getTableHeader().setOpaque(true);
		tablaRecetas.getTableHeader().setReorderingAllowed(false);

		// un click en cualquier parte de la fila la marca y desmarca las demás; si ya estaba marcada, se desmarca
		tablaRecetas.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				int fila = tablaRecetas.rowAtPoint(e.getPoint());
				if (fila >= 0) {
					boolean yaMarcada = Boolean.TRUE.equals(modeloTabla.getValueAt(fila, 0));
					marcarSoloUna(yaMarcada ? -1 : fila);
				}
			}
		});

		JScrollPane scrollTabla = new JScrollPane(tablaRecetas);
		scrollTabla.getViewport().setBackground(BLANCO);
		scrollTabla.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

		JPanel panelTabla = new JPanel(new BorderLayout());
		panelTabla.setBackground(BLANCO);
		panelTabla.setBorder(BorderFactory.createEmptyBorder(5, 15, 15, 15));
		panelTabla.add(scrollTabla, BorderLayout.CENTER);
		add(panelTabla, BorderLayout.CENTER);

		JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
		panelInferior.setBackground(ROJO);
		
		btnVer = new JButton("Ver");
		btnVolver = new JButton("Volver");
		estilizarBoton(btnVolver);
		estilizarBoton(btnVer);

		btnVer.addActionListener(e -> verRecetaSeleccionada());
		btnVolver.addActionListener(e->dispose());
		panelInferior.add(btnVolver);
		panelInferior.add(btnVer);
		add(panelInferior, BorderLayout.SOUTH);
	}

	private TitledBorder crearBordeTitulo(String titulo) {
		TitledBorder borde = BorderFactory.createTitledBorder(titulo);
		borde.setTitleColor(ROJO);
		borde.setTitleFont(new Font("Arial", Font.BOLD, 14));
		return borde;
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

	private void estilizarCheck(JCheckBox check) {
		check.setFont(new Font("Arial", Font.BOLD, 14));
		check.setBackground(BLANCO);
		check.setForeground(OSCURO);
		check.setFocusPainted(false);
	}

	private void estilizarCombo(JComboBox<?> combo) {
		combo.setFont(new Font("Arial", Font.PLAIN, 14));
		combo.setBackground(BLANCO);
		combo.setForeground(OSCURO);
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
				modeloTabla.addRow(new Object[]{false, nombreReceta, estadoAlacena});
			}
		}
	}

	// marca solo la fila indicada y desmarca las demás; con -1 quedan todas desmarcadas
	private void marcarSoloUna(int filaAMarcar) {
		for (int fila = 0; fila < modeloTabla.getRowCount(); fila++) {
			modeloTabla.setValueAt(fila == filaAMarcar, fila, 0);
		}
	}

	// devuelve la posición de la fila marcada, o -1 si no hay ninguna
	private int obtenerFilaMarcada() {
		for (int fila = 0; fila < modeloTabla.getRowCount(); fila++) {
			if (Boolean.TRUE.equals(modeloTabla.getValueAt(fila, 0))) {
				return fila;
			}
		}
		return -1;
	}

	private void verRecetaSeleccionada() {
		int fila = obtenerFilaMarcada();
		if (fila >= 0 && fila < recetasMostradas.size()) {
			Receta seleccionada = recetasMostradas.get(fila);
			if (seleccionada != null) {
				//Guarda etiqueta seleccionada, abre VentanaReceta como diálogo modal con 'this' y refresca al cerrar
				String etiquetaPrevia = chkEtiqueta.isSelected() ? (String) cmbEtiqueta.getSelectedItem() : null;
				VentanaReceta ventana = new VentanaReceta(this, control, seleccionada, VentanaReceta.Modo.VER);
				ventana.setVisible(true);
				cargarOpcionesEtiquetas();
				if (etiquetaPrevia != null) {
					cmbEtiqueta.setSelectedItem(etiquetaPrevia);
				}
				actualizarResultados();
			}
		} else {
			JOptionPane.showMessageDialog(this,
					"Selecciona una receta de la tabla para verla.",
					"Aviso",
					JOptionPane.INFORMATION_MESSAGE);
		}
	}
}