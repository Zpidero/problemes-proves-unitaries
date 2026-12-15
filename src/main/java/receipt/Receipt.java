package receipt;

import java.math.BigDecimal;

public class Receipt {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private BigDecimal total = BigDecimal.ZERO;
    private boolean closed = false;

    public void addLine(BigDecimal pricePerUnit, int numUnits) throws IsClosedException {
        checkOpen();
        if (pricePerUnit == null || pricePerUnit.signum() < 0) {
            throw new IllegalArgumentException("El preu unitari no pot ser nul ni negatiu");
        }
        if (numUnits <= 0) {
            throw new IllegalArgumentException("El nombre d'unitats ha de ser positiu");
        }
        total = total.add(pricePerUnit.multiply(BigDecimal.valueOf(numUnits)));
    }

    public void addTaxes(BigDecimal percent) throws IsClosedException {
        checkOpen();
        if (percent == null || percent.signum() < 0) {
            throw new IllegalArgumentException("El percentatge no pot ser nul ni negatiu");
        }
        total = total.add(total.multiply(percent).divide(HUNDRED));
        closed = true;
    }

    public BigDecimal getTotal() {
        return total;
    }

    private void checkOpen() throws IsClosedException {
        if (closed) {
            throw new IsClosedException("El rebut ja està tancat");
        }
    }
}
