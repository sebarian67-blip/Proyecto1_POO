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

import Logica.Utensilio;

public class VentanaUtensilios extends JFrame{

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
	private JList<String> listaUtensilios;
	private JButton botonAgregar;
	private JButton botonEliminar;
	private JButton botonEditar;
	private JButton botonDisponible;
	private JButton botonVolver;




	
	public VentanaUtensilios(ControlRecetas control) {
		this.control = control; //esto tambien es temporal
		setTitle("Utensilios");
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
		listaUtensilios = new JList<>(modeloLista);
		listaUtensilios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		
		JScrollPane scroll = new JScrollPane(listaUtensilios);
		add(scroll, BorderLayout.CENTER);
		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
		botonAgregar = new JButton("Agregar");
		botonEditar = new JButton("Editar");
		botonEliminar = new JButton("Eliminar");
		botonDisponible = new JButton("Cambiar disponibilidad");
		botonVolver = new JButton("Volver");
		
		JLabel header = new JLabel("Administrador de tus Utensilios", SwingConstants.CENTER);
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
		listaUtensilios.setFont(new Font("Arial", Font.PLAIN, 16));
		listaUtensilios.setBackground(BLANCO);
		listaUtensilios.setForeground(OSCURO);
		listaUtensilios.setSelectionBackground(AMARILLO);
		listaUtensilios.setSelectionForeground(OSCURO);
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
		List<Utensilio> lista = control.verListaUtensilios();
		for (Utensilio u : lista) {
			String estado;
			if (u.getDisponible())
				estado = "Disponible";
			else
				estado = "No Disponible";
			modeloLista.addElement(u.getNombre() + " - " + estado);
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
		
		int pos = listaUtensilios.getSelectedIndex();
		if (pos < 0) {
			JOptionPane.showMessageDialog(this, "Seleccione un Utensilio de la Lista", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		String nombre = JOptionPane.showInputDialog(this, "Escriba el nuevo nombre del utensilio", "Editar Utensilio", JOptionPane.PLAIN_MESSAGE);
		if (nombre == null) {
			return;
		}
		try {
			control.editUtensilio(pos, nombre);
			actualizarLista();
		} catch (Exception e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}
	
	private void Eliminar() {
		if (control == null) {
			return;
		}
		
		int pos = listaUtensilios.getSelectedIndex();
		if (pos < 0) {
			JOptionPane.showMessageDialog(this, "Seleccione un Ingrediente de la Lista", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		try {
			control.eliminarUtensilio(pos);
			actualizarLista();
		} catch (Exception e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}
	
	
	private void CambiarDisponible() {
		if (control == null) {
			return;
		}
		
		int pos = listaUtensilios.getSelectedIndex();
		if (pos < 0) {
			JOptionPane.showMessageDialog(this, "Seleccione un Utensilio de la Lista", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		try {
			control.marcarDisponibleUtensilio(pos);
			actualizarLista();
		} catch (Exception e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}
	
	private void Agregar() {
		if (control == null) {
			return;
		}
		String nombre = JOptionPane.showInputDialog(this, "Escriba el nombre del Utensilio", "Agregar Utensilio", JOptionPane.PLAIN_MESSAGE);
		if (nombre == null) {
			return;
		}
		try {
			control.addUtensilio(nombre);
			actualizarLista();
		} catch (Exception e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}

}