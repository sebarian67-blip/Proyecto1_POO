package GUI;

import javax.swing.*;
import java.awt.*;
import Control.ControlRecetas;

//Esta ventana es para añadir un ingrediente nuevo en la ventana de Receta.

public class VentanaNuevoIngrediente extends JDialog{
	// [NUEVO] Identificador de serialización para evitar advertencias del compilador
	private static final long serialVersionUID = 1L;
	private ControlRecetas control;
	private JTextField txtNombre;

	// [NUEVO] Recibe JDialog como padre para coincidir con VentanaReceta modal
	public VentanaNuevoIngrediente(JDialog padre, ControlRecetas control) {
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
			// [NUEVO] Usa Mensajes.info en lugar de JOptionPane directo
			Mensajes.info(this, "Debe ingresar un nombre");
			return;
		}
		try {
			control.addIngrediente(nombre);
			// [NUEVO] Usa Mensajes.info en lugar de JOptionPane directo
			Mensajes.info(this, "Ingrediente agregado correctamente.");
			dispose();
		} catch(Exception e) {
			// [NUEVO] Usa Mensajes.error en lugar de JOptionPane directo
			Mensajes.error(this, e.getMessage());
		}
	}

}