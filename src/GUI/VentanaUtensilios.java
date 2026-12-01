
package GUI;

import Control.ControlRecetas;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
// [NUEVO] Importaciones para cierre seguro y borrador en memoria
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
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

public class VentanaUtensilios extends JFrame {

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

	// [NUEVO] Botones explícitos de Guardar y Cancelar + estado del borrador
	private JButton botonGuardar;
	private JButton botonCancelar;
	private List<Utensilio> borradorUtensilios;
	private boolean cambiosPendientes;

	public VentanaUtensilios(ControlRecetas control) {
		this.control = control;
		setTitle("Utensilios");
		setSize(640, 460);
		// [NUEVO] Bloquea cierre accidental con la X si hay cambios sin guardar
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		setLocationRelativeTo(null);
		crearInterfaz();
		configurarBotones();
		cargarBorradorDesdeControl(); // [NUEVO] Carga copia temporal para editar en borrador
		actualizarLista();
		configurarCierreSeguro(); // [NUEVO]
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

		// [NUEVO] Botones Guardar y Cancelar para confirmar o descartar el borrador
		botonGuardar = new JButton("Guardar");
		botonCancelar = new JButton("Cancelar");
		botonVolver = new JButton("Volver");

		JLabel header = new JLabel("Administrador de tus Utensilios", SwingConstants.CENTER);
		header.setFont(new Font("SansSerif", Font.BOLD, 20));
		header.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
		add(header, BorderLayout.NORTH);

		panelBotones.add(botonAgregar);
		panelBotones.add(botonEditar);
		panelBotones.add(botonEliminar);
		panelBotones.add(botonDisponible);
		panelBotones.add(botonGuardar);   // [NUEVO]
		panelBotones.add(botonCancelar);  // [NUEVO]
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
		estilizarBoton(botonGuardar);   // [NUEVO]
		estilizarBoton(botonCancelar);  // [NUEVO]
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

	// [NUEVO] Crea copias temporales para trabajar en borrador sin mutar ControlRecetas aún
	private void cargarBorradorDesdeControl() {
		borradorUtensilios = new ArrayList<>();
		if (control != null && control.verListaUtensilios() != null) {
			for (Utensilio original : control.verListaUtensilios()) {
				if (original != null) {
					Utensilio copia = new Utensilio(original.getNombre());
					if (Boolean.TRUE.equals(original.getDisponible()) != Boolean.TRUE.equals(copia.getDisponible())) {
						copia.setDisponible();
					}
					borradorUtensilios.add(copia);
				}
			}
		}
		cambiosPendientes = false;
	}

	// [NUEVO] Pinta la lista visual desde el borrador en memoria
	public void actualizarLista() {
		modeloLista.clear();
		if (borradorUtensilios == null) {
			return;
		}
		for (Utensilio u : borradorUtensilios) {
			String estado;
			if (u.getDisponible()) {
				estado = "Disponible";
			} else {
				estado = "No Disponible";
			}
			modeloLista.addElement(u.getNombre() + " - " + estado);
		}
	}

	private void configurarBotones() {
		botonAgregar.addActionListener(e -> Agregar());
		botonEditar.addActionListener(e -> Editar());
		botonEliminar.addActionListener(e -> Eliminar());
		botonDisponible.addActionListener(e -> CambiarDisponible());
		botonGuardar.addActionListener(e -> guardarCambios());     // [NUEVO]
		botonCancelar.addActionListener(e -> cancelarCambios());   // [NUEVO]
		botonVolver.addActionListener(e -> intentarSalir());        // [NUEVO]
	}

	// [NUEVO] Impide cerrar por la X si hay cambios sin guardar o cancelar
	private void configurarCierreSeguro() {
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				intentarSalir();
			}
		});
	}

	// [NUEVO] Bloquea la salida en silencio si hay edición pendiente
	private void intentarSalir() {
		if (!cambiosPendientes) {
			dispose();
			return;
		}
		boolean descartarYSalir = Mensajes.confirmar(
				this,
				"Tienes cambios en utensilios sin guardar.\n"
				+ "Usa 'Guardar' para conservarlos o 'Cancelar' para descartarlos.\n"
				+ "¿Deseas descartar los cambios y salir?"
		);
		if (descartarYSalir) {
			cargarBorradorDesdeControl();
			actualizarLista();
			dispose();
		}
	}

	// [NUEVO] Descarta el borrador y vuelve al estado actual de ControlRecetas
	private void cancelarCambios() {
		if (!cambiosPendientes) {
			dispose();
			return;
		}
		boolean confirmarDescarte = Mensajes.confirmar(
				this,
				"¿Deseas descartar todos los cambios realizados en el borrador?"
		);
		if (confirmarDescarte) {
			cargarBorradorDesdeControl();
			actualizarLista();
			Mensajes.info(this, "Cambios descartados.");
		}
	}

	// [NUEVO] Aplica el borrador a ControlRecetas de una sola vez al pulsar Guardar
	private void guardarCambios() {
		if (control == null) {
			return;
		}
		try {
			List<Utensilio> actuales = new ArrayList<>(control.verListaUtensilios());

			// 1. Agrega nuevos o sincroniza nombre/disponibilidad en existentes
			for (Utensilio itemBorrador : borradorUtensilios) {
				String nombreLimpio = itemBorrador.getNombre().trim();
				int idxExistente = -1;
				for (int i = 0; i < actuales.size(); i++) {
					Utensilio act = actuales.get(i);
					if (act.getNombre() != null && act.getNombre().trim().equalsIgnoreCase(nombreLimpio)) {
						idxExistente = i;
						break;
					}
				}
				if (idxExistente >= 0) {
					Utensilio act = actuales.get(idxExistente);
					if (!nombreLimpio.equals(act.getNombre())) {
						control.editUtensilio(idxExistente, nombreLimpio);
					}
					if (Boolean.TRUE.equals(act.getDisponible()) != Boolean.TRUE.equals(itemBorrador.getDisponible())) {
					    control.marcarDisponibleUtensilio(idxExistente);
					}
				} else {
					control.addUtensilio(nombreLimpio);
				}
			}

			// 2. Elimina los que ya no están en el borrador
			for (int i = actuales.size() - 1; i >= 0; i--) {
				Utensilio act = actuales.get(i);
				boolean sigueEnBorrador = false;
				for (Utensilio itemBorrador : borradorUtensilios) {
					if (act.getNombre() != null && itemBorrador.getNombre() != null
							&& act.getNombre().trim().equalsIgnoreCase(itemBorrador.getNombre().trim())) {
						sigueEnBorrador = true;
						break;
					}
				}
				if (!sigueEnBorrador) {
					control.eliminarUtensilio(i);
				}
			}

			cargarBorradorDesdeControl();
			actualizarLista();
			Mensajes.info(this, "Utensilios guardados correctamente.");
		} catch (Exception e) {
			Mensajes.error(this, e.getMessage());
		}
	}

	// [NUEVO] Edita sobre el borrador en memoria sin guardar aún en ControlRecetas
	private void Editar() {
		if (borradorUtensilios == null) {
			return;
		}

		int pos = listaUtensilios.getSelectedIndex();
		if (pos < 0 || pos >= borradorUtensilios.size()) {
			JOptionPane.showMessageDialog(this, "Seleccione un Utensilio de la Lista", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		String nombre = JOptionPane.showInputDialog(this, "Escriba el nuevo nombre del utensilio", "Editar Utensilio", JOptionPane.PLAIN_MESSAGE);
		if (nombre == null) {
			return;
		}
		String limpio = nombre.trim();
		if (limpio.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Nombre no valido", "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}
		for (int i = 0; i < borradorUtensilios.size(); i++) {
			if (i != pos && borradorUtensilios.get(i).getNombre().trim().equalsIgnoreCase(limpio)) {
				JOptionPane.showMessageDialog(this, "El utensilio ya existe", "Error", JOptionPane.ERROR_MESSAGE);
				return;
			}
		}
		borradorUtensilios.get(pos).setNombre(limpio);
		cambiosPendientes = true;
		actualizarLista();
	}

	// [NUEVO] Elimina del borrador en memoria sin guardar aún en ControlRecetas
	private void Eliminar() {
		if (borradorUtensilios == null) {
			return;
		}

		int pos = listaUtensilios.getSelectedIndex();
		if (pos < 0 || pos >= borradorUtensilios.size()) {
			JOptionPane.showMessageDialog(this, "Seleccione un Utensilio de la Lista", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		borradorUtensilios.remove(pos);
		cambiosPendientes = true;
		actualizarLista();
	}

	// [NUEVO] Cambia disponibilidad en el borrador sin guardar aún en ControlRecetas
	private void CambiarDisponible() {
		if (borradorUtensilios == null) {
			return;
		}

		int pos = listaUtensilios.getSelectedIndex();
		if (pos < 0 || pos >= borradorUtensilios.size()) {
			JOptionPane.showMessageDialog(this, "Seleccione un Utensilio de la Lista", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}
		borradorUtensilios.get(pos).setDisponible();
		cambiosPendientes = true;
		actualizarLista();
	}

	// [NUEVO] Agrega al borrador en memoria sin guardar aún en ControlRecetas
	private void Agregar() {
		if (borradorUtensilios == null) {
			return;
		}
		String nombre = JOptionPane.showInputDialog(this, "Escriba el nombre del Utensilio", "Agregar Utensilio", JOptionPane.PLAIN_MESSAGE);
		if (nombre == null) {
			return;
		}
		String limpio = nombre.trim();
		if (limpio.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Nombre no valido", "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}
		for (Utensilio u : borradorUtensilios) {
			if (u.getNombre() != null && u.getNombre().trim().equalsIgnoreCase(limpio)) {
				JOptionPane.showMessageDialog(this, "El utensilio ya existe", "Error", JOptionPane.ERROR_MESSAGE);
				return;
			}
		}
		borradorUtensilios.add(new Utensilio(limpio));
		cambiosPendientes = true;
		actualizarLista();
	}
}
