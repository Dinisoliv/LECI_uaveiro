package measurements;

public class UnitInfo {

    private final String name;

    private final String symbol;

    private final Dimension dimension;

    private final double factor;

    public UnitInfo(
        String name,
        String symbol,
        Dimension dimension,
        double factor
    ) {

        this.name = name;

        this.symbol = symbol;

        this.dimension = dimension;

        this.factor = factor;
    }

    public String getName() {
        return name;
    }

    public String getSymbol() {
        return symbol;
    }

    public Dimension getDimension() {
        return dimension;
    }

    public double getFactor() {
        return factor;
    }

    @Override
    public String toString() {

        return name + " (" + symbol + ")";
    }
}