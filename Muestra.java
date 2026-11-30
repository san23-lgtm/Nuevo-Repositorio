import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

@FunctionalInterface
interface ReglaDescuento {
    double aplicarDescuento(double total);
}

public class Main extends JFrame {

    // Configuración JDBC (ajusta URL, usuario y contraseña según tu base de datos)
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/tienda_db?useSSL=false&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "tu_password";

    private final JTextField txtMonto;
    private final JButton btnCalcular;
    private final JTextArea areaResultado;

    // Expresión lambda: si el total > $10, aplica 15% de descuento; si no, 0%
    private final ReglaDescuento reglaDescuento = total -> (total > 10.0) ? total * 0.85 : total;

    public Main(boolean conexionActiva) {
        super("Actividad Java - Descuentos y JDBC");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 340);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Entrada con JTextField y acción con JButton
        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelSuperior.setBorder(BorderFactory.createTitledBorder("Monto de compra"));

        txtMonto = new JTextField(12);
        btnCalcular = new JButton("Calcular descuento");

        panelSuperior.add(new JLabel("Total ($):"));
        panelSuperior.add(txtMonto);
        panelSuperior.add(btnCalcular);

        // Salida con JTextArea dentro de JScrollPane
        areaResultado = new JTextArea();
        areaResultado.setEditable(false);
        areaResultado.setFont(new Font("Monospaced", Font.PLAIN, 13));
        areaResultado.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        areaResultado.setText(
                "Estado inicial JDBC: " + (conexionActiva ? "Conectado" : "Sin conexión activa") + "\n"
                + "Regla activa: 15% de descuento si el total es mayor a $10.00.\n"
                + "Ingresa un monto y presiona 'Calcular descuento'."
        );

        JScrollPane scrollPane = new JScrollPane(areaResultado);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Resultado"));

        add(panelSuperior, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // ActionListener conectado a la expresión lambda
        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calcularConLambda();
            }
        };

        btnCalcular.addActionListener(listener);
        txtMonto.addActionListener(listener);
    }

    private void calcularConLambda() {
        String entrada = txtMonto.getText().trim().replace(",", ".");
        if (entrada.isEmpty()) {
            areaResultado.setText("[AVISO] Ingresa un monto numérico.");
            return;
        }

        try {
            double totalInicial = Double.parseDouble(entrada);
            if (totalInicial < 0) {
                areaResultado.setText("[AVISO] El monto no puede ser negativo.");
                return;
            }

            double totalFinal = reglaDescuento.aplicarDescuento(totalInicial);
            double ahorro = totalInicial - totalFinal;

            areaResultado.setText(String.format(
                    "Monto ingresado : $%.2f%n"
                    + "Descuento (15%%) : -$%.2f%n"
                    + "----------------------------%n"
                    + "TOTAL FINAL     : $%.2f%n",
                    totalInicial, ahorro, totalFinal
            ));
        } catch (NumberFormatException ex) {
            areaResultado.setText("[ERROR] Valor inválido: '" + txtMonto.getText().trim() + "'.");
        }
    }

    // Intento de conexión JDBC al inicio con try-with-resources y manejo específico de excepciones
    public static boolean intentarConexionJDBC() {
        try {
            Class.forName(DRIVER);
            try (Connection conn = DriverManager.getConnection(URL, USUARIO, CONTRASENA)) {
                System.out.println("[JDBC] Conexión establecida correctamente: " + (conn != null && !conn.isClosed()));
                return true;
            }
        } catch (ClassNotFoundException e) {
            System.err.println("[ERROR JDBC - DRIVER] No se encontró el driver '" + DRIVER + "'. Revisa el .jar del conector.");
            System.err.println("Detalle: " + e.getMessage());
            return false;
        } catch (SQLException e) {
            System.err.println("[ERROR JDBC - SQL] No se pudo conectar a la base de datos (" + URL + ").");
            System.err.println("Mensaje: " + e.getMessage() + " | SQLState: " + e.getSQLState() + " | Código: " + e.getErrorCode());
            return false;
        }
    }

    public static void main(String[] args) {
        boolean conectada = intentarConexionJDBC();

        SwingUtilities.invokeLater(() -> {
            Main ventana = new Main(conectada);
            ventana.setVisible(true);
        });
    }
}