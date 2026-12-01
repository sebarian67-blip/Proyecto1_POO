package GUI;

import Control.Control;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import Logica.Utensilio;

public class VentanaUtensilios extends JFrame {

	private static final long serialVersionUID = 1L;
	private static final Color ROJO = new Color(218, 41, 28);
	private static final Color AMARILLO = new Color(255, 199, 44);
	private static final Color OSCURO = new Color(39, 37, 31);
	private static final Color BLANCO = Color.WHITE;
	private static final Color AMARILLO_APAGADO = new Color(255, 236, 179);
	private static final Color GRIS_TEXTO = new Color(140, 140, 140);
	private Control control;
	private DefaultTableModel modeloTabla;
	private JTable tablaUtensilios;
	private JCheckBox chkTodas; // la cajita del encabezado que marca o desmarca todas
	private JButton botonAgregar;
	private JButton botonEliminar;
	private JButton botonEditar;
	private JButton botonDisponible;

	// Guardar y Cancelar confirman o descartan el borrador
	private JButton botonGuardar;
	private JButton botonCancelar;
	private List<Utensilio> borradorUtensilios;
	private List<Utensilio> originalesUtensilios; //el utensilio real de cada copia del borrador, null si es nuevo
	private boolean cambiosPendientes;

	public VentanaUtensilios(Control control) {
		this.control = control;
		setTitle("Recetas del Tío Cannelón (UTENSILIOS)");
		setSize(760, 460);
		// evita cerrar por accidente con la X si hay cambios sin guardar
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		setLocationRelativeTo(null);
		crearInterfaz();
		configurarBotones();
		cargarBorradorDesdeControl();
		actualizarLista();
		configurarCierreSeguro();
	}

	public void crearInterfaz() {
		setLayout(new BorderLayout());
		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
		botonAgregar = new JButton("Agregar");
		botonEditar = new JButton("Editar");
		botonEliminar = new JButton("Eliminar");
		botonDisponible = new JButton("Cambiar disponibilidad");

		botonGuardar = new JButton("Guardar");
		botonCancelar = new JButton("Cancelar");

		JLabel header = new JLabel("Administrador de tus Utensilios", SwingConstants.CENTER);
		header.setFont(new Font("SansSerif", Font.BOLD, 20));
		header.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

		panelBotones.add(botonAgregar);
		panelBotones.add(botonEditar);
		panelBotones.add(botonEliminar);
		panelBotones.add(botonDisponible);

		//el titulo va arriba y debajo la barra con las opciones, igual que en la ventana de recetas
		JPanel panelNorte = new JPanel(new BorderLayout());
		panelNorte.add(header, BorderLayout.NORTH);
		panelNorte.add(panelBotones, BorderLayout.CENTER);
		add(panelNorte, BorderLayout.NORTH);

		//abajo solo Guardar y Cancelar
		JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
		panelInferior.add(botonGuardar);
		panelInferior.add(botonCancelar);
		add(panelInferior, BorderLayout.SOUTH);

		//la tabla va después de los botones porque los actualiza
		add(crearPanelTabla(), BorderLayout.CENTER);

		getContentPane().setBackground(BLANCO);
		header.setFont(new Font("Arial", Font.BOLD, 20));
		header.setOpaque(true);
		header.setBackground(ROJO);
		header.setForeground(BLANCO);
		panelBotones.setBackground(ROJO);
		panelInferior.setBackground(ROJO);
		estilizarBoton(botonAgregar);
		estilizarBoton(botonEditar);
		estilizarBoton(botonEliminar);
		estilizarBoton(botonDisponible);
		estilizarBoton(botonGuardar);
		estilizarBoton(botonCancelar);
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

	//crea copias temporales para trabajar en borrador sin tocar el control hasta guardar
	private void cargarBorradorDesdeControl() {
		borradorUtensilios = new ArrayList<>();
		originalesUtensilios = new ArrayList<>(); //se llena a la par del borrador
		if (control != null && control.verListaUtensilios() != null) {
			for (Utensilio original : control.verListaUtensilios()) {
				if (original != null) {
					Utensilio copia = new Utensilio(original.getNombre());
					if (Boolean.TRUE.equals(original.getDisponible()) != Boolean.TRUE.equals(copia.getDisponible())) {
						copia.setDisponible();
					}
					borradorUtensilios.add(copia);
					originalesUtensilios.add(original); //la copia y su original quedan en la misma posición
				}
			}
		}
		cambiosPendientes = false;
	}

	//deja el borrador en orden alfabético sin romper el emparejamiento con sus originales
	private void ordenarBorrador() {
		List<Integer> indices = new ArrayList<>();
		for (int i = 0; i < borradorUtensilios.size(); i++) {
			indices.add(i);
		}
		indices.sort((a, b) -> borradorUtensilios.get(a).getNombre()
				.compareToIgnoreCase(borradorUtensilios.get(b).getNombre()));

		List<Utensilio> nuevoBorrador = new ArrayList<>();
		List<Utensilio> nuevosOriginales = new ArrayList<>();
		for (int i : indices) {
			nuevoBorrador.add(borradorUtensilios.get(i));
			nuevosOriginales.add(originalesUtensilios.get(i));
		}
		borradorUtensilios = nuevoBorrador;
		originalesUtensilios = nuevosOriginales;
	}

	//pinta la lista visual leyendo el borrador en memoria
	public void actualizarLista() {
		modeloTabla.setRowCount(0);
		if (borradorUtensilios == null) {
			return;
		}
		for (Utensilio u : borradorUtensilios) {
			String estado;
			if (u.getDisponible()) {
				estado = "Disponible";
			} else {
				estado = "No Disponible";
			}
			modeloTabla.addRow(new Object[] {false, u.getNombre(), estado});
		}
	}

	private void configurarBotones() {
		botonAgregar.addActionListener(e -> agregar());
		botonEditar.addActionListener(e -> editar());
		botonEliminar.addActionListener(e -> eliminar());
		botonDisponible.addActionListener(e -> cambiarDisponible());
		botonGuardar.addActionListener(e -> guardarCambios());
		botonCancelar.addActionListener(e -> intentarSalir()); // Cancelar hace lo mismo que la X
	}

	//impide cerrar por la X si hay cambios sin guardar
	private void configurarCierreSeguro() {
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				intentarSalir();
			}
		});
	}
	//compara el borrador con los originales para saber si de verdad hay algo distinto
	private boolean hayCambiosPendientes() {
		if (originalesUtensilios.size() != control.verListaUtensilios().size()) {
			return true; //se eliminó alguno
		}
		for (int i = 0; i < borradorUtensilios.size(); i++) {
			Utensilio original = originalesUtensilios.get(i);
			Utensilio copia = borradorUtensilios.get(i);
			if (original == null) {
				return true; //hay uno nuevo
			}
			if (!copia.getNombre().equals(original.getNombre())) {
				return true;
			}
			if (!copia.getDisponible().equals(original.getDisponible())) {
				return true;
			}
		}
		return false;
	}
	//no deja salir en silencio si hay edición pendiente
	private void intentarSalir() {
		if (!hayCambiosPendientes()) {
			dispose();
			return;
		}
		boolean descartarYSalir = Mensajes.confirmar(
				this,
				"Tienes cambios en utensilios sin guardar.\n"
				+ "¿Deseas descartar los cambios y salir?"
		);
		if (descartarYSalir) {
			cargarBorradorDesdeControl();
			actualizarLista();
			dispose();
		}
	}

	//aplica el borrador al control de una sola vez al pulsar Guardar
	private void guardarCambios() {
		if (control == null) {
			return;
		}
		List<String> errores = new ArrayList<>(); //se juntan los errores para mostrarlos todos al final
		List<Utensilio> actuales = new ArrayList<>(control.verListaUtensilios());

		//1. elimina los que ya no están en el borrador, se compara por objeto y no por nombre
		for (Utensilio act : actuales) {
			if (!originalesUtensilios.contains(act)) {
				try {
					control.eliminarUtensilio(control.verListaUtensilios().indexOf(act));
				} catch (Exception e) {
					errores.add(act.getNombre() + ": " + e.getMessage());
				}
			}
		}

		//2. aplica nombre y disponibilidad a los que ya existían
		//los nombres se cambian en dos pasadas para que un intercambio de nombres no choque con uno que aún no se liberó
		List<String> nombresViejos = new ArrayList<>();
		for (int i = 0; i < borradorUtensilios.size(); i++) {
			Utensilio original = originalesUtensilios.get(i);
			nombresViejos.add(original != null ? original.getNombre() : null);
			if (original != null && !borradorUtensilios.get(i).getNombre().equals(original.getNombre())) {
				try {
					control.editUtensilio(control.verListaUtensilios().indexOf(original), "~temp" + i);
				} catch (Exception e) {
					errores.add(original.getNombre() + ": " + e.getMessage());
				}
			}
		}
		for (int i = 0; i < borradorUtensilios.size(); i++) {
			Utensilio original = originalesUtensilios.get(i);
			Utensilio copia = borradorUtensilios.get(i);
			if (original != null) {
				try {
					if (!copia.getNombre().equals(nombresViejos.get(i))) {
						try {
							control.editUtensilio(control.verListaUtensilios().indexOf(original), copia.getNombre());
						} catch (Exception e) {
							//si el nombre final falla, se devuelve el nombre que tenía para no dejar el temporal
							control.editUtensilio(control.verListaUtensilios().indexOf(original), nombresViejos.get(i));
							throw e;
						}
					}
					if (!copia.getDisponible().equals(original.getDisponible())) {
						control.marcarDisponibleUtensilio(control.verListaUtensilios().indexOf(original));
					}
				} catch (Exception e) {
					errores.add(copia.getNombre() + ": " + e.getMessage());
				}
			}
		}

		//3. agrega los nuevos al final, para que no choquen con un nombre que se acaba de cambiar
		for (int i = 0; i < borradorUtensilios.size(); i++) {
			if (originalesUtensilios.get(i) == null) {
				Utensilio copia = borradorUtensilios.get(i);
				try {
					control.addUtensilio(copia.getNombre());
					if (!copia.getDisponible()) { //los nuevos se crean disponibles, si se marcó que no, se cambia
						control.marcarDisponibleUtensilio(buscarPosicionUtensilio(copia.getNombre()));
					}
				} catch (Exception e) {
					errores.add(copia.getNombre() + ": " + e.getMessage());
				}
			}
		}

		cargarBorradorDesdeControl();
		actualizarLista();
		control.guardar();
		if (errores.isEmpty()) {
			Mensajes.info(this, "Utensilios guardados correctamente.");
			dispose();
		} else {
			Mensajes.error(this, "Algunos cambios no se pudieron guardar:\n" + String.join("\n", errores));
		}
	}

	//busca la posición de un utensilio en el control por su nombre
	private int buscarPosicionUtensilio(String nombre) {
		List<Utensilio> lista = control.verListaUtensilios();
		for (int i = 0; i < lista.size(); i++) {
			if (lista.get(i).getNombre().equalsIgnoreCase(nombre)) {
				return i;
			}
		}
		return -1;
	}

	//edita sobre el borrador en memoria sin guardar aún en el control
	private void editar() {
		if (borradorUtensilios == null) {
			return;
		}

		List<Integer> marcadas = obtenerFilasMarcadas();
		if (marcadas.size() != 1) {
			JOptionPane.showMessageDialog(this, "Seleccione un Utensilio de la Lista", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		int pos = marcadas.get(0);
		String limpio;
		while (true) { //si el nombre no sirve, se vuelve a pedir hasta que sea válido o el usuario cancele
			String nombre = JOptionPane.showInputDialog(this, "Escriba el nuevo nombre del utensilio", "Editar Utensilio", JOptionPane.PLAIN_MESSAGE);
			if (nombre == null) {
				return;
			}
			limpio = nombre.trim();
			if (limpio.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Nombre no valido", "Error", JOptionPane.ERROR_MESSAGE);
				continue;
			}
			boolean repetido = false;
			for (int i = 0; i < borradorUtensilios.size(); i++) {
				if (i != pos && borradorUtensilios.get(i).getNombre().trim().equalsIgnoreCase(limpio)) {
					repetido = true;
				}
			}
			if (repetido) {
				JOptionPane.showMessageDialog(this, "El utensilio ya existe", "Error", JOptionPane.ERROR_MESSAGE);
				continue;
			}
			break;
		}
		borradorUtensilios.get(pos).setNombre(limpio);
		cambiosPendientes = true;
		ordenarBorrador();
		actualizarLista();
	}

	//elimina del borrador en memoria sin guardar aún en el control
	private void eliminar() {
		if (borradorUtensilios == null) {
			return;
		}

		List<Integer> marcadas = obtenerFilasMarcadas();
		if (marcadas.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Seleccione un Utensilio de la Lista", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		for (int pos : marcadas) {
			Utensilio original = originalesUtensilios.get(pos);
			if (original != null && control.verificarItemUsado(original, 2)) { //se avisa al momento, como pide el caso de uso
				Mensajes.error(this, "No se puede eliminar el utensilio " + borradorUtensilios.get(pos).getNombre() + " porque se está usando en una receta.");
				return;
			}
		}
		String mensaje;
		if (marcadas.size() == 1) {
			mensaje = "¿Desea eliminar " + borradorUtensilios.get(marcadas.get(0)).getNombre() + "?";
		} else {
			mensaje = "¿Desea eliminar " + marcadas.size() + " utensilios?";
		}
		if (!Mensajes.confirmar(this, mensaje)) { //el caso de uso pide confirmar
			return;
		}
		for (int i = marcadas.size() - 1; i >= 0; i--) { //de la última a la primera para que las posiciones no se muevan
			borradorUtensilios.remove(marcadas.get(i).intValue());
			originalesUtensilios.remove(marcadas.get(i).intValue()); //se quita también su original para que las posiciones sigan iguales
		}
		cambiosPendientes = true;
		actualizarLista();
	}

	//cambia disponibilidad en el borrador sin guardar aún en el control
	private void cambiarDisponible() {
		if (borradorUtensilios == null) {
			return;
		}

		List<Integer> marcadas = obtenerFilasMarcadas();
		if (marcadas.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Seleccione un Utensilio de la Lista", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		for (int pos : marcadas) {
			borradorUtensilios.get(pos).setDisponible();
		}
		cambiosPendientes = true;
		actualizarLista();
		for (int pos : marcadas) { //se vuelven a marcar para poder seguir trabajando con las mismas filas
			modeloTabla.setValueAt(true, pos, 0);
		}
	}

	//agrega al borrador en memoria sin guardar aún en el control
	private void agregar() {
		if (borradorUtensilios == null) {
			return;
		}
		String limpio;
		while (true) { //si el nombre no sirve, se vuelve a pedir hasta que sea válido o el usuario cancele
			String nombre = JOptionPane.showInputDialog(this, "Escriba el nombre del Utensilio", "Agregar Utensilio", JOptionPane.PLAIN_MESSAGE);
			if (nombre == null) {
				return;
			}
			limpio = nombre.trim();
			if (limpio.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Nombre no valido", "Error", JOptionPane.ERROR_MESSAGE);
				continue;
			}
			boolean repetido = false;
			for (Utensilio u : borradorUtensilios) {
				if (u.getNombre() != null && u.getNombre().trim().equalsIgnoreCase(limpio)) {
					repetido = true;
				}
			}
			if (repetido) {
				JOptionPane.showMessageDialog(this, "El utensilio ya existe", "Error", JOptionPane.ERROR_MESSAGE);
				continue;
			}
			break;
		}
		Utensilio nuevo = new Utensilio(limpio);
		if (!Mensajes.confirmar(this, "¿El utensilio está disponible en la cocina?")) { //el caso de uso pide marcarlo al agregarlo
			nuevo.setDisponible(); //se crea disponible, así que se cambia a no disponible
		}
		borradorUtensilios.add(nuevo);
		originalesUtensilios.add(null); //null indica que es nuevo y aún no existe en el control
		cambiosPendientes = true;
		ordenarBorrador();
		actualizarLista();
	}

	// Tabla con una cajita al inicio de cada fila, igual que en la ventana de recetas
	private JPanel crearPanelTabla() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setBackground(BLANCO);
		panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

		// Ninguna celda se edita de forma directa: las cajitas se marcan con el click del MouseAdapter
		modeloTabla = new DefaultTableModel(new Object[] {"", "Utensilio", "Disponibilidad"}, 0) {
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
		// cada vez que se marca o desmarca una cajita se revisa qué botones quedan disponibles
		modeloTabla.addTableModelListener(e -> actualizarBotones());

		// las filas marcadas se pintan de amarillo, las demás de blanco
		tablaUtensilios = new JTable(modeloTabla) {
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
		tablaUtensilios.setRowSelectionAllowed(false); // la selección la llevan las cajitas
		tablaUtensilios.setRowHeight(26);
		tablaUtensilios.setFont(new Font("Arial", Font.PLAIN, 15));
		tablaUtensilios.getColumnModel().getColumn(0).setMinWidth(40);
		tablaUtensilios.getColumnModel().getColumn(0).setMaxWidth(40);

		tablaUtensilios.getTableHeader().setFont(new Font("Arial", Font.BOLD, 15));
		tablaUtensilios.getTableHeader().setBackground(ROJO);
		tablaUtensilios.getTableHeader().setForeground(BLANCO);
		tablaUtensilios.getTableHeader().setOpaque(true);
		tablaUtensilios.getTableHeader().setReorderingAllowed(false); // la columna de la cajita no se mueve

		// la cajita del encabezado: aparece marcada cuando todas las filas están marcadas
		chkTodas = new JCheckBox();
		chkTodas.setHorizontalAlignment(SwingConstants.CENTER);
		chkTodas.setOpaque(true);
		chkTodas.setBackground(ROJO);
		tablaUtensilios.getColumnModel().getColumn(0).setHeaderRenderer((tabla, valor, seleccionada, foco, fila, columna) -> {
			chkTodas.setSelected(todasMarcadas());
			return chkTodas;
		});

		// un click en el encabezado de la primera columna marca o desmarca todas
		tablaUtensilios.getTableHeader().addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int columna = tablaUtensilios.getTableHeader().columnAtPoint(e.getPoint());
				if (columna == 0) {
					marcarTodas(!todasMarcadas());
				}
			}
		});

		// un click en cualquier parte de la fila, incluida la cajita, marca o desmarca esa fila
		tablaUtensilios.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				int fila = tablaUtensilios.rowAtPoint(e.getPoint());
				if (fila >= 0) {
					boolean marcada = Boolean.TRUE.equals(modeloTabla.getValueAt(fila, 0));
					modeloTabla.setValueAt(!marcada, fila, 0);
				}
			}
		});

		JScrollPane scroll = new JScrollPane(tablaUtensilios);
		scroll.getViewport().setBackground(BLANCO);
		panel.add(scroll, BorderLayout.CENTER);
		return panel;
	}

	// Devuelve las posiciones de todas las filas que tienen la cajita marcada, de menor a mayor
	private List<Integer> obtenerFilasMarcadas() {
		List<Integer> marcadas = new ArrayList<>();
		for (int fila = 0; fila < modeloTabla.getRowCount(); fila++) {
			if (Boolean.TRUE.equals(modeloTabla.getValueAt(fila, 0))) {
				marcadas.add(fila);
			}
		}
		return marcadas;
	}

	// Es verdadero solo si hay filas y todas están marcadas
	private boolean todasMarcadas() {
		int total = modeloTabla.getRowCount();
		return total > 0 && obtenerFilasMarcadas().size() == total;
	}

	// Marca o desmarca la cajita de todas las filas
	private void marcarTodas(boolean marcar) {
		for (int fila = 0; fila < modeloTabla.getRowCount(); fila++) {
			modeloTabla.setValueAt(marcar, fila, 0);
		}
	}

	// Si hay varias filas marcadas, Editar se apaga porque solo funciona con una
	private void actualizarBotones() {
		if (tablaUtensilios == null || botonEditar == null) {
			return;
		}
		boolean variasMarcadas = obtenerFilasMarcadas().size() > 1;
		cambiarEstado(botonEditar, !variasMarcadas);
		tablaUtensilios.getTableHeader().repaint(); // para que la cajita del encabezado se actualice
		tablaUtensilios.repaint(); // para que se repinte toda la fila y no solo la cajita que cambió
	}

	private void cambiarEstado(JButton boton, boolean disponible) {
		boton.setEnabled(disponible);
		boton.setBackground(disponible ? AMARILLO : AMARILLO_APAGADO);
		boton.setForeground(disponible ? OSCURO : GRIS_TEXTO);
	}
}