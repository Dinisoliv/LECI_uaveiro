package measurements;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Dimension {

    private final Map<String, Integer> exponents;

    public Dimension() {

        this.exponents = new HashMap<>();
    }

    public Dimension(Map<String, Integer> exponents) {

        this.exponents = new HashMap<>(exponents);
    }

    public static Dimension base(String name) {

        Map<String, Integer> map = new HashMap<>();

        map.put(name, 1);

        return new Dimension(map);
    }

    public Dimension multiply(Dimension other) {

        Map<String, Integer> result =
            new HashMap<>(this.exponents);

        for (String k : other.exponents.keySet()) {

            result.merge(
                k,
                other.exponents.get(k),
                Integer::sum
            );
        }

        return new Dimension(result);
    }

    public Dimension divide(Dimension other) {

        Map<String, Integer> result =
            new HashMap<>(this.exponents);

        for (String k : other.exponents.keySet()) {

            result.merge(
                k,
                -other.exponents.get(k),
                Integer::sum
            );
        }

        return new Dimension(result);
    }

    public Dimension pow(int exponent) {

        Map<String, Integer> result =
            new HashMap<>();

        for (String k : exponents.keySet()) {

            result.put(
                k,
                exponents.get(k) * exponent
            );
        }

        return new Dimension(result);
    }

    public boolean compatible(Dimension other) {

        return exponents.equals(other.exponents);
    }

    public Map<String, Integer> getExponents() {

        return exponents;
    }

    @Override
    public boolean equals(Object o) {

        if (this == o) return true;

        if (!(o instanceof Dimension)) return false;

        Dimension d = (Dimension)o;

        return exponents.equals(d.exponents);
    }

    @Override
    public int hashCode() {

        return Objects.hash(exponents);
    }

    @Override
    public String toString() {

        if (exponents.isEmpty()) {
            return "adimensional";
        }

        return exponents.toString();
    }
}