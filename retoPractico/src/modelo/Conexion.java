package modelo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class Conexion {

    // Configura tus credenciales de MySQL aquí
    private static final String URL = "jdbc:mysql://3.234.219.169/bd_incidencias";
    private static final String USUARIO = "angel"; // Tu usuario de MySQL
    private static final String PASSWORD = "123"; // Tu contraseña de MySQL

    private Connection con = null;

    public Connection getConexion() {
        try {
            // Cargar el driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establecer la conexión
            con = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            // System.out.println("Conexión exitosa"); // Descomentar para probar

        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar el driver de MySQL.\n" + e.getMessage(), "Error Driver", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al conectar con la base de datos.\n" + e.getMessage(), "Error Conexión", JOptionPane.ERROR_MESSAGE);
        }
        return con;
    }

    // Método para cerrar la conexión (opcional pero recomendado)
    public void cerrarConexion() {
        try {
            if (con != null && !con.isClosed()) {
                con.close();
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar la conexión: " + e.getMessage());
        }
    }
}