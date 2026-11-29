package GUI;
import Control.ControlRecetas;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

import Logica.Ingrediente;

public class VentanaIngredientes extends JFrame{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static final Color ROJO = new Color(218, 41, 28);
	private static final Color AMARILLO = new Color(255, 199, 44);
	private static final Color OSCURO = new Color(39, 37, 31);
	private static final Color BLANCO = Color.WHITE;
	private ControlRecetas control;
	private DefaultListModel<String> modeloLista;
	private JList<String> listaIngredientes;
	private JButton botonAgregar;
	private JButton botonEliminar;
	private JButton botonEditar;
	private JButton botonDisponible;
	private JButton botonVolver;




	
	public VentanaIngredientes(ControlRecetas control) {
		this.control = control; //esto tambien es temporal
		setTitle("Ingredientes");
		setSize(640, 460);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
		crearInterfaz();
		configurarBotones();
		actualizarLista();
	}
	public void crearInterfaz() {
		setLayout(new BorderLayout(10, 10));
		modeloLista = new DefaultListModel<>();
		listaIngredientes = new JList<>(modeloLista);
		listaIngredientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		
		JScrollPane scroll = new JScrollPane(listaIngredientes);
		add(scroll, BorderLayout.CENTER);
		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
		botonAgregar = new JButton("Agregar");
		botonEditar = new JButton("Editar");
		botonEliminar = new JButton("Eliminar");
		botonDisponible = new JButton("Cambiar disponibilidad");
		botonVolver = new JButton("Volver");
		
		JLabel header = new JLabel("Administrador de tus Ingredientes", SwingConstants.CENTER);
		header.setFont(new Font("SansSerif", Font.BOLD, 20));
		header.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
		add(header, BorderLayout.NORTH);
		
		panelBotones.add(botonAgregar);
		panelBotones.add(botonEditar);
		panelBotones.add(botonEliminar);
		panelBotones.add(botonDisponible);
		panelBotones.add(botonVolver);

		add(panelBotones, BorderLayout.SOUTH);

		getContentPane().setBackground(BLANCO);
		header.setFont(new Font("Arial", Font.BOLD, 20));
		header.setOpaque(true);
		header.setBackground(ROJO);
		header.setForeground(BLANCO);
		listaIngredientes.setFont(new Font("Arial", Font.PLAIN, 16));
		listaIngredientes.setBackground(BLANCO);
		listaIngredientes.setForeground(OSCURO);
		listaIngredientes.setSelectionBackground(AMARILLO);
		listaIngredientes.setSelectionForeground(OSCURO);
		scroll.getViewport().setBackground(BLANCO);
		panelBotones.setBackground(ROJO);
		estilizarBoton(botonAgregar);
		estilizarBoton(botonEditar);
		estilizarBoton(botonEliminar);
		estilizarBoton(botonDisponible);
		estilizarBoton(botonVolver);

		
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
	public void actualizarLista() {
		modeloLista.clear();
		if (control == null) {
			return;
		}
		List<Ingrediente> lista = control.verListaIngredientes();
		for (Ingrediente i : lista) {
			String estado;
			if (i.getDisponible())
				estado = "Disponible";
			else
				estado = "No Disponible";
			modeloLista.addElement(i.getNombre() + " - " + estado);
		}
	}
	
	private void configurarBotones() {
		botonAgregar.addActionListener(e->Agregar());
		botonEditar.addActionListener(e->Editar());
		botonEliminar.addActionListener(e->Eliminar());
		botonDisponible.addActionListener(e->CambiarDisponible());
		botonVolver.addActionListener(e -> dispose());

	}
	
	
	private void Editar() {
		if (control == null) {
			return;
		}
		
		int pos = listaIngredientes.getSelectedIndex();
		if (pos < 0) {
			JOptionPane.showMessageDialog(this, "Seleccione un Ingrediente de la Lista", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		String nombre = JOptionPane.showInputDialog(this, "Escriba el nuevo nombre del ingrediente", "Editar Ingrediente", JOptionPane.PLAIN_MESSAGE);
		if (nombre == null) {
			return;
		}
		try {
			control.editarIngrediente(pos, nombre.trim());
			actualizarLista();
		} catch (Exception e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}
	
	private void Eliminar() {
		if (control == null) {
			return;
		}
		
		int pos = listaIngredientes.getSelectedIndex();
		if (pos < 0) {
			JOptionPane.showMessageDialog(this, "Seleccione un Ingrediente de la Lista", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		try {
			control.eliminarIngrediente(pos);
			actualizarLista();
		} catch (Exception e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}
	
	
	private void CambiarDisponible() {
		if (control == null) {
			return;
		}
		
		int pos = listaIngredientes.getSelectedIndex();
		if (pos < 0) {
			JOptionPane.showMessageDialog(this, "Seleccione un Ingrediente de la Lista", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		try {
			control.cambiarDisponibleIngrediente(pos);
			actualizarLista();
		} catch (Exception e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}
	
	private void Agregar() {
		if (control == null) {
			return;
		}
		String nombre = JOptionPane.showInputDialog(this, "Escriba el nombre del ingrediente", "Agregar Ingrediente", JOptionPane.PLAIN_MESSAGE);
		if (nombre == null) {
			return;
		}
		try {
			control.addIngrediente(nombre.trim());
			actualizarLista();
		} catch (Exception e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}
}