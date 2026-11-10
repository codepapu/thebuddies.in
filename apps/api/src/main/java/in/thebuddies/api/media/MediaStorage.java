package in.thebuddies.api.media;

import java.io.InputStream;

/**
 * Object storage for profile / ID media (MinIO or local disk).
 *
 * @author code.papu
 */
public interface MediaStorage {

	String put(String objectKey, InputStream data, long size, String contentType);

	void delete(String objectKey);

	byte[] getBytes(String objectKey);

	boolean exists(String objectKey);
}
