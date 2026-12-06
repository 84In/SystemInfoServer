package vn.com.stapimex.server;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vn.com.stapimex.server.db.H2DatabaseManager;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class H2DatabaseManagerTest {
    @TempDir
    Path tempDir;

    @Test
    void shouldUpsertAndListHosts() throws Exception {
        String dbFile = tempDir.resolve("testdb").toString();
        H2DatabaseManager db = new H2DatabaseManager(dbFile, "sa", "", false);
        db.upsertHost("192.168.1.50", "PC-TEST-01", "192.168.1.50", "AA-BB-CC-DD-EE-FF", "Windows 11", "24H2", "1.0.0", "CPU=i5");
        assertEquals(1, db.listHosts().size());
        assertEquals("PC-TEST-01", db.listHosts().get(0)[1]);
    }
}