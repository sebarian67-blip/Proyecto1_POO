package GUI;

import Control.ControlRecetas;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
// [NUEVO] Importaciones para escuchar el cierre de ventanas hijas y devolver el control al menú
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class VentanaPrincipal extends JFrame {

	// Paleta de colores
	private static final Color ROJO = new Color(218, 41, 28);
	private static final Color AMARILLO = new Color(255, 199, 44);
	private static final Color OSCURO = new Color(39, 37, 31);
	private static final Color BLANCO = Color.WHITE;

	private ControlRecetas control;

	// Guardan la ventana que ya está abierta, para no abrir una segunda igual
	private VentanaRecetas ventanaRecetas;
	private VentanaQueCocinar ventanaQueCocinar;
	private VentanaIngredientes ventanaIngredientes;
	private VentanaUtensilios ventanaUtensilios;

	private JButton btnQueCocinar;
	private JButton btnRecetas;
	private JButton btnAlacena;
	private JButton btnUtensilios;

	public VentanaPrincipal() {
		control = ControlRecetas.getInstance(); // al pedirlo por primera vez se cargan los datos guardados
		configurarVentana();
		inicializarComponentes();
	}

	private void configurarVentana() {
		setTitle("Recetta777 (MENÚ)");
		setSize(760, 460);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // al cerrar se termina la app y se guardan los datos
		setLayout(new BorderLayout());
	}

	private void inicializarComponentes() {
		add(crearMenuLateral(), BorderLayout.WEST);
		add(crearZonaBienvenida(), BorderLayout.CENTER);
	}

	private JPanel crearMenuLateral() {
		JPanel menu = new JPanel(new BorderLayout());
		menu.setBackground(ROJO);
		menu.setPreferredSize(new Dimension(230, 0));
		menu.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));

		JPanel botones = new JPanel(new GridLayout(4, 1, 0, 18));
		botones.setOpaque(false);

		btnQueCocinar = crearBoton("¿Qué cocinar?");
		btnRecetas = crearBoton("Recetas");
		btnAlacena = crearBoton("Alacena");
		btnUtensilios = crearBoton("Utensilios");

		btnQueCocinar.addActionListener(e -> abrirQueCocinar());
		btnRecetas.addActionListener(e -> abrirRecetas());
		btnAlacena.addActionListener(e -> abrirAlacena());
		btnUtensilios.addActionListener(e -> abrirUtensilios());

		botones.add(btnQueCocinar);
		botones.add(btnRecetas);
		botones.add(btnAlacena);
		botones.add(btnUtensilios);

		menu.add(botones, BorderLayout.NORTH);
		return menu;
	}

	private JPanel crearZonaBienvenida() {
		JPanel zona = new JPanel(new BorderLayout());
		zona.setBackground(BLANCO);
		zona.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

		String colorTitulo = String.format("#%02X%02X%02X", ROJO.getRed(), ROJO.getGreen(), ROJO.getBlue());
		String colorTexto = String.format("#%02X%02X%02X", OSCURO.getRed(), OSCURO.getGreen(), OSCURO.getBlue());
		String html = "<html><div style='text-align:center; width:300px;'>"
				+ "<h1 style='color:" + colorTitulo + ";'>¡HEEEEEEY!</h1>"
				+ "<p style='color:" + colorTexto + ";'>Muy buenas a todos, guapísimos, "
				+ "aquí Recetta777, tu recetario de confianza.</p>"
				+ "</div></html>";

		JLabel bienvenida = new JLabel(html, SwingConstants.CENTER);
		bienvenida.setFont(new Font("Arial", Font.PLAIN, 16));
		zona.add(bienvenida, BorderLayout.CENTER);
		return zona;
	}

	private JButton crearBoton(String texto) {
		JButton boton = new JButton(texto);
		boton.setFont(new Font("Arial", Font.BOLD, 18));
		boton.setBackground(AMARILLO);
		boton.setForeground(OSCURO);
		boton.setOpaque(true);
		boton.setContentAreaFilled(true);
		boton.setBorderPainted(false);
		boton.setFocusPainted(false);
		return boton;
	}

	// [NUEVO] Oculta el menú y registra retorno automático cuando se cierra la ventana hija
	private void mostrarVentanaExclusiva(JFrame ventanaHija, Runnable limpiarReferencia) {
		ventanaHija.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				limpiarReferencia.run();
				setLocationRelativeTo(ventanaHija);
				setVisible(true);
				toFront();
			}
		});
		setVisible(false);
		ventanaHija.setLocationRelativeTo(null);
		ventanaHija.setVisible(true);
	}

	// [NUEVO] Solo existe una ventana visible a la vez; si ya está abierta, se enfoca
	private void abrirRecetas() {
		if (ventanaRecetas == null || !ventanaRecetas.isDisplayable()) {
			ventanaRecetas = new VentanaRecetas();
			mostrarVentanaExclusiva(ventanaRecetas, () -> ventanaRecetas = null);
		} else {
			ventanaRecetas.setState(JFrame.NORMAL);
			ventanaRecetas.toFront();
		}
	}

	private void abrirQueCocinar() {
		if (ventanaQueCocinar == null || !ventanaQueCocinar.isDisplayable()) {
			ventanaQueCocinar = new VentanaQueCocinar(control);
			mostrarVentanaExclusiva(ventanaQueCocinar, () -> ventanaQueCocinar = null);
		} else {
			ventanaQueCocinar.setState(JFrame.NORMAL);
			ventanaQueCocinar.toFront();
		}
	}

	private void abrirAlacena() {
		if (ventanaIngredientes == null || !ventanaIngredientes.isDisplayable()) {
			ventanaIngredientes = new VentanaIngredientes(control);
			mostrarVentanaExclusiva(ventanaIngredientes, () -> ventanaIngredientes = null);
		} else {
			ventanaIngredientes.setState(JFrame.NORMAL);
			ventanaIngredientes.toFront();
		}
	}

	private void abrirUtensilios() {
		if (ventanaUtensilios == null || !ventanaUtensilios.isDisplayable()) {
			ventanaUtensilios = new VentanaUtensilios(control);
			mostrarVentanaExclusiva(ventanaUtensilios, () -> ventanaUtensilios = null);
		} else {
			ventanaUtensilios.setState(JFrame.NORMAL);
			ventanaUtensilios.toFront();
		}
	}
}