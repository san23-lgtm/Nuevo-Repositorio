public class Main {
    public static void main(String[] args) {
        ReglaDescuento descuentoPorMonto = total -> (total > 10.0) ? total * 0.85 : total;

        double compra1 = 25.0;
        double compra2 = 8.0;

        System.out.println("Total 1 con descuento: $" + descuentoPorMonto.aplicarDescuento(compra1));
        System.out.println("Total 2 con descuento: $" + descuentoPorMonto.aplicarDescuento(compra2));
    }
}