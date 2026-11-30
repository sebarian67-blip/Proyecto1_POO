package GUI;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.event.TableModelEvent;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.ArrayList;
import Control.ControlRecetas;
import Logica.Receta;
import Logica.Dificultad;
import Logica.Linea;
import Logica.Ingrediente;
import Logica.Utensilio;
import Logica.Etiqueta;

public class VentanaReceta extends JFrame{
	private JPanel panelFotos;
	private List<Image> fotos;
	
	private JTextField txtNombre;
	private JComboBox<Dificultad> cmbDificultad;
	private JTextField txtTiempo;
	private JTextField txtPorciones;
	
	private JTable tablaIngredientes;
	private DefaultTableModel modeloIngredientes;
	
	private JTable tablautensilios;
	private DefaultTableModel modeloUtensilios;
	
	private JList<String> listaEtiquetas;
	private DefaultListModel<String> modeloEtiquetas;
	
	private JTextArea txtProcedimiento;
	
	private JButton btnEditar;
	private JButton btnGuardar;
	private JButton btnCancelar;
	private JButton btnAgregarIngrediente;
	private JButton btnAgregarUtensilio;
	private JButton btnAgregarEtiqueta;
	private JButton btnEliminarEtiqueta;
	
	private ControlRecetas control;
	private Receta receta;
	private Receta copiaTemporal;
	private Modo modo;
	private JButton btnAgregarFoto;
	private List<Linea> lineas;
	
	public VentanaReceta(ControlRecetas control, Receta receta, Modo modo) {
		this.control = control;
		this.receta = receta;
		this.modo = modo;
	
		fotos = new ArrayList<>();
		lineas = new ArrayList<>();
		
		setTitle("Receta");
		setSize(600, 750);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
		
		hacerInterfaz();
		cargarIngredientes();
		cargarUtensilios();
		if (modo != Modo.AGREGAR && receta != null) {
			cargarDatosReceta();
		}
		configurarModo();
	}
	private void hacerInterfaz() {
		JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		
		panelFotos = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		btnAgregarFoto = new JButton("+");
		btnAgregarFoto.setPreferredSize(new Dimension(100, 100));
		btnAgregarFoto.setFont(new Font("Arial", Font.BOLD, 28));
		btnAgregarFoto.addActionListener(e -> agregarFotografias());
		
		panelFotos.add(btnAgregarFoto);
		JScrollPane scrollFotos = new JScrollPane(panelFotos,
				JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		scrollFotos.setPreferredSize(new Dimension(650, 125));
		scrollFotos.setBorder(BorderFactory.createTitledBorder("Fotos"));
		
		panelPrincipal.add(scrollFotos, BorderLayout.NORTH);
		
		JPanel panelContenido = new JPanel(new GridLayout(1, 2, 10, 10));
		JPanel panelIzquierdo = new JPanel();
		panelIzquierdo.setLayout(new BoxLayout(panelIzquierdo, BoxLayout.Y_AXIS));
		
		JPanel panelInformacion = new JPanel(new GridLayout(4, 2, 5, 8));
		panelInformacion.setBorder(BorderFactory.createTitledBorder("Información General"));
		
		txtNombre = new JTextField();
		txtTiempo = new JTextField();
		txtPorciones = new JTextField();
		cmbDificultad = new JComboBox<>(Dificultad.values());
		cmbDificultad.setSelectedIndex(-1);
		
		panelInformacion.add(new JLabel("Nombre: "));
		panelInformacion.add(txtNombre);
		panelInformacion.add(new JLabel("Tiempo: "));
		panelInformacion.add(txtTiempo);
		panelInformacion.add(new JLabel("Dificultad: "));
		panelInformacion.add(cmbDificultad);
		panelInformacion.add(new JLabel("Porciones: "));
		panelInformacion.add(txtPorciones);
		panelIzquierdo.add(panelInformacion);
		
		JPanel panelIngredientes = new JPanel(new BorderLayout(5, 5));
		panelIngredientes.setBorder(BorderFactory.createTitledBorder("Ingredientes"));
		
		modeloIngredientes = new DefaultTableModel(new Object[] {"Seleccionar","Ingrediente", "Cantidad"}, 0){
			@Override
			public Class<?> getColumnClass(int columna){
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
						return Boolean.TRUE.equals(getValueAt(fila,0));
					}
					return false;
				}
				};
		tablaIngredientes = new JTable(modeloIngredientes);
		modeloIngredientes.addTableModelListener(e -> {
			if (e.getType() == TableModelEvent.UPDATE && e.getColumn() == 0) {
				int fila = e.getFirstRow();
				boolean seleccionado = Boolean.TRUE.equals(modeloIngredientes.getValueAt(fila, 0)
						);
				if (!seleccionado) {
					modeloIngredientes.setValueAt("", fila, 2);
				}
			}
			
		});
		
		panelIngredientes.add(new JScrollPane(tablaIngredientes), BorderLayout.CENTER);
		
		JPanel botonesIngredientes = new JPanel();
		btnAgregarIngrediente = new JButton("Nuevo Ingrediente");
		botonesIngredientes.add(btnAgregarIngrediente);
		panelIngredientes.add(botonesIngredientes, BorderLayout.SOUTH);
		btnAgregarIngrediente.addActionListener(e -> {
			VentanaNuevoIngrediente ventana = new VentanaNuevoIngrediente(this, control);
			ventana.setVisible(true);
			cargarIngredientes();
		});
		
		panelIzquierdo.add(panelIngredientes);
		
		JPanel panelUtensilios = new JPanel(new BorderLayout(5, 5));
		panelUtensilios.setBorder(BorderFactory.createTitledBorder("Utensilios"));
		modeloUtensilios = new DefaultTableModel(
				new Object[] {"Utensilio", "Seleccionar"}, 0
			) {
			@Override
			public Class<?> getColumnClass(int columna){
				return columna == 1 ? Boolean.class : String.class;
			}
			@Override
			public boolean isCellEditable(int fila, int columna) {
				return columna == 1;
			}
		};
		tablautensilios = new JTable(modeloUtensilios);
		JScrollPane scrollUtensilios = new JScrollPane(tablautensilios);
		scrollUtensilios.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
		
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
			
			if (cantidadDespues < cantidadAntes) {
				List<Utensilio> utensilios = control.verListaUtensilios();
				Utensilio nuevo = utensilios.get(utensilios.size()-1);
				modeloUtensilios.addRow(new Object[] {
						nuevo.getNombre(), false
				});
			}
		});
		panelIzquierdo.add(panelUtensilios);
		
		JPanel panelDerecho = new JPanel();
		panelDerecho.setLayout(new BoxLayout(panelDerecho, BoxLayout.Y_AXIS));
		
		JPanel panelEtiquetas = new JPanel(new BorderLayout(5, 5));
		panelEtiquetas.setBorder(BorderFactory.createTitledBorder("Etiquetas"));
		modeloEtiquetas = new DefaultListModel<>();
		listaEtiquetas = new JList<>(modeloEtiquetas);
		panelEtiquetas.add(new JScrollPane(listaEtiquetas), BorderLayout.CENTER);
		
		JPanel botonesEtiquetas = new JPanel();
		btnAgregarEtiqueta = new JButton("+");
		btnEliminarEtiqueta = new JButton("-");
		botonesEtiquetas.add(btnEliminarEtiqueta);
		botonesEtiquetas.add(btnAgregarEtiqueta);
		panelEtiquetas.add(botonesEtiquetas, BorderLayout.SOUTH);
		
		btnAgregarEtiqueta.addActionListener(e -> { String etiqueta = JOptionPane.showInputDialog(this, "Nombre de la etiqueta");
				if (etiqueta != null && !etiqueta.trim().isEmpty()) {
					modeloEtiquetas.addElement(etiqueta);
				}
		});
		btnEliminarEtiqueta.addActionListener(e ->{ int indice = listaEtiquetas.getSelectedIndex();
			if (indice != -1) {
				modeloEtiquetas.remove(indice);
			}
		});
		panelDerecho.add(panelEtiquetas);
		
		JPanel panelProcedimiento = new JPanel(new BorderLayout());
		panelProcedimiento.setBorder(BorderFactory.createTitledBorder("Procedimiento"));
		txtProcedimiento = new JTextArea();
		txtProcedimiento.setLineWrap(true);
		txtProcedimiento.setWrapStyleWord(true);
		panelProcedimiento.add(new JScrollPane(txtProcedimiento), BorderLayout.CENTER);
		
		panelDerecho.add(panelProcedimiento);
		panelContenido.add(panelIzquierdo);
		panelContenido.add(panelDerecho);
		
		panelPrincipal.add(panelContenido, BorderLayout.CENTER);
		
		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		btnEditar = new JButton("Editar");
		btnGuardar = new JButton("Guardar");
		btnCancelar = new JButton("Cancelar");
		panelBotones.add(btnEditar);
		panelBotones.add(btnGuardar);
		panelBotones.add(btnCancelar);
		panelPrincipal.add(panelBotones, BorderLayout.SOUTH);
		btnEditar.addActionListener(e -> {
			modo = Modo.EDITAR;
			configurarModo();
		});
		btnGuardar.addActionListener(e -> guardarReceta());
		
		btnCancelar.addActionListener(e -> {
			if (modo == Modo.AGREGAR) {
				dispose();
			}else {
				modo = Modo.VER;
				configurarModo();
			}
		});
		add(panelPrincipal);
	}
	private void agregarFotografias() {
		JFileChooser selector = new JFileChooser();
		selector.setMultiSelectionEnabled(true);
		selector.setFileFilter(new FileNameExtensionFilter("Imágenes (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));
		int resultado = selector.showOpenDialog(this);
		if (resultado == JFileChooser.APPROVE_OPTION) {
			File[] archivos = selector.getSelectedFiles();
			for (File archivo : archivos) {
				Image imagen = new ImageIcon(archivo.getAbsolutePath()
						).getImage();
				fotos.add(imagen);
				mostrarFotografias(imagen);
			}
			panelFotos.revalidate();
			panelFotos.repaint();
		}
	}
	private void mostrarFotografias(Image imagen) {
		JPanel tarjetaFoto = new JPanel(new BorderLayout(2, 2));
		tarjetaFoto.setPreferredSize(new Dimension(100, 100));
		tarjetaFoto.setBorder(BorderFactory.createLineBorder(Color.GRAY));
		Image imagenEscalada = imagen.getScaledInstance(90, 75, Image.SCALE_SMOOTH);
		
		JLabel etiquetaFoto = new JLabel(new ImageIcon(imagenEscalada));
		etiquetaFoto.setHorizontalAlignment(SwingConstants.CENTER);
		JButton btnEliminar = new JButton("X");
		btnEliminar.setVisible(modo != Modo.VER);
		btnEliminar.addActionListener(e -> {
			fotos.remove(imagen);
			panelFotos.remove(tarjetaFoto);
			panelFotos.revalidate();
			panelFotos.repaint();
		});
		tarjetaFoto.add(btnEliminar, BorderLayout.NORTH);
		tarjetaFoto.add(etiquetaFoto, BorderLayout.CENTER);
		
		panelFotos.remove(btnAgregarFoto);
		panelFotos.add(tarjetaFoto);
		panelFotos.add(btnAgregarFoto);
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
	
	private boolean obtenerListasSeleccionadas() {
		lineas.clear();
		for (int i = 0; i < modeloIngredientes.getRowCount(); i++) {
			boolean seleccionado = Boolean.TRUE.equals(modeloIngredientes.getValueAt(i,0));
			if (seleccionado) {
				String nombreIngrediente = modeloIngredientes.getValueAt(i, 1).toString();
				String cantidad = modeloIngredientes.getValueAt(i, 2).toString().trim();
				if (cantidad.isEmpty()) {
					JOptionPane.showMessageDialog(this, "Debe indicar la cantidad de: "+ nombreIngrediente);
					lineas.clear();
					return false;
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
			JOptionPane.showMessageDialog(this, "Debe seleccionar al menos un ingrediente.");
			return false;
		}
		return true;
	}
	
	private void guardarReceta() {
		if (!obtenerListasSeleccionadas()) {
			return;
		}
		try {
			String nombre = txtNombre.getText().trim();
			String procedimineto = txtProcedimiento.getText().trim();
			Double tiempo = txtTiempo.getText().trim().isEmpty()
					? null : Double.valueOf(txtTiempo.getText().trim());
			Integer porciones = txtPorciones.getText().trim().isEmpty()
					? null : Integer.valueOf(txtPorciones.getText().trim());
			Dificultad dificultad = (Dificultad) cmbDificultad.getSelectedItem();
			
			if (cmbDificultad.getSelectedItem() == null) {
				JOptionPane.showMessageDialog(this, "Debe seleccionar un nivel de dificultad.");
				return;
			}
			List<Utensilio> utensilios = new ArrayList<>();
			for (int i = 0; i < modeloUtensilios.getRowCount(); i++) {
				boolean seleccionado = Boolean.TRUE.equals(
						modeloUtensilios.getValueAt(i, 1));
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
			List<Etiqueta> etiquetas = new ArrayList<>();
			for (int i = 0; i < modeloEtiquetas.size(); i++) {
				etiquetas.add(new Etiqueta(modeloEtiquetas.get(i)));
			}
			if (modo == Modo.AGREGAR) {
				control.addReceta(nombre, tiempo, porciones, procedimineto, fotos, dificultad, utensilios, etiquetas, lineas);
			} else if (modo == Modo.EDITAR) {
				int posicion = control.verListaRecetas().indexOf(receta);
				if (posicion == -1) {
					JOptionPane.showMessageDialog(this,  "No se encontró la receta.");
					return;
				}
				control.editReceta(posicion, nombre, tiempo, porciones, procedimineto, fotos, dificultad, utensilios, etiquetas, lineas);
			}
			JOptionPane.showMessageDialog(this,  "Receta guardada correctamente");
			dispose();
		} catch (Exception e) {
			JOptionPane.showMessageDialog(this,  e.getMessage(), "ERROR al guardar", JOptionPane.ERROR_MESSAGE);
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
	    listaEtiquetas.setEnabled(editar);
	    txtProcedimiento.setEditable(editar);
	    
	    btnAgregarFoto.setVisible(editar);
	    btnAgregarFoto.setEnabled(editar);

	    btnAgregarIngrediente.setEnabled(editar);
	    btnAgregarUtensilio.setEnabled(editar);
	    btnAgregarEtiqueta.setEnabled(editar);
	    btnEliminarEtiqueta.setEnabled(editar);

	    btnEditar.setVisible(false);
	    btnGuardar.setVisible(editar);
	    btnCancelar.setVisible(editar);
	}
	
	private void cargarDatosReceta() {
	    txtNombre.setText(receta.getNombre());
	    txtTiempo.setText(String.valueOf(receta.getTiempo()));
	    txtPorciones.setText(String.valueOf(receta.getPorciones()));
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
	}
	
	public enum Modo {
		VER, AGREGAR, EDITAR}
	
}

