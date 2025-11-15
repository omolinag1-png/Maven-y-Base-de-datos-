import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    // Reemplaza estos datos con los de tu propia configuración
    private static final String URL = "jdbc:mysql://localhost:3306/nombre_tu_base";
    private static final String USUARIO = "root";
    private static final String CLAVE = "2003";



    /**
     * Establece y retorna una conexión a la base de datos.
     * @return Objeto Connection.
     * @throws SQLException Si ocurre un error de conexión.
     */
    public static Connection obtenerConexion() throws SQLException {
        try {
            // Cargar el driver JDBC (necesario en versiones antiguas, buena práctica en todas)
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (ClassNotFoundException e) {
            System.err.println("Error: Driver de la base de datos no encontrado.");
            throw new SQLException("Fallo al cargar el driverJDBC",e);
}
    }
}
