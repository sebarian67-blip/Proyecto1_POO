package GUI;

import javax.swing.*;
import java.awt.*;
import Control.ControlRecetas;

//Esta ventana es para añadir un ingrediente nuevo en la ventana de Receta.

public class VentanaNuevoIngrediente extends JDialog{
	private ControlRecetas control;
	private JTextField txtNombre;
	public VentanaNuevoIngrediente(VentanaReceta padre, ControlRecetas control) {
		super(padre, "Nuevo Ingrediente", true);
		this.control = control;
		
		setLayout(new BorderLayout(10, 10));
		JPanel panelDatos = new JPanel(new BorderLayout(5, 5));
		panelDatos.add(new JLabel("Ingrediente: "), BorderLayout.NORTH);
		txtNombre = new JTextField();
		panelDatos.add(txtNombre, BorderLayout.CENTER);
		
		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		JButton btnGuardar = new JButton("Guardar");
		JButton btnCancelar = new JButton("Cancelar");
		panelBotones.add(btnCancelar);
		panelBotones.add(btnGuardar);
		
		add(panelDatos, BorderLayout.CENTER);
		add(panelBotones, BorderLayout.SOUTH);
		
		btnGuardar.addActionListener(e -> guardarIngrediente());
		btnCancelar.addActionListener(e -> dispose());
		
		pack();
		setMinimumSize(new Dimension(350, 160));
		setLocationRelativeTo(padre);
	}
	private void guardarIngrediente() {
		String nombre = txtNombre.getText().trim();
		if (nombre.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Debe ingresar un nombre");
			return;
		}
		try {
			control.addIngrediente(nombre);
			JOptionPane.showMessageDialog(this, "Ingrediente agregado correctamente.");
			dispose();
		} catch(Exception e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "ERROR", JOptionPane.ERROR_MESSAGE);
		}
	}

}
