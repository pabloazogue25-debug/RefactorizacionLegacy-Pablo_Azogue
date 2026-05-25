import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Batería de pruebas unitarias para asegurar la refactorización.
 */
public class FacturacionLegacyTest {

    private FacturacionLegacy facturacion;

    @BeforeEach
    public void setUp() {
        facturacion = new FacturacionLegacy();
    }

    @Test
    public void testClienteVipConDescuentoExtra() {
        // Tipo 1 (VIP), Descuento Extra true -> 25% desc. de 100 = 75
        double resultado = facturacion.cT(100.0, 1, true);
        assertEquals(75.0, resultado, 0.001, "Fallo: El cliente VIP con descuento extra debe pagar 75.0");
    }

    @Test
    public void testClienteVipSinDescuentoExtra() {
        // Tipo 1 (VIP), Descuento Extra false -> 15% desc. de 100 = 85
        double resultado = facturacion.cT(100.0, 1, false);
        assertEquals(85.0, resultado, 0.001, "Fallo: El cliente VIP sin descuento extra debe pagar 85.0");
    }

    @Test
    public void testClienteEstandar() {
        // Tipo 2 (Estándar) -> 5% desc. de 100 = 95
        double resultado = facturacion.cT(100.0, 2, false);
        assertEquals(95.0, resultado, 0.001, "Fallo: El cliente estándar debe tener un 5% de descuento");
    }

    @Test
    public void testClienteSinCategoria() {
        // Tipo 3 (U otro) -> Sin descuento = 100
        double resultado = facturacion.cT(100.0, 3, false);
        assertEquals(100.0, resultado, 0.001, "Fallo: Clientes sin categoría no reciben descuentos");
    }

    @Test
    public void testImporteNegativoOCero() {
        // Importe <= 0 -> Debe devolver siempre 0
        assertEquals(0.0, facturacion.cT(-50.0, 1, true), 0.001);
        assertEquals(0.0, facturacion.cT(0.0, 2, false), 0.001);
    }
}