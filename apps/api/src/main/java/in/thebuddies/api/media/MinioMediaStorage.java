package in.thebuddies.api.media;

import java.io.InputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import jakarta.annotation.PostConstruct;

/**
 * MinIO-backed media for docker profile.
 *
 * @author code.papu
 */
@Component
@Profile("docker")
public class MinioMediaStorage implements MediaStorage {

	private final MinioClient client;
	private final String bucket;

	public MinioMediaStorage(
		@Value("${app.media.minio.endpoint:http://localhost:9000}") String endpoint,
		@Value("${app.media.minio.access-key:minioadmin}") String accessKey,
		@Value("${app.media.minio.secret-key:minioadmin}") String secretKey,
		@Value("${app.media.minio.bucket:thebuddies}") String bucket) {
		this.client = MinioClient.builder().endpoint(endpoint).credentials(accessKey, secretKey).build();
		this.bucket = bucket;
	}

	@PostConstruct
	void ensureBucket() {
		try {
			boolean exists = client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
			if (!exists) {
				client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
			}
		} catch (Exception ex) {
			throw new IllegalStateException("MinIO bucket init failed", ex);
		}
	}

	@Override
	public String put(String objectKey, InputStream data, long size, String contentType) {
		try {
			client.putObject(PutObjectArgs.builder()
				.bucket(bucket)
				.object(objectKey)
				.stream(data, size, -1)
				.contentType(contentType == null ? "application/octet-stream" : contentType)
				.build());
			return objectKey;
		} catch (Exception ex) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "MinIO upload failed");
		}
	}

	@Override
	public void delete(String objectKey) {
		try {
			client.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(objectKey).build());
		} catch (Exception ignored) {
			// best-effort
		}
	}

	@Override
	public byte[] getBytes(String objectKey) {
		try (InputStream in = client.getObject(GetObjectArgs.builder().bucket(bucket).object(objectKey).build())) {
			return in.readAllBytes();
		} catch (Exception ex) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Media not found");
		}
	}

	@Override
	public boolean exists(String objectKey) {
		try {
			client.statObject(StatObjectArgs.builder().bucket(bucket).object(objectKey).build());
			return true;
		} catch (Exception ex) {
			return false;
		}
	}
}
