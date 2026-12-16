package operation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PseudoCodeTest {

    @Test
    void factoryAndGettersReturnExpectedValues() {
        PseudoCode code = PseudoCode.of("Sample", "line 0", "line 1", "line 2");
        assertEquals("Sample", code.getTitle());
        assertEquals(3, code.size());
        assertEquals(List.of("line 0", "line 1", "line 2"), code.getLines());
        assertEquals("line 1", code.getLine(1));
    }

    @Test
    void linesAreImmutableAgainstInputAndReturnedListMutations() {
        List<String> source = new ArrayList<>(List.of("a", "b"));
        PseudoCode code = new PseudoCode("Test", source);
        source.add("c");

        assertEquals(2, code.size());
        assertThrows(UnsupportedOperationException.class, () -> code.getLines().add("d"));
    }

    @Test
    void outOfBoundsLineIndexThrows() {
        PseudoCode code = PseudoCode.of("Bounds", "only line");
        assertThrows(IndexOutOfBoundsException.class, () -> code.getLine(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> code.getLine(1));
    }

    @Test
    void operationExceptionPreservesMessage() {
        OperationException ex = new OperationException("Duplicate value");
        assertEquals("Duplicate value", ex.getMessage());
    }
}
