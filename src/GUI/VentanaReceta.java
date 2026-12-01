package GUI;

import Control.Control;
import Logica.Dificultad;
import Logica.Etiqueta;
import Logica.Ingrediente;
import Logica.Linea;
import Logica.Receta;
import Logica.Utensilio;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

//Ventana modal para ver, agregar y editar una receta
public class VentanaReceta extends JDialog {

	private static final long serialVersionUID = 1L;

	private static final Color ROJO = new Color(218, 41, 28);
	private static final Color AMARILLO = new Color(255, 199, 44);
	private static final Color OSCURO = new Color(39, 37, 31);

	private PanelFotos panelFotos;
	private PanelEtiquetas panelEtiquetas;

	private JTextField txtNombre;
	private JComboBox<Dificultad> cmbDificultad;
	private JTextField txtTiempo;
	private JTextField txtPorciones;

	private JTable tablaIngredientes;
	private DefaultTableModel modeloIngredientes;

	private JTable tablaUtensilios;
	private DefaultTableModel modeloUtensilios;
	private TableRowSorter<DefaultTableModel> filtroIngredientes; //para ocultar los no marcados en modo Ver
	private TableRowSorter<DefaultTableModel> filtroUtensilios; //para ocultar los no marcados en modo Ver

	private JTextArea txtProcedimiento;

	private JButton btnEditar;
	private JButton btnGuardar;
	private JButton btnCancelar;
	private JButton btnAgregarIngrediente;
	private JButton btnAgregarUtensilio;
	private JButton btnVolver;

	private Control control;
	private Receta receta;
	private Modo modo;
	private List<Linea> lineas;

	//Variables para rastrear si hay cambios sin guardar en el borrador
	private boolean cambiosMarcados;
	private String estadoInicialSnapshot;

	//Constructor principal con ventana dueña (owner) para modalidad
	public VentanaReceta(Window owner, Control control, Receta receta, Modo modo) {
		super(owner, "Recetas del Tío Cannelón (RECETA)", ModalityType.APPLICATION_MODAL);
		this.control = control;
		this.receta = receta;
		this.modo = modo;

		lineas = new ArrayList<>();

		setTitle("Recetas del Tío Cannelón (RECETA)");
		setSize(1200, 680);
		//bloquea el cierre directo con la X para validar cambios pendientes
		setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
		setLocationRelativeTo(owner);

		hacerInterfaz();
		cargarIngredientes();
		cargarUtensilios();
		if (modo != Modo.AGREGAR && receta != null) {
			cargarDatosReceta();
			panelFotos.cargarFotos(receta.getFotos());
		}
		configurarModo();

		//activa la detección de cambios, el punto limpio inicial y el cierre seguro
		configurarListenersDeCambios();
		marcarEstadoLimpio();
		configurarCierreSeguro();
	}

	//Constructor de respaldo por si alguna llamada no pasa owner
	public VentanaReceta(Control control, Receta receta, Modo modo) {
		this((Window) null, control, receta, modo);
	}

	private void hacerInterfaz() {
		JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		//se crea sin control para que las fotos queden en borrador hasta Guardar
		panelFotos = new PanelFotos();

		JPanel panelContenido = new JPanel(new GridLayout(1, 3, 10, 10));
		JPanel panelIzquierdo = new JPanel();
		panelIzquierdo.setLayout(new BoxLayout(panelIzquierdo, BoxLayout.Y_AXIS));

		JPanel panelInformacion = new JPanel(new GridLayout(4, 2, 5, 8));
		panelInformacion.setBorder(crearBordeTitulo("Información General"));

		txtNombre = new JTextField();
		txtTiempo = new JTextField();
		txtPorciones = new JTextField();
		cmbDificultad = new JComboBox<>(Dificultad.values());
		cmbDificultad.setSelectedIndex(-1);

		panelInformacion.add(new JLabel("*Nombre: "));
		panelInformacion.add(txtNombre);
		panelInformacion.add(new JLabel("Tiempo (horas): ")); //se indica la unidad porque se guarda en horas
		panelInformacion.add(txtTiempo);
		panelInformacion.add(new JLabel("*Dificultad: "));
		panelInformacion.add(cmbDificultad);
		panelInformacion.add(new JLabel("Porciones: "));
		panelInformacion.add(txtPorciones);
		panelIzquierdo.add(panelInformacion);

		JPanel panelIngredientes = new JPanel(new BorderLayout(5, 5));
		panelIngredientes.setBorder(crearBordeTitulo("Ingredientes"));

		modeloIngredientes = new DefaultTableModel(new Object[] {"Seleccionar", "Ingrediente", "Cantidad"}, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public Class<?> getColumnClass(int columna) {
				if (columna == 0) {
					return Boolean.class;
				}
				return String.class;
			}

			@Override
			public boolean isCellEditable(int fila, int columna) {
				if (columna == 0) {
					return true;
				}
				if (columna == 2) {
					return Boolean.TRUE.equals(getValueAt(fila, 0));
				}
				return false;
			}
		};
		tablaIngredientes = new JTable(modeloIngredientes);
		//la celda de cantidad se confirma sola al perder el foco, sin necesidad de dar Enter
		tablaIngredientes.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
		filtroIngredientes = new TableRowSorter<>(modeloIngredientes); //permite ocultar filas sin borrarlas
		for (int i = 0; i < modeloIngredientes.getColumnCount(); i++) {
			filtroIngredientes.setSortable(i, false); //para que no se reordene al hacer clic en el encabezado
		}
		tablaIngredientes.setRowSorter(filtroIngredientes);
		modeloIngredientes.addTableModelListener(e -> {
			if (e.getType() == TableModelEvent.UPDATE && e.getColumn() == 0) {
				int fila = e.getFirstRow();
				boolean seleccionado = Boolean.TRUE.equals(modeloIngredientes.getValueAt(fila, 0));
				if (!seleccionado) {
					modeloIngredientes.setValueAt("", fila, 2);
				}
			}
		});
		tablaIngredientes.setRowHeight(22);
		JScrollPane scrollIngredientes = new JScrollPane(tablaIngredientes);
		scrollIngredientes.setPreferredSize(new Dimension(450, 130));

		panelIngredientes.add(scrollIngredientes, BorderLayout.CENTER);

		JPanel botonesIngredientes = new JPanel();
		btnAgregarIngrediente = new JButton("Nuevo Ingrediente");
		botonesIngredientes.add(btnAgregarIngrediente);
		panelIngredientes.add(botonesIngredientes, BorderLayout.SOUTH);
		btnAgregarIngrediente.addActionListener(e -> {
			List<Ingrediente> antes = new ArrayList<>(control.verListaIngredientes()); //se guarda cuáles había para encontrar el nuevo
			VentanaNuevoIngrediente ventana = new VentanaNuevoIngrediente(this, control);
			ventana.setVisible(true);
			//solo se inserta la fila nueva en su lugar alfabético
			//así no se pierden los ingredientes y cantidades que ya estaban marcados
			for (Ingrediente ingrediente : control.verListaIngredientes()) {
				if (!antes.contains(ingrediente)) {
					modeloIngredientes.insertRow(control.verListaIngredientes().indexOf(ingrediente),
							new Object[] {false, ingrediente.getNombre(), ""});
					cambiosMarcados = true;
				}
			}
		});

		panelIzquierdo.add(panelIngredientes);

		JPanel panelUtensilios = new JPanel(new BorderLayout(5, 5));
		panelUtensilios.setBorder(crearBordeTitulo("Utensilios"));
		//columna 0: casilla de selección, columna 1: nombre (igual que en la tabla de ingredientes)
		modeloUtensilios = new DefaultTableModel(
				new Object[] {"Seleccionar", "Utensilio"}, 0
		) {
			private static final long serialVersionUID = 1L;

			@Override
			public Class<?> getColumnClass(int columna) {
				return columna == 0 ? Boolean.class : String.class;
			}

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return columna == 0;
			}
		};
		tablaUtensilios = new JTable(modeloUtensilios);
		filtroUtensilios = new TableRowSorter<>(modeloUtensilios); //permite ocultar filas sin borrarlas
		for (int i = 0; i < modeloUtensilios.getColumnCount(); i++) {
			filtroUtensilios.setSortable(i, false); //para que no se reordene al hacer clic en el encabezado
		}
		tablaUtensilios.setRowSorter(filtroUtensilios);
		tablaUtensilios.setRowHeight(22);
		JScrollPane scrollUtensilios = new JScrollPane(tablaUtensilios);
		scrollUtensilios.setPreferredSize(new Dimension(450, 130));

		panelUtensilios.add(scrollUtensilios, BorderLayout.CENTER);
		JPanel botonesUtensilios = new JPanel();
		btnAgregarUtensilio = new JButton("Agregar un nuevo utensilio");
		botonesUtensilios.add(btnAgregarUtensilio);
		panelUtensilios.add(botonesUtensilios, BorderLayout.SOUTH);

		btnAgregarUtensilio.addActionListener(e -> {
			List<Utensilio> antes = new ArrayList<>(control.verListaUtensilios()); //se guarda cuáles había para encontrar el nuevo
			VentanaNuevoUtensilio ventana = new VentanaNuevoUtensilio(this, control);
			ventana.setVisible(true);
			//el nuevo ya no es el último porque la lista está ordenada, se busca y se inserta en su lugar
			for (Utensilio utensilio : control.verListaUtensilios()) {
				if (!antes.contains(utensilio)) {
					modeloUtensilios.insertRow(control.verListaUtensilios().indexOf(utensilio),
							new Object[] {false, utensilio.getNombre()});
					cambiosMarcados = true;
				}
			}
		});
		panelIzquierdo.add(panelUtensilios);

		JPanel panelCentral = new JPanel();
		panelCentral.setLayout(new BoxLayout(panelCentral, BoxLayout.Y_AXIS));

		//se crea sin control para que las etiquetas queden en borrador hasta Guardar
		panelEtiquetas = new PanelEtiquetas();
		panelEtiquetas.setPreferredSize(new Dimension(350, 120));
		panelCentral.add(panelEtiquetas);

		JPanel panelProcedimiento = new JPanel(new BorderLayout());
		panelProcedimiento.setBorder(crearBordeTitulo("Procedimiento"));
		txtProcedimiento = new JTextArea();
		txtProcedimiento.setLineWrap(true);
		txtProcedimiento.setWrapStyleWord(true);
		panelProcedimiento.add(new JScrollPane(txtProcedimiento), BorderLayout.CENTER);

		panelProcedimiento.setPreferredSize(new Dimension(350, 450));
		panelCentral.add(panelProcedimiento);

		JPanel panelDerecho = new JPanel(new BorderLayout());
		panelDerecho.add(panelFotos, BorderLayout.CENTER);

		panelContenido.add(panelIzquierdo);
		panelContenido.add(panelCentral);
		panelContenido.add(panelDerecho);

		panelPrincipal.add(panelContenido, BorderLayout.CENTER);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
		panelBotones.setBackground(ROJO);
		btnEditar = new JButton("Editar");
		btnGuardar = new JButton("Guardar");
		btnCancelar = new JButton("Cancelar");
		btnVolver = new JButton("Volver");
		estilizarBoton(btnEditar);
		estilizarBoton(btnGuardar);
		estilizarBoton(btnCancelar);
		estilizarBoton(btnVolver);
		panelBotones.add(btnEditar);
		panelBotones.add(btnGuardar);
		panelBotones.add(btnCancelar);
		panelBotones.add(btnVolver);

		btnEditar.addActionListener(e -> {
			modo = Modo.EDITAR;
			configurarModo();
			marcarEstadoLimpio(); //toma el estado actual como base al entrar a EDITAR
		});
		
		btnVolver.addActionListener(e-> dispose());
		btnGuardar.addActionListener(e -> guardarReceta());

		//Cancelar hace lo mismo que la X de la ventana
		btnCancelar.addActionListener(e -> intentarSalir());

		add(panelPrincipal, BorderLayout.CENTER);
		add(panelBotones, BorderLayout.SOUTH);
	}

	private TitledBorder crearBordeTitulo(String titulo) {
		TitledBorder borde = BorderFactory.createTitledBorder(titulo);
		borde.setTitleColor(ROJO);
		borde.setTitleFont(new Font("Arial", Font.BOLD, 14));
		return borde;
	}

	private void estilizarBoton(JButton boton) {
		boton.setFont(new Font("Arial", Font.BOLD, 16));
		boton.setPreferredSize(new Dimension(120, 38));
		boton.setBackground(AMARILLO);
		boton.setForeground(OSCURO);
		boton.setOpaque(true);
		boton.setContentAreaFilled(true);
		boton.setBorderPainted(false);
		boton.setFocusPainted(false);
	}

	//Bloqueo de salida al pulsar la X si hay cambios sin guardar
	private void configurarCierreSeguro() {
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				intentarSalir();
			}
		});
	}

	//Verifica cambios antes de permitir cerrar la ventana
	private void intentarSalir() {
		if (modo == Modo.VER || !hayCambiosPendientes()) {
			dispose();
			return;
		}

		boolean salirDescartando = Mensajes.confirmar(
				this,
				"Estás editando y tienes cambios sin guardar.\n"
				+ "¿Deseas descartar los cambios y salir de todos modos?"
		);
		if (salirDescartando) {
			if (modo == Modo.EDITAR && receta != null) {
				restaurarDatosOriginales();
			}
			dispose();
		}
	}

	//Restaura campos, tablas, etiquetas y fotos al estado original de la receta
	private void restaurarDatosOriginales() {
		cargarIngredientes();
		cargarUtensilios();
		if (receta != null) {
			cargarDatosReceta();
			panelFotos.cargarFotos(receta.getFotos());
		}
	}

	//Escucha modificaciones en campos de texto, combo y tablas
	private void configurarListenersDeCambios() {
		DocumentListener docListener = new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				cambiosMarcados = true;
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				cambiosMarcados = true;
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				cambiosMarcados = true;
			}
		};

		txtNombre.getDocument().addDocumentListener(docListener);
		txtTiempo.getDocument().addDocumentListener(docListener);
		txtPorciones.getDocument().addDocumentListener(docListener);
		txtProcedimiento.getDocument().addDocumentListener(docListener);
		cmbDificultad.addActionListener(e -> cambiosMarcados = true);
		modeloIngredientes.addTableModelListener(e -> cambiosMarcados = true);
		modeloUtensilios.addTableModelListener(e -> cambiosMarcados = true);
	}

	//Marca el estado actual como sin cambios pendientes
	private void marcarEstadoLimpio() {
		this.cambiosMarcados = false;
		this.estadoInicialSnapshot = construirSnapshotEstado();
	}

	//Determina si el usuario modificó algo respecto al estado limpio
	private boolean hayCambiosPendientes() {
		if (modo == Modo.VER) {
			return false;
		}
		return !Objects.equals(estadoInicialSnapshot, construirSnapshotEstado());
	}

	//Construye una representación del estado actual para detectar cambios
	private String construirSnapshotEstado() {
		StringBuilder sb = new StringBuilder();
		sb.append("nombre=").append(txtNombre.getText()).append("|");
		sb.append("tiempo=").append(txtTiempo.getText()).append("|");
		sb.append("porciones=").append(txtPorciones.getText()).append("|");
		sb.append("dificultad=").append(cmbDificultad.getSelectedItem()).append("|");
		sb.append("proc=").append(txtProcedimiento.getText()).append("|");
		sb.append("fotos=");
		for (Image foto : panelFotos.getFotos()) {
			sb.append(System.identityHashCode(foto)).append(",");
		}
		sb.append("|");
		sb.append("tags=");
		for (Etiqueta et : panelEtiquetas.getEtiquetas()) {
			sb.append(et.getTag()).append(",");
		}
		sb.append("|ing=");
		for (int i = 0; i < modeloIngredientes.getRowCount(); i++) {
			sb.append(modeloIngredientes.getValueAt(i, 0)).append(":")
			  .append(modeloIngredientes.getValueAt(i, 2)).append(";");
		}
		sb.append("|ut=");
		for (int i = 0; i < modeloUtensilios.getRowCount(); i++) {
			sb.append(modeloUtensilios.getValueAt(i, 0)).append(";");
		}
		return sb.toString();
	}

	private void cargarIngredientes() {
		modeloIngredientes.setRowCount(0);
		List<Ingrediente> ingredientes = control.verListaIngredientes();
		for (Ingrediente ingrediente : ingredientes) {
			modeloIngredientes.addRow(new Object[] {
					false, ingrediente.getNombre(), ""
			});
		}
	}

	private void cargarUtensilios() {
		modeloUtensilios.setRowCount(0);
		List<Utensilio> utensilios = control.verListaUtensilios();
		for (Utensilio utensilio : utensilios) {
			modeloUtensilios.addRow(new Object[] {
					false, utensilio.getNombre()
			});
		}
	}

	private void obtenerListasSeleccionadas(List<String> errores) {
		lineas.clear();
		for (int i = 0; i < modeloIngredientes.getRowCount(); i++) {
			boolean seleccionado = Boolean.TRUE.equals(modeloIngredientes.getValueAt(i, 0));
			if (seleccionado) {
				String nombreIngrediente = modeloIngredientes.getValueAt(i, 1).toString();
				String cantidad = modeloIngredientes.getValueAt(i, 2).toString().trim();
				if (cantidad.isEmpty()) {
					errores.add("Debe indicar la cantidad de: " + nombreIngrediente + ".");
					continue;
				}
				for (Ingrediente ingrediente : control.verListaIngredientes()) {
					if (ingrediente.getNombre().equalsIgnoreCase(nombreIngrediente)) {
						lineas.add(new Linea(cantidad, ingrediente));
						break;
					}
				}
			}
		}
		if (lineas.isEmpty()) {
			errores.add("Debe seleccionar al menos un ingrediente.");
		}
	}

	private void guardarReceta() {
		List<String> errores = new ArrayList<>();
		String nombre = txtNombre.getText().trim();
		String procedimiento = txtProcedimiento.getText().trim();

		if (nombre.isEmpty()) {
			errores.add("La receta debe tener algún nombre.");
		}
		if (procedimiento.isEmpty()) {
			errores.add("No está el procedimiento.");
		}
		Dificultad dificultad = (Dificultad) cmbDificultad.getSelectedItem();

		if (dificultad == null) {
			errores.add("Debe seleccionar un nivel de dificultad.");
		}
		Double tiempo = null; //se valida aquí para dar un mensaje claro en vez del error de Java
		String textoTiempo = txtTiempo.getText().trim().replace(",", "."); //acepta coma o punto decimal
		if (!textoTiempo.isEmpty()) {
			try {
				tiempo = Double.valueOf(textoTiempo);
		        if (tiempo.isNaN() || tiempo.isInfinite() || tiempo <= 0) {
					errores.add("El tiempo debe ser mayor que 0.");
				}
			} catch (NumberFormatException e) {
				errores.add("El tiempo debe ser un número en horas (ejemplo: 1.5).");
			}
		}
		Integer porciones = null; //igual que el tiempo, puede quedar en blanco
		String textoPorciones = txtPorciones.getText().trim();
		if (!textoPorciones.isEmpty()) {
			try {
				porciones = Integer.valueOf(textoPorciones);
				if (porciones <= 0) {
					errores.add("Las porciones deben ser mayores que 0.");
				}
			} catch (NumberFormatException e) {
				errores.add("Las porciones deben ser un número entero.");
			}
		}
		obtenerListasSeleccionadas(errores);

		if (!errores.isEmpty()) {
			Mensajes.error(this, String.join("\n", errores));
			return;
		}
		try {

			List<Utensilio> utensilios = new ArrayList<>();
			for (int i = 0; i < modeloUtensilios.getRowCount(); i++) {
				boolean seleccionado = Boolean.TRUE.equals(modeloUtensilios.getValueAt(i, 0));
				if (seleccionado) {
					String nombreUtensilio = modeloUtensilios.getValueAt(i, 1).toString();
					for (Utensilio utensilio : control.verListaUtensilios()) {
						if (utensilio.getNombre().equalsIgnoreCase(nombreUtensilio)) {
							utensilios.add(utensilio);
							break;
						}
					}
				}
			}
			List<Etiqueta> etiquetas = panelEtiquetas.getEtiquetas();
			List<Image> fotos = panelFotos.getFotos();

			if (modo == Modo.AGREGAR) {
				control.addReceta(nombre, tiempo, porciones, procedimiento,
						fotos, dificultad, utensilios, etiquetas, lineas);

			} else if (modo == Modo.EDITAR) {
				int posicion = control.verListaRecetas().indexOf(receta);

				if (posicion == -1) {
					Mensajes.error(this, "No se encontró la receta.");
					return;
				}

				control.editReceta(posicion, nombre, tiempo, porciones,
						procedimiento, fotos, dificultad, utensilios, etiquetas, lineas);
			}

			
			for (Etiqueta etiqueta : etiquetas) {
				if (etiqueta != null && etiqueta.getTag() != null) {
					control.addEtiqueta(etiqueta.getTag());
				}
			}

			marcarEstadoLimpio();
			control.guardar();
			Mensajes.info(this, "Receta guardada correctamente");
			dispose();

		} catch (Exception e) {
			Mensajes.error(this, e.getMessage());
		}
	}

	private void configurarModo() {
		boolean editar = modo != Modo.VER;

		txtNombre.setEditable(editar);
		txtTiempo.setEditable(editar);
		txtPorciones.setEditable(editar);
		cmbDificultad.setEnabled(editar);

		tablaIngredientes.setEnabled(editar);
		tablaUtensilios.setEnabled(editar);
		panelEtiquetas.setEditable(editar);
		txtProcedimiento.setEditable(editar);

		panelFotos.setEditable(editar);

		btnAgregarIngrediente.setEnabled(editar);
		btnAgregarUtensilio.setEnabled(editar);

		btnEditar.setVisible(modo == Modo.VER);
		btnVolver.setVisible(modo == Modo.VER);
		btnGuardar.setVisible(editar);
		btnCancelar.setVisible(editar);

		//en modo Ver solo se muestran los marcados, al editar se muestran todos para poder elegir
		if (editar) {
			filtroIngredientes.setRowFilter(null);
			filtroUtensilios.setRowFilter(null);
		} else {
			filtroIngredientes.setRowFilter(RowFilter.regexFilter("^true$", 0));
			filtroUtensilios.setRowFilter(RowFilter.regexFilter("^true$", 0));
		}
	}

	private void cargarDatosReceta() {
		txtNombre.setText(receta.getNombre());
		txtTiempo.setText(
				receta.getTiempo() != null
				? String.valueOf(receta.getTiempo())
				: "");
		txtPorciones.setText(
				receta.getPorciones() != null
				? String.valueOf(receta.getPorciones())
				: "");
		cmbDificultad.setSelectedItem(receta.getDificultad());
		txtProcedimiento.setText(receta.getProcedimiento());
		for (Linea linea : receta.getIngredientes()) {
			for (int i = 0; i < modeloIngredientes.getRowCount(); i++) {
				String nombreIngrediente = modeloIngredientes.getValueAt(i, 1).toString();
				if (nombreIngrediente.equalsIgnoreCase(linea.getIngrediente().getNombre())) {
					modeloIngredientes.setValueAt(true, i, 0);
					modeloIngredientes.setValueAt(linea.getCantidad(), i, 2);
					break;
				}
			}
		}
		panelEtiquetas.cargarEtiquetas(receta.getEtiquetas());

		for (Utensilio utensilio : receta.getUtensilios()) {
			for (int i = 0; i < modeloUtensilios.getRowCount(); i++) {
				String nombre = modeloUtensilios.getValueAt(i, 1).toString();
				if (nombre.equalsIgnoreCase(utensilio.getNombre())) {
					modeloUtensilios.setValueAt(true, i, 0);
					break;
				}
			}
		}
	}

	public enum Modo {
		VER, AGREGAR, EDITAR
	}

}