package semantic;

import java.util.HashMap;
import java.util.Map;

public class SymbolTable {

    private final Map<String, Symbol> map =
        new HashMap<>();

    public void put(Symbol s) {
        map.put(s.name(), s);
    }

    public Symbol get(String name) {
        return map.get(name);
    }

    public boolean contains(String name) {
        return map.containsKey(name);
    }
}