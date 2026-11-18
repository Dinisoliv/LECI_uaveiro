package measurements;

public class Value {

    private final String type;

    private final double val;

    private final String strVal;

    private java.util.List<Value> listVal;

    public Value(String type, double val) {

        this.type = type;
        this.val = val;
        this.strVal = null;
    }

    public Value(String type, String strVal) {

        this.type = type;
        this.strVal = strVal;
        this.val = 0.0;
    }

    public Value(
        String type,
        java.util.List<Value> listVal
        ) {

        this.type = type;
        this.listVal = listVal;
        this.val = 0.0;
        this.strVal = null;
        }

    public java.util.List<Value> getListVal() {
        return listVal;
    }

    public boolean isList() {
        return type.startsWith("list");
    }
    public String getType() {
        return type;
    }

    public double getVal() {
        return val;
    }

    public String getStrVal() {
        return strVal;
    }

    public boolean isInteger() {
        return type.equals("integer");
    }

    public boolean isReal() {
        return type.equals("real");
    }

    public boolean isString() {
        return type.equals("string");
    }

    public boolean isBoolean() {
        return type.equals("boolean");
    }

    public boolean isScalar() {
        return isInteger() || isReal();
    }

    public boolean asBoolean() {
        return val != 0.0;
    }

    public boolean compatible(Value other) {

        boolean thisScalar =
            isInteger() ||
            isReal() ||
            isString() ||
            isBoolean();

        boolean otherScalar =
            other.isInteger() ||
            other.isReal() ||
            other.isString() ||
            other.isBoolean();

        if (thisScalar && otherScalar) {
            return true;
        }

        if (thisScalar || otherScalar) {
            return false;
        }

        return type.equals(other.type);
    }

    public boolean assignableTo(String targetType) {

        if (
            targetType.equals("integer") ||
            targetType.equals("real") ||
            targetType.equals("string") ||
            targetType.equals("boolean")
        ) {
            return true;
        }

        return type.equals(targetType);
    }

    public Value add(Value other) {

        return new Value(
            promoteType(other),
            this.val + other.val
        );
    }

    public Value sub(Value other) {

        return new Value(
            promoteType(other),
            this.val - other.val
        );
    }

    public Value mul(Value other) {

        return new Value(
            promoteType(other),
            this.val * other.val
        );
    }

    public Value div(Value other) {

        return new Value(
            "real",
            this.val / other.val
        );
    }

 public Value quo(Value other) {
    return new Value(
        "integer",
        (double)((long)this.val / (long)other.val)  // ← integer division
    );
}

  public Value rem(Value other) {
    return new Value(
        "integer",
        (double)((long)this.val % (long)other.val)  // ← remainder, correct
    );
}

    public Value pow(Value other) {

        return new Value(
            "real",
            Math.pow(this.val, other.val)
        );
    }

    public Value negate() {

        return new Value(type, -val);
    }

    public Value eq(Value other) {
        return boolVal(compareWith(other) == 0);
    }

    public Value neq(Value other) {
        return boolVal(compareWith(other) != 0);
    }

    public Value lt(Value other) {
        return boolVal(compareWith(other) < 0);
    }

    public Value gt(Value other) {
        return boolVal(compareWith(other) > 0);
    }

    public Value le(Value other) {
        return boolVal(compareWith(other) <= 0);
    }

    public Value ge(Value other) {
        return boolVal(compareWith(other) >= 0);
    }

    public Value and(Value other) {

        return boolVal(
            this.asBoolean() && other.asBoolean()
        );
    }

    public Value or(Value other) {

        return boolVal(
            this.asBoolean() || other.asBoolean()
        );
    }

    public Value not() {

        return boolVal(!this.asBoolean());
    }

    @Override
    public String toString() {

        if (isList()) {
            return listVal.toString();
        }

        switch (type) {

            case "string":
                return strVal;

            case "integer":
                return String.valueOf((long)val);

            case "boolean":
                return val != 0.0 ? "true" : "false";

            default:

                if (val == Math.floor(val)) {
                    return String.valueOf((long)val);
                }

                return String.valueOf(val);
        }
    }

    private String promoteType(Value other) {

        if (
            this.type.equals("real") ||
            other.type.equals("real")
        ) {
            return "real";
        }

        return this.type;
    }

    private int compareWith(Value other) {

        if (isString() && other.isString()) {

            return strVal.compareTo(other.strVal);
        }

        return Double.compare(this.val, other.val);
    }

    private static Value boolVal(boolean b) {

        return new Value(
            "boolean",
            b ? 1.0 : 0.0
        );
    }
}