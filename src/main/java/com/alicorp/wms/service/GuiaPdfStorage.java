package com.alicorp.wms.service;

import com.alicorp.wms.exception.BusinessException;
import com.alicorp.wms.exception.ResourceNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.io.IOException;
import java.nio.file.*;

@Component
public class GuiaPdfStorage {
    private final Path directory;
    private final Path legacy;
    @org.springframework.beans.factory.annotation.Autowired
    public GuiaPdfStorage(@org.springframework.beans.factory.annotation.Value("${wms.guides.directory:${user.home}/.alicorp-wms/guias}") String directory) {
        this(Path.of(directory), Path.of("target", "guias_remision"));
    }
    GuiaPdfStorage(Path directory) { this(directory, null); }
    GuiaPdfStorage(Path directory, Path legacy) {
        this.directory = directory.toAbsolutePath().normalize();
        this.legacy = legacy == null ? null : legacy.toAbsolutePath().normalize();
    }

    @jakarta.annotation.PostConstruct
    public void migrateLegacy() {
        if (legacy == null || !Files.isDirectory(legacy)) return;
        try {
            Files.createDirectories(directory);
            try (var files = Files.list(legacy)) {
                for (Path source : files.toList()) {
                    if (Files.isSymbolicLink(source) || !Files.isRegularFile(source)
                            || !source.getFileName().toString().matches("GRR-[0-9]{4}-[0-9]+(?:-[0-9]+)?\\.pdf")) continue;
                    Path destination = directory.resolve(source.getFileName());
                    if (!Files.exists(destination)) Files.copy(source, destination);
                    if (Files.mismatch(source, destination) != -1) throw new IOException("Conflicto de guía histórica");
                }
            }
        } catch (IOException ex) { throw new IllegalStateException("No se pudo conservar el archivo histórico de guías", ex); }
    }

    public String save(String number, byte[] bytes) {
        if (!number.matches("GRR-[0-9]{4}-[0-9]+")) throw new BusinessException("NÃºmero de guÃ­a invÃ¡lido");
        Path created = null;
        try {
            Files.createDirectories(directory);
            // CREATE_NEW de createTempFile: nunca sobrescribir un PDF histÃ³rico.
            created = Files.createTempFile(directory.toRealPath(), number + "-", ".pdf");
            Files.write(created, bytes, StandardOpenOption.TRUNCATE_EXISTING);
            Path ownedFile = created;
            if (TransactionSynchronizationManager.isSynchronizationActive()) {
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override public void afterCompletion(int status) {
                        if (status == STATUS_ROLLED_BACK) deleteOwned(ownedFile);
                    }
                });
            }
            return created.toString();
        } catch (IOException ex) {
            if (created != null) deleteOwned(created);
            throw new BusinessException("No se pudo guardar el PDF. La salida no fue confirmada.");
        }
    }

    public byte[] read(String storedPath, String number) {
        if (storedPath == null || storedPath.isBlank() || number == null
                || !number.matches("GRR-[0-9]{4}-[0-9]+")) {
            throw unavailable();
        }
        try {
            Path root = directory.toRealPath();
            // The database reference identifies a file, never an arbitrary readable directory.
            // Restore/relocation resolves only its validated basename inside the configured root.
            String reference = storedPath.replace('\\', '/');
            if (java.util.Arrays.asList(reference.split("/")).contains("..")) throw unavailable();
            String fileName = reference.substring(reference.lastIndexOf('/') + 1);
            if (!fileName.matches(java.util.regex.Pattern.quote(number) + "(?:-[0-9]+)?\\.pdf")) throw unavailable();
            Path candidate = directory.resolve(fileName).toAbsolutePath().normalize();
            if (!candidate.startsWith(directory)) throw unavailable();
            Path real = candidate.toRealPath();
            String name = real.getFileName().toString();
            if (!real.getParent().equals(root) || !Files.isRegularFile(real)
                    || !(name.equals(number + ".pdf") || (name.startsWith(number + "-") && name.endsWith(".pdf")))) {
                throw unavailable();
            }
            byte[] bytes = Files.readAllBytes(real);
            if (bytes.length < 5 || bytes[0] != '%' || bytes[1] != 'P' || bytes[2] != 'D'
                    || bytes[3] != 'F' || bytes[4] != '-') throw unavailable();
            return bytes;
        } catch (IOException | InvalidPathException ex) {
            throw unavailable();
        }
    }

    private ResourceNotFoundException unavailable() {
        return new ResourceNotFoundException("El PDF de esta guÃ­a no estÃ¡ disponible");
    }
    private void deleteOwned(Path path) {
        try { Files.deleteIfExists(path); }
        catch (IOException ex) {
            // No ocultar el resultado de la transacciÃ³n si el sistema no permite limpiar el archivo.
            org.slf4j.LoggerFactory.getLogger(GuiaPdfStorage.class).warn("No se pudo limpiar un PDF temporal tras una operaciÃ³n fallida");
        }
    }
}

