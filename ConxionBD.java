import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // Ajusta estos valores según tu motor de base de datos (MySQL, PostgreSQL, etc.)
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/tienda_db?useSSL=false&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "tu_password";

    public static boolean probarConexionAlInicio() {
        try {
            // 1. Cargar explícitamente la clase del driver JDBC
            Class.forName(DRIVER);

            // 2. try-with-resources: cierra automáticamente la Connection al salir del bloque
            try (Connection conn = DriverManager.getConnection(URL, USUARIO, CONTRASENA)) {
                boolean valida = conn != null && !conn.isClosed();
                if (valida) {
                    System.out.println("[OK] Conexión JDBC establecida correctamente con la base de datos.");
                }
                return valida;
            }

        } catch (ClassNotFoundException e) {
            System.err.println("[ERROR - DRIVER NO ENCONTRADO] No se pudo cargar la clase '" + DRIVER + "'. "
                    + "Verifica que el archivo .jar del conector JDBC esté en el classpath o dependencias del proyecto.");
            System.err.println("Detalle técnico: " + e.getMessage());
            return false;

        } catch (SQLException e) {
            System.err.println("[ERROR - SQL / CONEXIÓN] Falló la conexión a la base de datos.");
            System.err.println("URL intentada: " + URL);
            System.err.println("Mensaje: " + e.getMessage());
            System.err.println("Código de error (VendorCode): " + e.getErrorCode() + " | SQLState: " + e.getSQLState());
            return false;
        }
    }
}