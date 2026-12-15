package dictionary;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DictionaryImpl implements Dictionary {

    private final Map<String, List<String>> entries = new HashMap<>();

    @Override
    public void defineWord(String word, String definition) {
        checkWord(word);
        if (definition == null || definition.isBlank()) {
            throw new IllegalArgumentException("La definició no pot ser nul·la ni buida");
        }
        entries.computeIfAbsent(word, w -> new ArrayList<>()).add(definition);
    }

    @Override
    public List<String> getDefinitions(String word) throws NotDefinedException {
        checkWord(word);
        List<String> definitions = entries.get(word);
        if (definitions == null) {
            throw new NotDefinedException("No inclosa al diccionari: " + word);
        }
        // Còpia no modificable: qui la rep no pot alterar l'estat intern
        return Collections.unmodifiableList(new ArrayList<>(definitions));
    }

    private static void checkWord(String word) {
        if (word == null || word.isBlank()) {
            throw new IllegalArgumentException("La paraula no pot ser nul·la ni buida");
        }
    }
}
