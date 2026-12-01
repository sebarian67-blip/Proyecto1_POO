package GUI;

import Control.Control;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import java.awt.Cursor;

import java.awt.FlowLayout;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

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
	private static final Color AMARILLO_HOVER = new Color(255, 217, 102);
	private static final Color AMARILLO_PRESIONADO = new Color(230, 176, 30);

	private Control control;

	// Guardan la ventana que ya está abierta, para no abrir una segunda igual
	private VentanaRecetas ventanaRecetas;
	private VentanaQueCocinar ventanaQueCocinar;
	private VentanaIngredientes ventanaIngredientes;
	private VentanaUtensilios ventanaUtensilios;

	private JButton btnQueCocinar;
	private JButton btnRecetas;
	private JButton btnAlacena;
	private JButton btnUtensilios;
	private JButton btnSalir;

	public VentanaPrincipal() {
		control = Control.getInstance(); // al pedirlo por primera vez se cargan los datos guardados
		configurarVentana();
		inicializarComponentes();
	}

	private void configurarVentana() {
		setTitle("Recetas del Tío Cannelón");
		setSize(760, 460);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // al cerrar se termina la app y se guardan los datos
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				control.guardar();
			}
		});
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

		JPanel botones = new JPanel(new GridLayout(5, 1, 0, 18));
		botones.setOpaque(false);

		btnQueCocinar = crearBoton("\uD83C\uDF72", "¿Qué cocinar?");
		btnRecetas = crearBoton("\uD83D\uDCD6", "Recetas");
		btnAlacena = crearBoton("\uD83C\uDF45", "Alacena");
		btnUtensilios = crearBoton("\uD83D\uDD2A", "Utensilios");
		btnSalir = crearBoton("\u274C", "Salir");

		btnQueCocinar.addActionListener(e -> abrirQueCocinar());
		btnRecetas.addActionListener(e -> abrirRecetas());
		btnAlacena.addActionListener(e -> abrirAlacena());
		btnUtensilios.addActionListener(e -> abrirUtensilios());
		btnSalir.addActionListener(e->System.exit(0));

		botones.add(btnQueCocinar);
		botones.add(btnRecetas);
		botones.add(btnAlacena);
		botones.add(btnUtensilios);
		botones.add(btnSalir);

		menu.add(botones, BorderLayout.NORTH);
		return menu;
	}

	private JPanel crearZonaBienvenida() {
		JPanel zona = new JPanel(new BorderLayout(0, 10));
		zona.setBackground(BLANCO);
		zona.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

		JPanel encabezado = new JPanel();
		encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));
		encabezado.setBackground(BLANCO);

		JLabel titulo = new JLabel("Recetas del Tío Cannelón");
		titulo.setFont(new Font("Georgia", Font.BOLD, 30));
		titulo.setForeground(ROJO);
		titulo.setAlignmentX(CENTER_ALIGNMENT);

		JPanel linea = new JPanel();
		linea.setBackground(AMARILLO);
		linea.setPreferredSize(new Dimension(340, 6));
		linea.setMaximumSize(new Dimension(340, 6));
		linea.setAlignmentX(CENTER_ALIGNMENT);

		JLabel lema = new JLabel("Tu recetario digital de confianza");
		lema.setFont(new Font("Georgia", Font.ITALIC, 16));
		lema.setForeground(OSCURO);
		lema.setAlignmentX(CENTER_ALIGNMENT);

		encabezado.add(titulo);
		encabezado.add(Box.createVerticalStrut(6));
		encabezado.add(linea);
		encabezado.add(Box.createVerticalStrut(8));
		encabezado.add(lema);

		zona.add(encabezado, BorderLayout.NORTH);
		zona.add(new PanelImagen(cargarImagenPrincipal()), BorderLayout.CENTER);
		return zona;
	}

	private Image cargarImagenPrincipal() {
		try {
			URL ruta = VentanaPrincipal.class.getResource("Recetario.jfif");
			if (ruta != null) {
				return ImageIO.read(ruta);
			}
		} catch (IOException e) {
			System.err.println("No se pudo cargar la imagen principal: " + e.getMessage());
		}
		return null;
	}

	private static class PanelImagen extends JPanel {
		private static final long serialVersionUID = 1L;
		private static final int ESQUINA = 30; // qué tan redondeadas quedan las esquinas de la imagen
		private final Image imagen;

		PanelImagen(Image imagen) {
			this.imagen = imagen;
			setBackground(Color.WHITE);
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			if (imagen != null) {
				int anchoImagen = imagen.getWidth(null);
				int altoImagen = imagen.getHeight(null);
				double escala = Math.min((double) getWidth() / anchoImagen, (double) getHeight() / altoImagen);
				int ancho = (int) (anchoImagen * escala);
				int alto = (int) (altoImagen * escala);
				int x = (getWidth() - ancho) / 2;
				int y = (getHeight() - alto) / 2;
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				// la imagen se recorta con esquinas redondeadas
				g2.setClip(new RoundRectangle2D.Float(x, y, ancho, alto, ESQUINA, ESQUINA));
				g2.drawImage(imagen, x, y, ancho, alto, null);
				g2.setClip(null);
				// marco amarillo siguiendo la forma redondeada
				g2.setColor(new Color(255, 199, 44));
				g2.setStroke(new BasicStroke(5));
				g2.drawRoundRect(x + 2, y + 2, ancho - 5, alto - 5, ESQUINA, ESQUINA);
				g2.dispose();
			}
		}
	}
	private String buscarFuenteEmoji() {
		String[] candidatas = {"Segoe UI Emoji", "Apple Color Emoji", "Noto Color Emoji"};
		String[] disponibles = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
		for (String candidata : candidatas) {
			for (String disponible : disponibles) {
				if (disponible.equals(candidata)) {
					return candidata;
				}
			}
		}
		return null;
	}

	private JButton crearBoton(String emoji, String texto) {
		JButton boton = new JButton() {
			private static final long serialVersionUID = 1L;

			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				Color fondo = AMARILLO;
				if (getModel().isPressed()) {
					fondo = AMARILLO_PRESIONADO;
				} else if (getModel().isRollover()) {
					fondo = AMARILLO_HOVER;
				}
				g2.setColor(fondo);
				g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
				g2.dispose();
				super.paintComponent(g);
			}
		};
		boton.setLayout(new GridBagLayout());
		GridBagConstraints pos = new GridBagConstraints();
		pos.insets = new Insets(0, 5, 0, 5);

		String familiaEmoji = buscarFuenteEmoji();
		if (familiaEmoji != null) {
			JLabel lblEmoji = new JLabel(emoji);
			lblEmoji.setFont(new Font(familiaEmoji, Font.PLAIN, 22));
			lblEmoji.setForeground(OSCURO);
			Dimension tam = lblEmoji.getPreferredSize();
			lblEmoji.setPreferredSize(new Dimension(tam.width + 4, tam.height + 16)); //más alto para que el emoji no se corte
			boton.add(lblEmoji, pos);
		}
		JLabel lblTexto = new JLabel(texto);
		lblTexto.setFont(new Font("Arial", Font.BOLD, 18));
		lblTexto.setForeground(OSCURO);
		boton.add(lblTexto, pos);

		boton.setContentAreaFilled(false);
		boton.setOpaque(false);
		boton.setBorderPainted(false);
		boton.setFocusPainted(false);
		boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return boton;
	}

	//Oculta el menú y registra retorno automático cuando se cierra la ventana hija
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
		if (control.verListaRecetas().isEmpty()) { //precondición del caso de uso: deben existir recetas
			Mensajes.info(this, "Todavía no hay recetas registradas.");
			return;
		}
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