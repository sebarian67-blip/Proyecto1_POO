package GUI;

import Control.ControlRecetas;
import Logica.Dificultad;
import Logica.Etiqueta;
import Logica.Ingrediente;
import Logica.Linea;
import Logica.Receta;
import Logica.Utensilio;
import java.awt.BorderLayout;
import java.awt.ComponentOrientation;
// [NUEVO] Importaciones para ventana modal, control de cambios y cierre seguro
import java.awt.Dimension;
import java.awt.FlowLayout;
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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;

// [NUEVO] Se cambia de JFrame a JDialog para que sea ventana única/modal sobre la ventana anterior
public class VentanaReceta extends JDialog {

	private static final long serialVersionUID = 1L;

	private PanelFotos panelFotos;
	private PanelEtiquetas panelEtiquetas;

	private JTextField txtNombre;
	private JComboBox<Dificultad> cmbDificultad;
	private JTextField txtTiempo;
	private JTextField txtPorciones;

	private JTable tablaIngredientes;
	private DefaultTableModel modeloIngredientes;

	private JTable tablautensilios;
	private DefaultTableModel modeloUtensilios;

	private JTextArea txtProcedimiento;

	private JButton btnEditar;
	private JButton btnGuardar;
	private JButton btnCancelar;
	private JButton btnVolver;
	private JButton btnAgregarIngrediente;
	private JButton btnAgregarUtensilio;

	private ControlRecetas control;
	private Receta receta;
	private Receta copiaTemporal;
	private Modo modo;
	private JButton btnAgregarFoto;
	private List<Linea> lineas;

	// [NUEVO] Variables para rastrear si hay cambios sin guardar en el borrador
	private boolean cambiosMarcados;
	private String estadoInicialSnapshot;

	// [NUEVO] Constructor principal con ventana dueña (owner) para modalidad
	public VentanaReceta(Window owner, ControlRecetas control, Receta receta, Modo modo) {
		super(owner, "Receta", ModalityType.APPLICATION_MODAL);
		this.control = control;
		this.receta = receta;
		this.modo = modo;

		lineas = new ArrayList<>();

		setTitle("Receta");
		setSize(1200, 800);
		// [NUEVO] Bloquea el cierre directo con la X para validar cambios pendientes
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

		// [NUEVO] Activa detección de cambios, punto limpio inicial y cierre seguro
		configurarListenersDeCambios();
		marcarEstadoLimpio();
		configurarCierreSeguro();
	}

	// [NUEVO] Constructor de respaldo por si alguna llamada aún no pasa owner
	public VentanaReceta(ControlRecetas control, Receta receta, Modo modo) {
		this((Window) null, control, receta, modo);
	}

	private void hacerInterfaz() {
		JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// [NUEVO] Se instancia sin posicionReceta para no mutar ControlRecetas antes de Guardar
		panelFotos = new PanelFotos();

		JPanel panelContenido = new JPanel(new GridLayout(1, 3, 10, 10));
		JPanel panelIzquierdo = new JPanel();
		panelIzquierdo.setLayout(new BoxLayout(panelIzquierdo, BoxLayout.Y_AXIS));

		JPanel panelInformacion = new JPanel(new GridLayout(4, 2, 5, 8));
		panelInformacion.setBorder(BorderFactory.createTitledBorder("Información General"));

		txtNombre = new JTextField();
		txtTiempo = new JTextField();
		txtPorciones = new JTextField();
		cmbDificultad = new JComboBox<>(Dificultad.values());
		cmbDificultad.setSelectedIndex(-1);

		panelInformacion.add(new JLabel("*Nombre: "));
		panelInformacion.add(txtNombre);
		panelInformacion.add(new JLabel("Tiempo: "));
		panelInformacion.add(txtTiempo);
		panelInformacion.add(new JLabel("*Dificultad*: "));
		panelInformacion.add(cmbDificultad);
		panelInformacion.add(new JLabel("Porciones: "));
		panelInformacion.add(txtPorciones);
		panelIzquierdo.add(panelInformacion);

		JPanel panelIngredientes = new JPanel(new BorderLayout(5, 5));
		panelIngredientes.setBorder(BorderFactory.createTitledBorder("Ingredientes"));

		modeloIngredientes = new DefaultTableModel(new Object[] {"Seleccionar", "Ingrediente", "Cantidad"}, 0) {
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
			VentanaNuevoIngrediente ventana = new VentanaNuevoIngrediente(this, control);
			ventana.setVisible(true);
			cargarIngredientes();
			// [NUEVO] Conserva selección previa si se recargó la lista al crear ingrediente
			if (modo != Modo.AGREGAR && receta != null) {
				reaplicarSeleccionIngredientesActual();
			}
			cambiosMarcados = true;
		});

		panelIzquierdo.add(panelIngredientes);

		JPanel panelUtensilios = new JPanel(new BorderLayout(5, 5));
		panelUtensilios.setBorder(BorderFactory.createTitledBorder("Utensilios"));
		modeloUtensilios = new DefaultTableModel(
				new Object[] {"Utensilio", "Seleccionar"}, 0
		) {
			@Override
			public Class<?> getColumnClass(int columna) {
				return columna == 1 ? Boolean.class : String.class;
			}

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return columna == 1;
			}
		};
		tablautensilios = new JTable(modeloUtensilios);
		JScrollPane scrollUtensilios = new JScrollPane(tablautensilios);
		tablautensilios.setRowHeight(22);
		scrollUtensilios.setPreferredSize(new Dimension(450, 130));
		tablautensilios.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

		tablautensilios.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);

		panelUtensilios.add(scrollUtensilios, BorderLayout.CENTER);
		JPanel botonesUtensilios = new JPanel();
		btnAgregarUtensilio = new JButton("Agregar un nuevo utensilio");
		botonesUtensilios.add(btnAgregarUtensilio);
		panelUtensilios.add(botonesUtensilios, BorderLayout.SOUTH);

		btnAgregarUtensilio.addActionListener(e -> {
			int cantidadAntes = control.verListaUtensilios().size();
			VentantaNuevoUtensilio ventana = new VentantaNuevoUtensilio(this, control);
			ventana.setVisible(true);
			int cantidadDespues = control.verListaUtensilios().size();

			if (cantidadDespues > cantidadAntes) {
				List<Utensilio> utensilios = control.verListaUtensilios();
				Utensilio nuevo = utensilios.get(utensilios.size() - 1);
				modeloUtensilios.addRow(new Object[] {
						nuevo.getNombre(), false
				});
				cambiosMarcados = true; // [NUEVO]
			}
		});
		panelIzquierdo.add(panelUtensilios);

		JPanel panelCentral = new JPanel();
		panelCentral.setLayout(new BoxLayout(panelCentral, BoxLayout.Y_AXIS));

		// [NUEVO] Se instancia sin control directo para que las etiquetas queden en borrador hasta Guardar
		panelEtiquetas = new PanelEtiquetas();
		panelEtiquetas.setPreferredSize(new Dimension(350, 120));
		panelCentral.add(panelEtiquetas);

		JPanel panelProcedimiento = new JPanel(new BorderLayout());
		panelProcedimiento.setBorder(BorderFactory.createTitledBorder("Procedimiento"));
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

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		btnEditar = new JButton("Editar");
		btnGuardar = new JButton("Guardar");
		btnCancelar = new JButton("Cancelar");
		btnVolver = new JButton("Volver");
		panelBotones.add(btnEditar);
		panelBotones.add(btnGuardar);
		panelBotones.add(btnCancelar);
		panelBotones.add(btnVolver);
		panelPrincipal.add(panelBotones, BorderLayout.SOUTH);

		btnEditar.addActionListener(e -> {
			modo = Modo.EDITAR;
			configurarModo();
			marcarEstadoLimpio(); // [NUEVO] Toma el estado actual como base al entrar a EDITAR
		});
		btnGuardar.addActionListener(e -> guardarReceta());

		// [NUEVO] Cancelar ahora valida/descarta el borrador en vez de hacer dispose() directo
		btnCancelar.addActionListener(e -> cancelarEdicion());

		// [NUEVO] Volver valida si hay cambios pendientes antes de salir
		btnVolver.addActionListener(e -> salirDesdeVista());

		add(panelPrincipal);
	}

	// [NUEVO] Bloqueo de salida al pulsar la X si hay cambios sin guardar
	private void configurarCierreSeguro() {
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				intentarSalir();
			}
		});
	}

	// [NUEVO] Manejo del botón Volver
	private void salirDesdeVista() {
		if (modo == Modo.VER || !hayCambiosPendientes()) {
			dispose();
		} else {
			intentarSalir();
		}
	}

	// [NUEVO] Manejo explícito del botón Cancelar para descartar borrador
	private void cancelarEdicion() {
		if (!hayCambiosPendientes()) {
			if (modo == Modo.EDITAR && receta != null) {
				volverAModoLectura();
			} else {
				dispose();
			}
			return;
		}

		boolean descartar = Mensajes.confirmar(
				this,
				"Tienes cambios sin guardar. ¿Deseas descartar el borrador y cancelar?"
		);
		if (descartar) {
			if (modo == Modo.EDITAR && receta != null) {
				restaurarDatosOriginales();
				volverAModoLectura();
			} else {
				dispose();
			}
		}
	}

	// [NUEVO] Verifica cambios antes de permitir cerrar la ventana
	private void intentarSalir() {
		if (modo == Modo.VER || !hayCambiosPendientes()) {
			dispose();
			return;
		}

		boolean salirDescartando = Mensajes.confirmar(
				this,
				"Estás editando y tienes cambios sin guardar.\n"
				+ "Usa el botón 'Guardar' para conservarlos o 'Cancelar' para descartarlos.\n"
				+ "¿Deseas descartar los cambios y salir de todos modos?"
		);
		if (salirDescartando) {
			if (modo == Modo.EDITAR && receta != null) {
				restaurarDatosOriginales();
			}
			dispose();
		}
	}

	// [NUEVO] Regresa a modo VER limpiando el estado de edición
	private void volverAModoLectura() {
		modo = Modo.VER;
		configurarModo();
		marcarEstadoLimpio();
	}

	// [NUEVO] Restaura campos, tablas, etiquetas y fotos al estado original de la receta
	private void restaurarDatosOriginales() {
		cargarIngredientes();
		cargarUtensilios();
		if (receta != null) {
			cargarDatosReceta();
			panelFotos.cargarFotos(receta.getFotos());
		}
	}

	// [NUEVO] Reaplica ingredientes marcados tras recargar la tabla de ingredientes
	private void reaplicarSeleccionIngredientesActual() {
		if (receta == null || receta.getLineas() == null) {
			return;
		}
		for (Linea linea : receta.getLineas()) {
			for (int i = 0; i < modeloIngredientes.getRowCount(); i++) {
				String nombreIngrediente = modeloIngredientes.getValueAt(i, 1).toString();
				if (nombreIngrediente.equalsIgnoreCase(linea.getIngrediente().getNombre())) {
					modeloIngredientes.setValueAt(true, i, 0);
					modeloIngredientes.setValueAt(linea.getCantidad(), i, 2);
					break;
				}
			}
		}
	}

	// [NUEVO] Escucha modificaciones en campos de texto, combo y tablas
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

	// [NUEVO] Marca el estado actual como sin cambios pendientes
	private void marcarEstadoLimpio() {
		this.cambiosMarcados = false;
		this.estadoInicialSnapshot = construirSnapshotEstado();
	}

	// [NUEVO] Determina si el usuario modificó algo respecto al estado limpio
	private boolean hayCambiosPendientes() {
		if (modo == Modo.VER) {
			return false;
		}
		return cambiosMarcados || !Objects.equals(estadoInicialSnapshot, construirSnapshotEstado());
	}

	// [NUEVO] Construye una representación del estado actual para detectar cambios
	private String construirSnapshotEstado() {
		StringBuilder sb = new StringBuilder();
		sb.append("nombre=").append(txtNombre.getText()).append("|");
		sb.append("tiempo=").append(txtTiempo.getText()).append("|");
		sb.append("porciones=").append(txtPorciones.getText()).append("|");
		sb.append("dificultad=").append(cmbDificultad.getSelectedItem()).append("|");
		sb.append("proc=").append(txtProcedimiento.getText()).append("|");
		sb.append("fotos=").append(panelFotos.getFotos().size()).append("|");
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
			sb.append(modeloUtensilios.getValueAt(i, 1)).append(";");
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
					utensilio.getNombre(), false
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
		obtenerListasSeleccionadas(errores);

		if (!errores.isEmpty()) {
			// [NUEVO] Usa Mensajes.error en lugar de JOptionPane directo
			Mensajes.error(this, String.join("\n", errores));
			return;
		}
		try {
			Double tiempo = txtTiempo.getText().trim().isEmpty()
					? null : Double.valueOf(txtTiempo.getText().trim());
			Integer porciones = txtPorciones.getText().trim().isEmpty()
					? null : Integer.valueOf(txtPorciones.getText().trim());
			List<Utensilio> utensilios = new ArrayList<>();
			for (int i = 0; i < modeloUtensilios.getRowCount(); i++) {
				boolean seleccionado = Boolean.TRUE.equals(modeloUtensilios.getValueAt(i, 1));
				if (seleccionado) {
					String nombreUtensilio = modeloUtensilios.getValueAt(i, 0).toString();
					for (Utensilio utensilio : control.verListaUtensilios()) {
						if (utensilio.getNombre().equalsIgnoreCase(nombreUtensilio)) {
							utensilios.add(utensilio);
							break;
						}
					}
				}
			}
			List<Etiqueta> etiquetas = panelEtiquetas.getEtiquetas();

			// [NUEVO] Registra las etiquetas del borrador en ControlRecetas al momento de Guardar
			for (Etiqueta etiqueta : etiquetas) {
				if (etiqueta != null && etiqueta.getTag() != null) {
					control.addEtiqueta(etiqueta.getTag());
				}
			}

			List<Image> fotos = panelFotos.getFotos();

			if (modo == Modo.AGREGAR) {
				control.addReceta(nombre, tiempo, porciones, procedimiento,
						fotos, dificultad, utensilios, etiquetas, lineas);

			} else if (modo == Modo.EDITAR) {
				int posicion = control.verListaRecetas().indexOf(receta);

				if (posicion == -1) {
					Mensajes.error(this, "No se encontró la receta."); // [NUEVO]
					return;
				}

				control.editReceta(posicion, nombre, tiempo, porciones,
						procedimiento, fotos, dificultad, utensilios, etiquetas, lineas);
			}

			marcarEstadoLimpio(); // [NUEVO]
			Mensajes.info(this, "Receta guardada correctamente"); // [NUEVO]
			dispose();

		} catch (Exception e) {
			Mensajes.error(this, e.getMessage()); // [NUEVO]
		}
	}

	private void configurarModo() {
		boolean editar = modo != Modo.VER;

		txtNombre.setEditable(editar);
		txtTiempo.setEditable(editar);
		txtPorciones.setEditable(editar);
		cmbDificultad.setEnabled(editar);

		tablaIngredientes.setEnabled(editar);
		tablautensilios.setEnabled(editar);
		panelEtiquetas.setEditable(editar);
		txtProcedimiento.setEditable(editar);

		panelFotos.setEditable(editar);

		btnAgregarIngrediente.setEnabled(editar);
		btnAgregarUtensilio.setEnabled(editar);

		btnEditar.setVisible(modo == Modo.VER);
		btnVolver.setVisible(modo == Modo.VER);
		btnGuardar.setVisible(editar);
		btnCancelar.setVisible(editar);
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
		for (Linea linea : receta.getLineas()) {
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
				String nombre = modeloUtensilios.getValueAt(i, 0).toString();
				if (nombre.equalsIgnoreCase(utensilio.getNombre())) {
					modeloUtensilios.setValueAt(true, i, 1);
					break;
				}
			}
		}
	}

	public enum Modo {
		VER, AGREGAR, EDITAR
	}

}