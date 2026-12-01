package GUI;

import Control.Control;
import Excepciones.RecetaNoExisteException;
import Logica.Receta;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
// [NUEVO] Se elimina WindowAdapter/WindowEvent si ya no se usan listeners externos con JDialog modal
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

public class VentanaRecetas extends JFrame {

	// Paleta de colores
	private static final Color ROJO = new Color(218, 41, 28);
	private static final Color AMARILLO = new Color(255, 199, 44);
	private static final Color OSCURO = new Color(39, 37, 31);
	private static final Color BLANCO = Color.WHITE;

	// Colores de un botón que no está disponible
	private static final Color AMARILLO_APAGADO = new Color(255, 236, 179);
	private static final Color GRIS_TEXTO = new Color(140, 140, 140);

	private Control control;

	private JButton btnAgregar;
	private JButton btnEliminar;
	private JButton btnEditar;
	private JButton btnVer;

	private JTable tablaRecetas;
	private DefaultTableModel modeloTabla;
	private JCheckBox chkTodas; // la cajita del encabezado que marca o desmarca todas

	public VentanaRecetas() {
		control = Control.getInstance();
		configurarVentana();
		inicializarComponentes();
		cargarTabla();
	}

	private void configurarVentana() {
		setTitle("Recetas del Tío Cannelón (RECETAS)");
		setSize(640, 460);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // solo cierra esta ventana, no la aplicación
		setLayout(new BorderLayout());
	}

	// Primero se crean los botones y después la tabla, porque la tabla los actualiza
	private void inicializarComponentes() {
		JPanel norte = new JPanel(new BorderLayout());
		norte.add(crearTitulo(), BorderLayout.NORTH);
		norte.add(crearPanelBotones(), BorderLayout.CENTER);
		add(norte, BorderLayout.NORTH);
		add(crearPanelTabla(), BorderLayout.CENTER);
		add(crearPanelInferior(), BorderLayout.SOUTH);
	}

	private JPanel crearPanelBotones() {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
		panel.setBackground(ROJO);

		btnAgregar = crearBoton("Agregar");
		btnEliminar = crearBoton("Eliminar");
		btnEditar = crearBoton("Editar");
		btnVer = crearBoton("Ver");

		btnAgregar.addActionListener(e -> agregarReceta());
		btnEliminar.addActionListener(e -> eliminarRecetas());
		btnEditar.addActionListener(e -> editarReceta());
		btnVer.addActionListener(e -> verReceta());

		panel.add(btnAgregar);
		panel.add(btnEliminar);
		panel.add(btnEditar);
		panel.add(btnVer);
		return panel;
	}
	// Barra inferior con el botón para volver al menú y el aviso de que todo se guarda solo
	private JPanel crearPanelInferior() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(ROJO);
		panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 15));

		JLabel aviso = new JLabel("Los cambios se guardan automáticamente");
		aviso.setFont(new Font("Arial", Font.ITALIC, 14));
		aviso.setForeground(BLANCO);

		JButton btnVolver = crearBoton("Volver al menú");
		btnVolver.setPreferredSize(new Dimension(170, 38));
		btnVolver.addActionListener(e -> dispose());

		panel.add(aviso, BorderLayout.WEST);
		panel.add(btnVolver, BorderLayout.EAST);
		return panel;
	}

	private JPanel crearPanelTabla() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(BLANCO);
		panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

		// La primera columna es la cajita. Ninguna celda se edita de forma directa:
		// las cajitas se marcan con el click que captura el MouseAdapter de más abajo
		modeloTabla = new DefaultTableModel(new Object[] {"", "Receta", "Dificultad", "Tiempo"}, 0) {
			@Override
			public Class<?> getColumnClass(int columna) {
				return columna == 0 ? Boolean.class : String.class;
			}

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
		// cada vez que se marca o desmarca una cajita se revisa qué botones quedan disponibles
		modeloTabla.addTableModelListener(e -> actualizarBotones());

		// las filas marcadas se pintan de amarillo, las demás de blanco
		tablaRecetas = new JTable(modeloTabla) {
			@Override
			public Component prepareRenderer(TableCellRenderer renderer, int fila, int columna) {
				Component celda = super.prepareRenderer(renderer, fila, columna);
				boolean marcada = Boolean.TRUE.equals(getValueAt(fila, 0));
				celda.setBackground(marcada ? AMARILLO : BLANCO);
				celda.setForeground(OSCURO);
				return celda;
			}
		};
		tablaRecetas.setRowSelectionAllowed(false); // la selección la llevan las cajitas
		tablaRecetas.setRowHeight(26);
		tablaRecetas.setFont(new Font("Arial", Font.PLAIN, 15));
		tablaRecetas.getColumnModel().getColumn(0).setMinWidth(40);
		tablaRecetas.getColumnModel().getColumn(0).setMaxWidth(40);

		tablaRecetas.getTableHeader().setFont(new Font("Arial", Font.BOLD, 15));
		tablaRecetas.getTableHeader().setBackground(ROJO);
		tablaRecetas.getTableHeader().setForeground(BLANCO);
		tablaRecetas.getTableHeader().setOpaque(true);
		tablaRecetas.getTableHeader().setReorderingAllowed(false); // la columna de la cajita no se mueve

		// la cajita del encabezado: aparece marcada cuando todas las recetas están marcadas
		chkTodas = new JCheckBox();
		chkTodas.setHorizontalAlignment(SwingConstants.CENTER);
		chkTodas.setOpaque(true);
		chkTodas.setBackground(ROJO);
		tablaRecetas.getColumnModel().getColumn(0).setHeaderRenderer((tabla, valor, seleccionada, foco, fila, columna) -> {
			chkTodas.setSelected(todasMarcadas());
			return chkTodas;
		});

		// un click en el encabezado de la primera columna marca o desmarca todas
		tablaRecetas.getTableHeader().addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int columna = tablaRecetas.getTableHeader().columnAtPoint(e.getPoint());
				if (columna == 0) {
					marcarTodas(!todasMarcadas());
				}
			}
		});

		// un click en cualquier parte de la fila, incluida la cajita, marca o desmarca esa fila
		tablaRecetas.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				int fila = tablaRecetas.rowAtPoint(e.getPoint());
				if (fila >= 0) {
					boolean marcada = Boolean.TRUE.equals(modeloTabla.getValueAt(fila, 0));
					modeloTabla.setValueAt(!marcada, fila, 0);
				}
			}
		});

		JScrollPane scroll = new JScrollPane(tablaRecetas);
		scroll.getViewport().setBackground(BLANCO);
		panel.add(scroll, BorderLayout.CENTER);
		return panel;
	}

	private JButton crearBoton(String texto) {
		JButton boton = new JButton(texto);
		boton.setFont(new Font("Arial", Font.BOLD, 16));
		boton.setPreferredSize(new Dimension(120, 38));
		boton.setBackground(AMARILLO);
		boton.setForeground(OSCURO);
		boton.setOpaque(true);
		boton.setContentAreaFilled(true);
		boton.setBorderPainted(false);
		boton.setFocusPainted(false);
		return boton;
	}

	// La tabla muestra las recetas en el mismo orden que la lista de Control,
	// así que la fila de la tabla es la posición de la receta.
	private void cargarTabla() {
		modeloTabla.setRowCount(0);
		for (Receta receta : control.verListaRecetas()) {
			String dificultad = receta.getDificultad() != null ? receta.getDificultad().toString() : "-";
			String tiempo = formatearTiempo(receta.getTiempo());
			modeloTabla.addRow(new Object[] {false, receta.getNombre(), dificultad, tiempo});
		}
		actualizarBotones();
	}

	// El tiempo de la receta se guarda en horas. Aquí solo se muestra de la forma más clara:
	// en minutos si dura menos de una hora, en horas si es exacto, o en horas y minutos si es mixto.
	private String formatearTiempo(Double tiempo) {
		if (tiempo == null) {
			return "-";
		}
		long minutosTotales = Math.round(tiempo * 60);
		long horas = minutosTotales / 60;
		long minutos = minutosTotales % 60;
		if (horas == 0) {
			return minutos + " min";
		}
		if (minutos == 0) {
			return horas + " h";
		}
		return horas + " h " + minutos + " min";
	}

	// Devuelve las posiciones de todas las recetas que tienen la cajita marcada, de menor a mayor
	private List<Integer> obtenerFilasMarcadas() {
		List<Integer> marcadas = new ArrayList<>();
		for (int fila = 0; fila < modeloTabla.getRowCount(); fila++) {
			if (Boolean.TRUE.equals(modeloTabla.getValueAt(fila, 0))) {
				marcadas.add(fila);
			}
		}
		return marcadas;
	}

	// Es verdadero solo si hay recetas y todas están marcadas
	private boolean todasMarcadas() {
		int total = modeloTabla.getRowCount();
		return total > 0 && obtenerFilasMarcadas().size() == total;
	}

	// Marca o desmarca la cajita de todas las recetas
	private void marcarTodas(boolean marcar) {
		for (int fila = 0; fila < modeloTabla.getRowCount(); fila++) {
			modeloTabla.setValueAt(marcar, fila, 0);
		}
	}

	// Si hay varias recetas marcadas, los botones que solo funcionan con una se apagan.
	// Eliminar siempre queda disponible porque sí funciona con varias.
	private void actualizarBotones() {
		boolean variasMarcadas = obtenerFilasMarcadas().size() > 1;
		cambiarEstado(btnAgregar, !variasMarcadas);
		cambiarEstado(btnEditar, !variasMarcadas);
		cambiarEstado(btnVer, !variasMarcadas);
		tablaRecetas.getTableHeader().repaint(); // para que la cajita del encabezado se actualice
		tablaRecetas.repaint(); // para que se repinte toda la fila y no solo la cajita que cambió
	}

	private void cambiarEstado(JButton boton, boolean disponible) {
		boton.setEnabled(disponible);
		boton.setBackground(disponible ? AMARILLO : AMARILLO_APAGADO);
		boton.setForeground(disponible ? OSCURO : GRIS_TEXTO);
	}

	// Título que va arriba de la barra de botones, igual que en alacena y utensilios
	private JLabel crearTitulo() {
		JLabel titulo = new JLabel("Administrador de tus Recetas", SwingConstants.CENTER);
		titulo.setFont(new Font("Arial", Font.BOLD, 20));
		titulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
		titulo.setOpaque(true);
		titulo.setBackground(ROJO);
		titulo.setForeground(BLANCO);
		return titulo;
	}

	// Devuelve la posición de la única receta marcada, o -1 (y avisa) si no hay exactamente una
	private int obtenerUnaFilaMarcada() {
		List<Integer> marcadas = obtenerFilasMarcadas();
		if (marcadas.isEmpty()) {
			Mensajes.info(this, "Selecciona una receta de la tabla.");
			return -1;
		}
		if (marcadas.size() > 1) {
			Mensajes.info(this, "Selecciona solo una receta.");
			return -1;
		}
		return marcadas.get(0);
	}

	private void agregarReceta() {
		// [NUEVO] Se pasa 'this' como owner para modalidad y se recarga la tabla al cerrar
		VentanaReceta ventana = new VentanaReceta(this, control, null, VentanaReceta.Modo.AGREGAR);
		ventana.setVisible(true);
		cargarTabla();
	}

	private void eliminarRecetas() {
		List<Integer> marcadas = obtenerFilasMarcadas();
		if (marcadas.isEmpty()) {
			Mensajes.info(this, "Selecciona al menos una receta de la tabla.");
			return;
		}
		String mensaje;
		if (marcadas.size() == 1) {
			mensaje = "La receta se eliminará permanentemente. ¿Continuar?";
		} else {
			mensaje = "Se eliminarán " + marcadas.size() + " recetas permanentemente. ¿Continuar?";
		}
		if (Mensajes.confirmar(this, mensaje)) {
			try {
				// se borra de la última a la primera para que las posiciones no se muevan
				for (int i = marcadas.size() - 1; i >= 0; i--) {
					control.borrarReceta(marcadas.get(i));
				}
			} catch (RecetaNoExisteException ex) {
				Mensajes.error(this, ex.getMessage());
			}
			control.guardar();
			cargarTabla();
		}
	}

	private void editarReceta() {
		int fila = obtenerUnaFilaMarcada();
		if (fila >= 0) {
			try {
				Receta receta = control.verReceta(fila);
				// [NUEVO] Modal con owner 'this'; al ser APPLICATION_MODAL, setVisible bloquea hasta cerrar
				VentanaReceta ventana = new VentanaReceta(
						this, control, receta, VentanaReceta.Modo.EDITAR);
				ventana.setVisible(true);
				cargarTabla(); // [NUEVO] Refresca al regresar de la ventana modal
			} catch (RecetaNoExisteException e) {
				Mensajes.error(this, e.getMessage());
			}
		}
	}

	private void verReceta() {
		int fila = obtenerUnaFilaMarcada();
		if (fila >= 0) {
			try {
				Receta receta = control.verReceta(fila);
				// [NUEVO] Se pasa 'this' como owner para modalidad
				VentanaReceta ventana = new VentanaReceta(
						this, control, receta, VentanaReceta.Modo.VER);
				ventana.setVisible(true);
				cargarTabla();
			} catch (RecetaNoExisteException e) {
				Mensajes.error(this, e.getMessage());
			}
		}
	}
}