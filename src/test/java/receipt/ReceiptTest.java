package receipt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ReceiptTest {

    private Receipt receipt;

    @BeforeEach
    void setUp() {
        receipt = new Receipt();
    }

    /** BigDecimal.equals té en compte l'escala (2.0 != 2.00); comparem per valor. */
    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                () -> "S'esperava " + expected + " però s'ha obtingut " + actual);
    }

    // --- Rebut buit ---

    @Test
    void newReceiptTotalIsZero() {
        assertAmount("0", receipt.getTotal());
    }

    @Test
    void emptyReceiptWithTaxesIsZero() throws IsClosedException {
        receipt.addTaxes(new BigDecimal("21"));
        assertAmount("0", receipt.getTotal());
    }

    // --- addLine ---

    @Test
    void oneLineOneUnit() throws IsClosedException {
        receipt.addLine(new BigDecimal("10.50"), 1);
        assertAmount("10.50", receipt.getTotal());
    }

    @Test
    void oneLineSeveralUnits() throws IsClosedException {
        receipt.addLine(new BigDecimal("2.25"), 4);
        assertAmount("9.00", receipt.getTotal());
    }

    @Test
    void severalLinesAreAdded() throws IsClosedException {
        receipt.addLine(new BigDecimal("1.10"), 3);   // 3.30
        receipt.addLine(new BigDecimal("5.00"), 2);   // 10.00
        receipt.addLine(new BigDecimal("0.99"), 1);   // 0.99
        assertAmount("14.29", receipt.getTotal());
    }

    @Test
    void freeProductDoesNotChangeTotal() throws IsClosedException {
        receipt.addLine(new BigDecimal("3.00"), 1);
        receipt.addLine(BigDecimal.ZERO, 5);
        assertAmount("3.00", receipt.getTotal());
    }

    @Test
    void decimalPricesHaveNoRoundingErrors() throws IsClosedException {
        // Amb double, 0.1 * 3 = 0.30000000000000004
        receipt.addLine(new BigDecimal("0.10"), 3);
        assertAmount("0.30", receipt.getTotal());
    }

    // --- getTotal es pot cridar en qualsevol moment ---

    @Test
    void getTotalCanBeCalledAtAnyMoment() throws IsClosedException {
        receipt.addLine(new BigDecimal("10"), 1);
        assertAmount("10", receipt.getTotal());
        receipt.addLine(new BigDecimal("20"), 1);
        assertAmount("30", receipt.getTotal());
        receipt.addTaxes(new BigDecimal("10"));
        assertAmount("33", receipt.getTotal());
        assertAmount("33", receipt.getTotal());   // idempotent
    }

    // --- addTaxes ---

    @Test
    void taxesAreAppliedAsPercentage() throws IsClosedException {
        receipt.addLine(new BigDecimal("100.00"), 1);
        receipt.addTaxes(new BigDecimal("21"));
        assertAmount("121.00", receipt.getTotal());
    }

    @Test
    void taxesApplyToTheWholeReceipt() throws IsClosedException {
        receipt.addLine(new BigDecimal("10.00"), 2);  // 20
        receipt.addLine(new BigDecimal("5.00"), 6);   // 30
        receipt.addTaxes(new BigDecimal("10"));       // 50 * 1.10
        assertAmount("55.00", receipt.getTotal());
    }

    @Test
    void zeroTaxesKeepsTotal() throws IsClosedException {
        receipt.addLine(new BigDecimal("42.00"), 1);
        receipt.addTaxes(BigDecimal.ZERO);
        assertAmount("42.00", receipt.getTotal());
    }

    @Test
    void decimalTaxPercentage() throws IsClosedException {
        receipt.addLine(new BigDecimal("200.00"), 1);
        receipt.addTaxes(new BigDecimal("4.5"));
        assertAmount("209.00", receipt.getTotal());
    }

    // --- Rebut tancat: IsClosedException ---

    @Test
    void addLineAfterTaxesThrows() throws IsClosedException {
        receipt.addLine(new BigDecimal("10.00"), 1);
        receipt.addTaxes(new BigDecimal("21"));
        assertThrows(IsClosedException.class, () -> receipt.addLine(new BigDecimal("5.00"), 1));
    }

    @Test
    void addTaxesTwiceThrows() throws IsClosedException {
        receipt.addLine(new BigDecimal("10.00"), 1);
        receipt.addTaxes(new BigDecimal("21"));
        assertThrows(IsClosedException.class, () -> receipt.addTaxes(new BigDecimal("21")));
    }

    @Test
    void failedOperationsOnClosedReceiptDoNotChangeTotal() throws IsClosedException {
        receipt.addLine(new BigDecimal("100.00"), 1);
        receipt.addTaxes(new BigDecimal("21"));
        assertThrows(IsClosedException.class, () -> receipt.addLine(new BigDecimal("5.00"), 1));
        assertThrows(IsClosedException.class, () -> receipt.addTaxes(new BigDecimal("10")));
        assertAmount("121.00", receipt.getTotal());
    }

    @Test
    void emptyReceiptIsClosedAfterTaxes() throws IsClosedException {
        receipt.addTaxes(new BigDecimal("21"));
        assertThrows(IsClosedException.class, () -> receipt.addLine(new BigDecimal("1.00"), 1));
    }

    // --- Arguments invàlids ---

    @Test
    void negativePriceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> receipt.addLine(new BigDecimal("-1.00"), 1));
        assertAmount("0", receipt.getTotal());
    }

    @Test
    void nullPriceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> receipt.addLine(null, 1));
    }

    @Test
    void zeroOrNegativeUnitsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> receipt.addLine(new BigDecimal("1.00"), 0));
        assertThrows(IllegalArgumentException.class, () -> receipt.addLine(new BigDecimal("1.00"), -3));
        assertAmount("0", receipt.getTotal());
    }

    @Test
    void negativeOrNullTaxesAreRejectedAndReceiptStaysOpen() throws IsClosedException {
        receipt.addLine(new BigDecimal("10.00"), 1);
        assertThrows(IllegalArgumentException.class, () -> receipt.addTaxes(new BigDecimal("-5")));
        assertThrows(IllegalArgumentException.class, () -> receipt.addTaxes(null));
        // El rebut segueix obert: es pot afegir una línia
        receipt.addLine(new BigDecimal("5.00"), 1);
        assertAmount("15.00", receipt.getTotal());
    }
}
