package semantic;

import measurements.Dimension;

public class DimensionalType extends Type {

    private final Dimension dimension;

    public DimensionalType(
        String name,
        Dimension dimension
    ) {
        super(name);
        this.dimension = dimension;
    }

    public Dimension dimension() {
        return dimension;
    }

    @Override
    public boolean subtype(Type other) {

        if (!(other instanceof DimensionalType d))
            return false;

        return dimension.compatible(
            d.dimension()
        );
    }
}