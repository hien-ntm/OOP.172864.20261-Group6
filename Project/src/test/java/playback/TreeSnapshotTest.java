package playback;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TreeSnapshotTest {

    @Test
    void snapshotIsolatesStoredCopyFromOriginalAndRestoredMutations() {
        TestTree original = new TestTree(10, 20);
        TreeSnapshot snapshot = new TreeSnapshot(original, "Insert 20");

        // Mutate original after snapshot
        original.addValue(30);

        TestTree restored1 = (TestTree) snapshot.restore();
        assertEquals(List.of(10, 20), restored1.getValues());

        // Mutate restored tree and verify subsequent restore is unaffected
        restored1.addValue(99);
        TestTree restored2 = (TestTree) snapshot.restore();
        assertNotSame(restored1, restored2);
        assertEquals(List.of(10, 20), restored2.getValues());
    }

    @Test
    void storesMetadataAndDefaultsOperationName() {
        TestTree tree = new TestTree(1);
        TreeSnapshot unnamed = new TreeSnapshot(tree);
        TreeSnapshot named = new TreeSnapshot(tree, "Delete 1");

        assertEquals("", unnamed.getOperationName());
        assertEquals("Delete 1", named.getOperationName());
        assertTrue(named.getTimestamp() > 0);
    }

    @Test
    void rejectsNullTree() {
        assertThrows(NullPointerException.class, () -> new TreeSnapshot(null));
        assertThrows(NullPointerException.class, () -> new TreeSnapshot(null, "Create"));
    }
}
