package in.thebuddies.api.media;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Local disk media for {@code local} profile (no MinIO required).
 *
 * @author code.papu
 */
@Component
@Profile("local")
public class LocalMediaStorage implements MediaStorage {

	private final Path root;

	public LocalMediaStorage(@Value("${app.media.local-root:./data/media}") String rootPath) throws IOException {
		this.root = Path.of(rootPath).toAbsolutePath().normalize();
		Files.createDirectories(this.root);
	}

	@Override
	public String put(String objectKey, InputStream data, long size, String contentType) {
		try {
			Path target = resolve(objectKey);
			Files.createDirectories(target.getParent());
			Files.copy(data, target, StandardCopyOption.REPLACE_EXISTING);
			return objectKey;
		} catch (IOException ex) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Media write failed");
		}
	}

	@Override
	public void delete(String objectKey) {
		try {
			Files.deleteIfExists(resolve(objectKey));
		} catch (IOException ignored) {
			// best-effort delete
		}
	}

	@Override
	public byte[] getBytes(String objectKey) {
		try {
			Path path = resolve(objectKey);
			if (!Files.exists(path)) {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Media not found");
			}
			return Files.readAllBytes(path);
		} catch (IOException ex) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Media read failed");
		}
	}

	@Override
	public boolean exists(String objectKey) {
		return Files.exists(resolve(objectKey));
	}

	private Path resolve(String objectKey) {
		Path resolved = root.resolve(objectKey).normalize();
		if (!resolved.startsWith(root)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid media key");
		}
		return resolved;
	}
}
