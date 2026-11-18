package measurements;

public class Fraction {

    private long numerator;

    private long denominator;

    public Fraction(long numerator, long denominator) {

        if (denominator == 0) {
            throw new ArithmeticException(
                "Division by zero"
            );
        }

        long gcd = gcd(
            Math.abs(numerator),
            Math.abs(denominator)
        );

        this.numerator = numerator / gcd;

        this.denominator = denominator / gcd;

        if (this.denominator < 0) {

            this.numerator *= -1;
            this.denominator *= -1;
        }
    }

    public Fraction(long value) {

        this(value, 1);
    }

    public Fraction add(Fraction other) {

        return new Fraction(
            numerator * other.denominator +
            other.numerator * denominator,

            denominator * other.denominator
        );
    }

    public Fraction subtract(Fraction other) {

        return new Fraction(
            numerator * other.denominator -
            other.numerator * denominator,

            denominator * other.denominator
        );
    }

    public Fraction multiply(Fraction other) {

        return new Fraction(
            numerator * other.numerator,
            denominator * other.denominator
        );
    }

    public Fraction divide(Fraction other) {

        return new Fraction(
            numerator * other.denominator,
            denominator * other.numerator
        );
    }

    public double toDouble() {

        return (double)numerator / denominator;
    }

    @Override
    public String toString() {

        if (denominator == 1) {
            return String.valueOf(numerator);
        }

        return numerator + "/" + denominator;
    }

    private long gcd(long a, long b) {

        while (b != 0) {

            long t = b;

            b = a % b;

            a = t;
        }

        return a;
    }
}