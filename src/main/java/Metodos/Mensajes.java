package Metodos;

import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Mensajes {

    public static void error(String mensaje, Exception e) {

        String texto = mensaje + ".\n" + detalle(e);
        Runnable mostrar = () -> JOptionPane.showMessageDialog(null, texto, "Error", JOptionPane.ERROR_MESSAGE);

        // Las ventanas de Swing solo deben abrirse desde su propio hilo
        if (SwingUtilities.isEventDispatchThread()) {
            mostrar.run();
        } else {
            SwingUtilities.invokeLater(mostrar);
        }
    }

    private static String detalle(Exception e) {

        // Los codigos SQLState que empiezan con 08 son fallos de conexion
        if (e instanceof SQLException sql && sql.getSQLState() != null && sql.getSQLState().startsWith("08")) {
            return "No hay conexión con la base de datos. Verifique que MySQL esté iniciado.";
        }
        return "Detalle: " + e.getMessage();
    }
}
