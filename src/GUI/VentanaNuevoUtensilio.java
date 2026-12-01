package GUI;

import javax.swing.*;
import java.awt.*;
import Control.Control;

//Esta ventana es para añadir un utensilio nuevo desde la ventana de Receta.
public class VentanaNuevoUtensilio extends JDialog {

	private static final long serialVersionUID = 1L;

	private static final Color ROJO = new Color(218, 41, 28);
	private static final Color AMARILLO = new Color(255, 199, 44);
	private static final Color OSCURO = new Color(39, 37, 31);
	private static final Color BLANCO = Color.WHITE;

	private Control control;
	private JTextField txtNombre;
	private JCheckBox chkDisponible; //para marcar si está disponible al crearlo

	//recibe JDialog como padre para coincidir con VentanaReceta modal
	public VentanaNuevoUtensilio(JDialog padre, Control control) {
		super(padre, "Recetas del Tío Cannelón (NUEVO UTENSILIO)", true);
		this.control = control;

		getContentPane().setBackground(BLANCO);
		setLayout(new BorderLayout(10, 10));

		JPanel panelDatos = new JPanel(new BorderLayout(5, 5));
		panelDatos.setBackground(BLANCO);
		panelDatos.setBorder(BorderFactory.createEmptyBorder(15, 15, 0, 15));

		JLabel lblNombre = new JLabel("Utensilio: ");
		lblNombre.setFont(new Font("Arial", Font.BOLD, 14));
		lblNombre.setForeground(ROJO);
		panelDatos.add(lblNombre, BorderLayout.NORTH);

		txtNombre = new JTextField();
		txtNombre.setFont(new Font("Arial", Font.PLAIN, 14));
		panelDatos.add(txtNombre, BorderLayout.CENTER);

		chkDisponible = new JCheckBox("Disponible en la cocina", true); //marcada por defecto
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

		btnGuardar.addActionListener(e -> guardarUtensilio());
		btnCancelar.addActionListener(e -> dispose());

		pack();
		setMinimumSize(new Dimension(350, 170));
		setLocationRelativeTo(padre);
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

	private void guardarUtensilio() {
		String nombre = txtNombre.getText().trim();
		if (nombre.isEmpty()) {
			Mensajes.info(this, "Debe ingresar un nombre");
			return;
		}
		try {
			control.addUtensilio(nombre);
			if (!chkDisponible.isSelected()) { //si no está disponible se busca el nuevo y se le cambia el estado
				for (Logica.Utensilio u : control.verListaUtensilios()) {
					if (u.getNombre().equalsIgnoreCase(nombre)) {
						control.marcarDisponibleUtensilio(control.verListaUtensilios().indexOf(u));
						break;
					}
				}
			}
			control.guardar();
			Mensajes.info(this, "Utensilio agregado correctamente.");
			dispose();
		} catch (Exception e) {
			Mensajes.error(this, e.getMessage());
		}
	}
}