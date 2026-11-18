package semantic;

public abstract class Symbol {

    protected final String name;
    protected final Type type;

    protected Symbol(
        String name,
        Type type
    ) {
        this.name = name;
        this.type = type;
    }

    public String name() {
        return name;
    }

    public Type type() {
        return type;
    }
}