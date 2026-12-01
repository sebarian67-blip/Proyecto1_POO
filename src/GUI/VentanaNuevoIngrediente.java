package GUI;

import javax.swing.*;
import java.awt.*;
import Control.Control;

//Esta ventana es para añadir un ingrediente nuevo en la ventana de Receta.

public class VentanaNuevoIngrediente extends JDialog{
	//Identificador de serialización para evitar advertencias del compilador
	private static final long serialVersionUID = 1L;
	private Control control;
	private JTextField txtNombre;
	private JCheckBox chkDisponible; //para marcar si está disponible al crearlo
	
	private static final Color ROJO = new Color(218, 41, 28);
	private static final Color AMARILLO = new Color(255, 199, 44);
	private static final Color OSCURO = new Color(39, 37, 31);
	private static final Color BLANCO = Color.WHITE;

	private void estilizarBoton(JButton boton) {
		boton.setFont(new Font("Arial", Font.BOLD, 15));
		boton.setBackground(AMARILLO);
		boton.setForeground(OSCURO);
		boton.setOpaque(true);
		boton.setContentAreaFilled(true);
		boton.setBorderPainted(false);
		boton.setFocusPainted(false);
	}

	//Recibe JDialog como padre para coincidir con VentanaReceta modal
	public VentanaNuevoIngrediente(JDialog padre, Control control) {
		super(padre, "Recetas del Tío Cannelón (NUEVO INGREDIENTE)", true);
		this.control = control;

		getContentPane().setBackground(BLANCO);
		setLayout(new BorderLayout(10, 10));

		JPanel panelDatos = new JPanel(new BorderLayout(5, 5));
		panelDatos.setBackground(BLANCO);
		panelDatos.setBorder(BorderFactory.createEmptyBorder(15, 15, 0, 15));

		JLabel lblNombre = new JLabel("Ingrediente: ");
		lblNombre.setFont(new Font("Arial", Font.BOLD, 14));
		lblNombre.setForeground(ROJO);
		panelDatos.add(lblNombre, BorderLayout.NORTH);

		txtNombre = new JTextField();
		txtNombre.setFont(new Font("Arial", Font.PLAIN, 14));
		panelDatos.add(txtNombre, BorderLayout.CENTER);

		chkDisponible = new JCheckBox("Disponible en la alacena", true);
		chkDisponible.setFont(new Font("Arial", Font.PLAIN, 14));
		chkDisponible.setBackground(BLANCO);
		chkDisponible.setForeground(OSCURO);
		chkDisponible.setFocusPainted(false);
		panelDatos.add(chkDisponible, BorderLayout.SOUTH);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		panelBotones.setBackground(ROJO);
		JButton btnGuardar = new JButton("Guardar");
		JButton btnCancelar = new JButton("Cancelar");
		estilizarBoton(btnGuardar);
		estilizarBoton(btnCancelar);
		panelBotones.add(btnGuardar);
		panelBotones.add(btnCancelar);

		add(panelDatos, BorderLayout.CENTER);
		add(panelBotones, BorderLayout.SOUTH);

		btnGuardar.addActionListener(e -> guardarIngrediente());
		btnCancelar.addActionListener(e -> dispose());

		pack();
		setMinimumSize(new Dimension(350, 170));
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
			if (!chkDisponible.isSelected()) { //si no está disponible se busca el nuevo y se le cambia el estado
				for (Logica.Ingrediente i : control.verListaIngredientes()) {
					if (i.getNombre().equalsIgnoreCase(nombre)) {
						control.marcarDisponibleIngrediente(control.verListaIngredientes().indexOf(i));
						break;
					}
				}
			}
			control.guardar();
			// Usa Mensajes.info en lugar de JOptionPane directo
			Mensajes.info(this, "Ingrediente agregado correctamente.");
			dispose();
		} catch(Exception e) {
			//Usa Mensajes.error en lugar de JOptionPane directo
			Mensajes.error(this, e.getMessage());
		}
	}

}