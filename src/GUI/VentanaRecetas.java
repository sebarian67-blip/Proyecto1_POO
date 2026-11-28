package GUI;

import Control.ControlRecetas;
import Excepciones.RecetaNoExisteException;
import Logica.Receta;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class VentanaRecetas extends JFrame {

	// Paleta de colores
	private static final Color ROJO = new Color(218, 41, 28);
	private static final Color AMARILLO = new Color(255, 199, 44);
	private static final Color OSCURO = new Color(39, 37, 31);
	private static final Color BLANCO = Color.WHITE;

	private ControlRecetas control;

	private JButton btnAgregar;
	private JButton btnEliminar;
	private JButton btnEditar;
	private JButton btnVer;

	private JTable tablaRecetas;
	private DefaultTableModel modeloTabla;

	public VentanaRecetas() {
		control = ControlRecetas.getInstance();
		configurarVentana();
		inicializarComponentes();
		cargarTabla();
	}

	private void configurarVentana() {
		setTitle("Recetas Espectaculares (RECETAS)");
		setSize(640, 460);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // solo cierra esta ventana, no la aplicación
		setLayout(new BorderLayout());
	}

	private void inicializarComponentes() {
		add(crearPanelBotones(), BorderLayout.NORTH);
		add(crearPanelTabla(), BorderLayout.CENTER);
	}

	private JPanel crearPanelBotones() {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
		panel.setBackground(ROJO);

		btnAgregar = crearBoton("Agregar");
		btnEliminar = crearBoton("Eliminar");
		btnEditar = crearBoton("Editar");
		btnVer = crearBoton("Ver");

		btnAgregar.addActionListener(e -> agregarReceta());
		btnEliminar.addActionListener(e -> eliminarReceta());
		btnEditar.addActionListener(e -> editarReceta());
		btnVer.addActionListener(e -> verReceta());

		panel.add(btnAgregar);
		panel.add(btnEliminar);
		panel.add(btnEditar);
		panel.add(btnVer);
		return panel;
	}

	private JPanel crearPanelTabla() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(BLANCO);
		panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

		modeloTabla = new DefaultTableModel(new Object[] {"Receta", "Dificultad", "Tiempo"}, 0) {
			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};

		tablaRecetas = new JTable(modeloTabla);
		tablaRecetas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaRecetas.setRowHeight(26);
		tablaRecetas.setFont(new Font("Arial", Font.PLAIN, 15));
		tablaRecetas.setForeground(OSCURO);
		tablaRecetas.setSelectionBackground(AMARILLO);
		tablaRecetas.setSelectionForeground(OSCURO);

		tablaRecetas.getTableHeader().setFont(new Font("Arial", Font.BOLD, 15));
		tablaRecetas.getTableHeader().setBackground(ROJO);
		tablaRecetas.getTableHeader().setForeground(BLANCO);
		tablaRecetas.getTableHeader().setOpaque(true);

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
	// así que la fila seleccionada es la posición de la receta.
	private void cargarTabla() {
		modeloTabla.setRowCount(0);
		for (Receta receta : control.verListaRecetas()) {
			String dificultad = receta.getDificultad() != null ? receta.getDificultad().toString() : "-";
			String tiempo = receta.getTiempo() != null ? receta.getTiempo() + " h" : "-";
			modeloTabla.addRow(new Object[] {receta.getNombre(), dificultad, tiempo});
		}
	}

	// Devuelve la fila seleccionada o -1 si no hay ninguna (y avisa al usuario)
	private int obtenerFilaSeleccionada() {
		int fila = tablaRecetas.getSelectedRow();
		if (fila < 0) {
			Mensajes.info(this, "Selecciona una receta de la tabla.");
		}
		return fila;
	}

	private void agregarReceta() {
		Mensajes.info(this, "La pantalla para agregar recetas aún no está disponible.");
	}

	private void eliminarReceta() {
		int fila = obtenerFilaSeleccionada();
		if (fila >= 0) {
			if (Mensajes.confirmar(this, "La receta se eliminará permanentemente. ¿Continuar?")) {
				try {
					control.borrarReceta(fila);
				} catch (RecetaNoExisteException ex) {
					Mensajes.error(this, ex.getMessage());
				}
				cargarTabla();
			}
		}
	}

	private void editarReceta() {
		int fila = obtenerFilaSeleccionada();
		if (fila >= 0) {
			Mensajes.info(this, "La pantalla para editar recetas aún no está disponible.");
		}
	}

	private void verReceta() {
		int fila = obtenerFilaSeleccionada();
		if (fila >= 0) {
			Mensajes.info(this, "La pantalla para ver recetas aún no está disponible.");
		}
	}
}