package dictionary;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DictionaryImplTest {

    private Dictionary dictionary;

    @BeforeEach
    void setUp() {
        dictionary = new DictionaryImpl();
    }

    // --- Diccionari buit ---

    @Test
    void emptyDictionaryThrowsNotDefined() {
        assertThrows(NotDefinedException.class, () -> dictionary.getDefinitions("casa"));
    }

    // --- Una paraula, una definició ---

    @Test
    void wordWithOneDefinition() throws NotDefinedException {
        dictionary.defineWord("casa", "Edifici per habitar");
        assertEquals(List.of("Edifici per habitar"), dictionary.getDefinitions("casa"));
    }

    // --- Una paraula, diverses definicions (s'afegeixen, en ordre) ---

    @Test
    void wordWithSeveralDefinitionsKeepsAllInOrder() throws NotDefinedException {
        dictionary.defineWord("banc", "Seient per a diverses persones");
        dictionary.defineWord("banc", "Entitat financera");
        dictionary.defineWord("banc", "Conjunt de peixos");
        assertEquals(List.of("Seient per a diverses persones", "Entitat financera", "Conjunt de peixos"),
                dictionary.getDefinitions("banc"));
    }

    @Test
    void sameDefinitionTwiceIsStoredTwice() throws NotDefinedException {
        // L'especificació diu "afegeix una definició a les existents": no elimina duplicats
        dictionary.defineWord("gat", "Animal felí");
        dictionary.defineWord("gat", "Animal felí");
        assertEquals(List.of("Animal felí", "Animal felí"), dictionary.getDefinitions("gat"));
    }

    // --- Diverses paraules: no es barregen ---

    @Test
    void differentWordsAreIndependent() throws NotDefinedException {
        dictionary.defineWord("casa", "Edifici per habitar");
        dictionary.defineWord("cotxe", "Vehicle de quatre rodes");
        assertEquals(List.of("Edifici per habitar"), dictionary.getDefinitions("casa"));
        assertEquals(List.of("Vehicle de quatre rodes"), dictionary.getDefinitions("cotxe"));
    }

    @Test
    void undefinedWordThrowsEvenIfOthersExist() {
        dictionary.defineWord("casa", "Edifici per habitar");
        NotDefinedException e = assertThrows(NotDefinedException.class,
                () -> dictionary.getDefinitions("cotxe"));
        assertTrue(e.getMessage().contains("cotxe"));
    }

    @Test
    void wordsAreCaseSensitive() {
        dictionary.defineWord("casa", "Edifici per habitar");
        assertThrows(NotDefinedException.class, () -> dictionary.getDefinitions("Casa"));
    }

    // --- Encapsulació: la llista retornada no altera el diccionari ---

    @Test
    void returnedListCannotModifyDictionary() throws NotDefinedException {
        dictionary.defineWord("casa", "Edifici per habitar");
        List<String> definitions = dictionary.getDefinitions("casa");
        assertThrows(UnsupportedOperationException.class, () -> definitions.add("Una altra"));
        assertEquals(List.of("Edifici per habitar"), dictionary.getDefinitions("casa"));
    }

    @Test
    void returnedListIsASnapshot() throws NotDefinedException {
        dictionary.defineWord("casa", "Edifici per habitar");
        List<String> before = dictionary.getDefinitions("casa");
        dictionary.defineWord("casa", "Llar, família");
        assertEquals(1, before.size());
        assertEquals(2, dictionary.getDefinitions("casa").size());
    }

    // --- Arguments invàlids (l'altra excepció que convé definir) ---

    @Test
    void nullWordIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> dictionary.defineWord(null, "Definició"));
        assertThrows(IllegalArgumentException.class, () -> dictionary.getDefinitions(null));
    }

    @Test
    void emptyWordIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> dictionary.defineWord("", "Definició"));
        assertThrows(IllegalArgumentException.class, () -> dictionary.defineWord("   ", "Definició"));
        assertThrows(IllegalArgumentException.class, () -> dictionary.getDefinitions(""));
    }

    @Test
    void nullOrEmptyDefinitionIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> dictionary.defineWord("casa", null));
        assertThrows(IllegalArgumentException.class, () -> dictionary.defineWord("casa", ""));
        // I la paraula no ha quedat definida
        assertThrows(NotDefinedException.class, () -> dictionary.getDefinitions("casa"));
    }
}
