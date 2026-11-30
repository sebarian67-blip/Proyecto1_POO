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
	
	public VentanaReceta(ControlRecetas control, Receta receta, Modo modo) {
		this.control = control;
		this.receta = receta;
		this.modo = modo;
	
		lineas = new ArrayList<>();
		
		setTitle("Receta");
		setSize(1200, 800);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
		
		hacerInterfaz();
		cargarIngredientes();
		cargarUtensilios();
		if (modo != Modo.AGREGAR && receta != null) {
			cargarDatosReceta();
			panelFotos.cargarFotos(receta.getFotos());
		}
		configurarModo();
	}
	private void hacerInterfaz() {
		JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		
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
		tablautensilios.setRowHeight(22);
		scrollUtensilios.setPreferredSize(new Dimension(450, 130));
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
			
			if (cantidadDespues > cantidadAntes) {
				List<Utensilio> utensilios = control.verListaUtensilios();
				Utensilio nuevo = utensilios.get(utensilios.size()-1);
				modeloUtensilios.addRow(new Object[] {
						nuevo.getNombre(), false
				});
			}
		});
		panelIzquierdo.add(panelUtensilios);
		
		JPanel panelCentral = new JPanel();
		panelCentral.setLayout(new BoxLayout(panelCentral, BoxLayout.Y_AXIS));
		
		panelEtiquetas = new PanelEtiquetas(control);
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
		});
		btnGuardar.addActionListener(e -> guardarReceta());
		
		btnCancelar.addActionListener(e -> dispose());
		
		btnVolver.addActionListener(e -> dispose());
		
		add(panelPrincipal);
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
			boolean seleccionado = Boolean.TRUE.equals(modeloIngredientes.getValueAt(i,0));
			if (seleccionado) {
				String nombreIngrediente = modeloIngredientes.getValueAt(i, 1).toString();
				String cantidad = modeloIngredientes.getValueAt(i, 2).toString().trim();
				if (cantidad.isEmpty()) {
					errores.add("Debe indicar la cantidad de: "+ nombreIngrediente + ".");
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
		Dificultad dificultad = 
				(Dificultad) cmbDificultad.getSelectedItem();
		
		if (dificultad == null) {
			errores.add("Debe seleccionar un nivel de dificultad.");
		}
		obtenerListasSeleccionadas(errores);
		
		if (!errores.isEmpty()) {
			JOptionPane.showMessageDialog(this, String.join("\n", errores), "ERROR AL GUARDAR", JOptionPane.ERROR_MESSAGE);
			return;
		}
		try {
			Double tiempo = txtTiempo.getText().trim().isEmpty()
					? null : Double.valueOf(txtTiempo.getText().trim());
			Integer porciones = txtPorciones.getText().trim().isEmpty()
					? null : Integer.valueOf(txtPorciones.getText().trim());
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
			List<Etiqueta> etiquetas = panelEtiquetas.getEtiquetas();

			List<Image> fotos = panelFotos.getFotos();
			
	        if (modo == Modo.AGREGAR) {
	            control.addReceta(nombre, tiempo, porciones, procedimiento,
	                    fotos, dificultad, utensilios, etiquetas, lineas);

	        } else if (modo == Modo.EDITAR) {
	            int posicion = control.verListaRecetas().indexOf(receta);

	            if (posicion == -1) {
	                JOptionPane.showMessageDialog(this, "No se encontró la receta.");
	                return;
	            }

	            control.editReceta(posicion, nombre, tiempo, porciones,
	                    procedimiento, fotos, dificultad, utensilios, etiquetas, lineas);
	        }

	        JOptionPane.showMessageDialog(this, "Receta guardada correctamente");
	        dispose();

	    } catch (Exception e) {
	        JOptionPane.showMessageDialog(this, e.getMessage(),
	                "ERROR al guardar", JOptionPane.ERROR_MESSAGE);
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
	    		: "" );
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
		VER, AGREGAR, EDITAR}
	
}

