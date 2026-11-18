package semantic;

public class SemanticError {

    private final int line;

    private final String message;

    public SemanticError(
        int line,
        String message
    ) {
        this.line = line;
        this.message = message;
    }

    @Override
    public String toString() {

        return "Line "
            + line
            + ": "
            + message;
    }
}