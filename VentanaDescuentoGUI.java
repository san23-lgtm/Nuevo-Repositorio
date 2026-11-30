import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class VentanaDescuentoGUI extends JFrame {

    private final JTextField txtMonto;
    private final JButton btnCalcular;
    private final JTextArea areaResultado;

    // Lógica lambda: si el monto es > $10, aplica 15% de descuento; si no, 0%
    private final ReglaDescuento reglaDescuento = total -> (total > 10.0) ? total * 0.85 : total;

    public VentanaDescuentoGUI() {
        super("Calculadora de Descuentos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 320);
        setLocationRelativeTo(null); // Centra la ventana en pantalla
        setLayout(new BorderLayout(10, 10));

        // 1. Panel superior: entrada con JTextField y acción con JButton
        JPanel panelEntrada = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelEntrada.setBorder(BorderFactory.createTitledBorder("Ingresar monto"));

        JLabel lblMonto = new JLabel("Monto ($):");
        txtMonto = new JTextField(12);
        btnCalcular = new JButton("Calcular total");

        panelEntrada.add(lblMonto);
        panelEntrada.add(txtMonto);
        panelEntrada.add(btnCalcular);

        // 2. Área central: JTextArea dentro de JScrollPane para mostrar el resultado
        areaResultado = new JTextArea();
        areaResultado.setEditable(false);
        areaResultado.setFont(new Font("Monospaced", Font.PLAIN, 13));
        areaResultado.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        areaResultado.setText("Ingresa un monto y haz clic en 'Calcular total'.\n"
                + "Regla activa: 15% de descuento si el monto es mayor a $10.00.");

        JScrollPane scrollPane = new JScrollPane(areaResultado);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Detalle y resultado final"));

        add(panelEntrada, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // 3. Implementación explícita de ActionListener conectada con la lambda
        ActionListener listenerCalculo = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                procesarCalculo();
            }
        };

        btnCalcular.addActionListener(listenerCalculo);
        txtMonto.addActionListener(listenerCalculo); // Permite calcular presionando Enter
    }

    private void procesarCalculo() {
        String textoIngresado = txtMonto.getText().trim().replace(",", ".");

        if (textoIngresado.isEmpty()) {
            mostrarError("Por favor, ingresa un monto numérico antes de calcular.");
            return;
        }

        try {
            double montoOriginal = Double.parseDouble(textoIngresado);

            if (montoOriginal < 0) {
                mostrarError("El monto no puede ser negativo.");
                return;
            }

            // Se ejecuta la expresión lambda a través de ReglaDescuento
            double montoFinal = reglaDescuento.aplicarDescuento(montoOriginal);
            double ahorro = montoOriginal - montoFinal;
            boolean aplicoDescuento = montoOriginal > 10.0;

            String reporte = String.format(
                    "Monto ingresado : $%.2f%n"
                    + "Condición (> $10): %s%n"
                    + "Descuento (15%%) : -$%.2f%n"
                    + "--------------------------------%n"
                    + "TOTAL FINAL     : $%.2f%n",
                    montoOriginal,
                    aplicoDescuento ? "Sí (15% aplicado)" : "No (0% aplicado)",
                    ahorro,
                    montoFinal
            );

            areaResultado.setText(reporte);
            txtMonto.selectAll();
            txtMonto.requestFocusInWindow();

        } catch (NumberFormatException ex) {
            mostrarError("Entrada inválida: '" + txtMonto.getText().trim() + "' no es un número válido.");
        }
    }

    private void mostrarError(String mensaje) {
        areaResultado.setText("[ERROR] " + mensaje + "\nIntenta nuevamente con un valor como 25.00 o 8.50.");
        txtMonto.requestFocusInWindow();
    }

    public static void main(String[] args) {
        // SwingUtilities.invokeLater garantiza que la GUI se cree en el Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            VentanaDescuentoGUI ventana = new VentanaDescuentoGUI();
            ventana.setVisible(true);
        });
    }
}