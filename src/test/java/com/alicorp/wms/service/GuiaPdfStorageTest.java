package com.alicorp.wms.service;
import com.alicorp.wms.exception.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.transaction.support.*;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class GuiaPdfStorageTest {
    @TempDir Path temp;
    final byte[] bytes = "%PDF-1.4 test".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
    @AfterEach void clear() { if (TransactionSynchronizationManager.isSynchronizationActive()) TransactionSynchronizationManager.clearSynchronization(); }
    @Test void legacyReferencesSurviveRemovalOfBuildDirectory() throws Exception {
        Path old = temp.resolve("target/guias_remision"), persistent = temp.resolve("persistent");
        Files.createDirectories(old); Path pdf = old.resolve("GRR-2026-000001.pdf"); Files.write(pdf, bytes);
        var storage = new GuiaPdfStorage(persistent, old); storage.migrateLegacy(); storage.migrateLegacy();
        Files.delete(pdf); Files.delete(old);
        assertArrayEquals(bytes, storage.read(pdf.toString(), "GRR-2026-000001"));
        assertTrue(Path.of(storage.save("GRR-2026-000002",bytes)).startsWith(persistent));
    }
    @Test void migrationNeverOverwritesConflictingHistoricalFile() throws Exception {
        Path old=temp.resolve("old"), destination=temp.resolve("new"); Files.createDirectories(old); Files.createDirectories(destination);
        Files.write(old.resolve("GRR-2026-000001.pdf"),bytes);
        Files.writeString(destination.resolve("GRR-2026-000001.pdf"),"conflict");
        assertThrows(IllegalStateException.class, () -> new GuiaPdfStorage(destination,old).migrateLegacy());
        assertEquals("conflict",Files.readString(destination.resolve("GRR-2026-000001.pdf")));
    }
    @Test void newFilesAreUniqueAndExistingFileIsNotOverwritten() throws Exception {
        var storage = new GuiaPdfStorage(temp);
        var historical=temp.resolve("GRR-2026-000001.pdf"); Files.write(historical,bytes);
        String a=storage.save("GRR-2026-000001",bytes),b=storage.save("GRR-2026-000001",bytes);
        assertNotEquals(a,b); assertArrayEquals(bytes,Files.readAllBytes(historical));
        assertArrayEquals(bytes,storage.read(a,"GRR-2026-000001"));
    }
    @Test void rollbackDeletesOnlyNewFile() throws Exception {
        TransactionSynchronizationManager.initSynchronization();
        var storage=new GuiaPdfStorage(temp);
        var old=temp.resolve("GRR-2026-000001.pdf"); Files.write(old,bytes);
        var path=Path.of(storage.save("GRR-2026-000001",bytes));
        assertTrue(Files.exists(path));
        TransactionSynchronizationManager.getSynchronizations().forEach(s -> s.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
        assertFalse(Files.exists(path)); assertTrue(Files.exists(old));
    }
    @Test void commitPreservesFile() {
        TransactionSynchronizationManager.initSynchronization();
        var path=Path.of(new GuiaPdfStorage(temp).save("GRR-2026-000001",bytes));
        TransactionSynchronizationManager.getSynchronizations().forEach(s -> s.afterCompletion(TransactionSynchronization.STATUS_COMMITTED));
        assertTrue(Files.exists(path));
    }
    @Test void cannotWriteDirectoryRejectsAndDoesNotPretendSuccess() throws Exception {
        var file=temp.resolve("not-a-directory"); Files.writeString(file,"existing");
        assertThrows(BusinessException.class, () -> new GuiaPdfStorage(file).save("GRR-2026-000001",bytes));
        assertEquals("existing",Files.readString(file));
    }
    @Test void restoredDirectoryCanServeHistoricalDatabaseReference() throws Exception {
        Path original=temp.resolve("original"),restored=temp.resolve("restored");
        var source=new GuiaPdfStorage(original);String reference=source.save("GRR-2026-000003",bytes);
        Files.createDirectories(restored);Files.copy(Path.of(reference),restored.resolve(Path.of(reference).getFileName()));
        Files.delete(Path.of(reference));
        assertArrayEquals(bytes,new GuiaPdfStorage(restored).read(reference,"GRR-2026-000003"));
    }
    @Test void referencesCannotSelectOtherFilesOutsideConfiguredRoot() throws Exception {
        var root=temp.resolve("root");Files.createDirectories(root);var outside=temp.resolve("GRR-2026-000004.pdf");Files.write(outside,bytes);
        assertThrows(ResourceNotFoundException.class,()->new GuiaPdfStorage(root).read(outside.toString(),"GRR-2026-000004"));
        assertThrows(ResourceNotFoundException.class,()->new GuiaPdfStorage(root).read("/old/GRR-2026-000004-secret.pdf","GRR-2026-000004"));
    }
    @Test void refusesTraversalOtherGuideMissingAndInvalidFiles() throws Exception {
        var root=temp.resolve("guides"); Files.createDirectories(root); var storage=new GuiaPdfStorage(root);
        var outside=temp.resolve("GRR-2026-000001.pdf"); Files.write(outside,bytes);
        assertThrows(ResourceNotFoundException.class, () -> storage.read(root.resolve("../GRR-2026-000001.pdf").toString(),"GRR-2026-000001"));
        String other=storage.save("GRR-2026-000002",bytes);
        assertThrows(ResourceNotFoundException.class, () -> storage.read(other,"GRR-2026-000001"));
        assertThrows(ResourceNotFoundException.class, () -> storage.read(root.resolve("missing.pdf").toString(),"GRR-2026-000001"));
        Path invalid=root.resolve("GRR-2026-000001.pdf"); Files.writeString(invalid,"not a PDF");
        assertThrows(ResourceNotFoundException.class, () -> storage.read(invalid.toString(),"GRR-2026-000001"));
    }
}
