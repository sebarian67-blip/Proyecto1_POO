package GUI;
import Control.ControlRecetas;
import java.awt.BorderLayout;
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
		setSize(600, 750);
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
