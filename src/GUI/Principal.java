package GUI;

import Control.ControlRecetas;
import javax.swing.SwingUtilities;

public class Principal {

    public static void main(String[] args) {
	ControlRecetas.getInstance(); // al iniciar se cargan los datos guardados en datos.dat
	SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}