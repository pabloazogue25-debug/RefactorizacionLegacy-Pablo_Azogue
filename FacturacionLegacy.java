/**
 * Clase Legacy del sistema de facturación.
 * ADVERTENCIA: Código con alta deuda técnica. No modificar la firma del método.
 */
public class FacturacionLegacy {

    // Método refactorizado manteniendo la firma original
    public double cT(double m, int tC, boolean dV) {
        // Cláusula de guarda: si el importe es negativo o cero, no se factura
        if (m <= 0) {
            return 0.0;
        }

        // Nombres legibles para uso interno
        double importeBase = m;
        int tipoCliente = tC;
        boolean tieneDescuentoVIPExtra = dV;

        // Caso 1: Cliente VIP
        if (tipoCliente == 1) {
            double porcentajeDescuento = tieneDescuentoVIPExtra ? 0.25 : 0.15;
            return importeBase * (1 - porcentajeDescuento);
        }

        // Caso 2: Cliente Estándar
        if (tipoCliente == 2) {
            return importeBase * (1 - 0.05);
        }

        // Caso 3: Otros clientes sin categoría/descuento
        return importeBase;
    }
}