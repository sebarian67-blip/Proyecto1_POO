package GUI;

import javax.swing.*;
import java.awt.*;
import Control.ControlRecetas;

public class VentantaNuevoUtensilio extends JDialog {
	private ControlRecetas control;
	private JTextField txtNombre;
	
	public VentantaNuevoUtensilio(VentanaReceta padre, ControlRecetas control) {
		super(padre, "Nuevo Utensilio", true);
		this.control = control;
		setLayout(new BorderLayout(10, 10));
		
		JPanel panelDatos = new JPanel(new BorderLayout(5, 5));
		panelDatos.add(new JLabel("Utensilio: "), BorderLayout.NORTH);
		
		txtNombre = new JTextField();
		panelDatos.add(txtNombre, BorderLayout.CENTER);
		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		
		JButton btnGuardar = new JButton("Guardar");
		JButton btnCancelar = new JButton("Cancelar");
		panelBotones.add(btnCancelar);
		panelBotones.add(btnGuardar);
		add(panelDatos, BorderLayout.CENTER);
		add(panelBotones, BorderLayout.SOUTH);
		
		btnGuardar.addActionListener(e -> guardarUtensilio());
		btnCancelar.addActionListener(e -> dispose());
		
		pack();
		setMinimumSize(new Dimension(350, 160));
		setLocationRelativeTo(padre);
	}
	private void guardarUtensilio() {
		String nombre = txtNombre.getText().trim();
		if (nombre.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Debe ingresar un nombre");
			return;
		}
		try {
			control.addUtensilio(nombre);
			JOptionPane.showMessageDialog(this, "Ingrediente agregado correctamente.");
			dispose();
		} catch(Exception e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "ERROR", JOptionPane.ERROR_MESSAGE);
		}
	}
}
