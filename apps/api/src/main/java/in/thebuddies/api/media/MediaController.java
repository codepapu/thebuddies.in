package in.thebuddies.api.media;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.identity.TokenService;
import in.thebuddies.api.profile.ProfileService;
import in.thebuddies.api.profile.UserAccount;

/**
 * Profile / ID media upload (MinIO or local disk).
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/me/media")
public class MediaController {

	private static final Set<String> KINDS = Set.of("avatar", "id", "liveness", "intro", "gallery");
	private static final long MAX_BYTES = 5_000_000L;

	private final MediaStorage storage;
	private final ProfileService profiles;
	private final TokenService tokens;

	public MediaController(MediaStorage storage, ProfileService profiles, TokenService tokens) {
		this.storage = storage;
		this.profiles = profiles;
		this.tokens = tokens;
	}

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public Map<String, Object> upload(
		@AuthenticationPrincipal Jwt jwt,
		@RequestParam("kind") String kind,
		@RequestParam("file") MultipartFile file) throws Exception {
		if (!KINDS.contains(kind)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid kind");
		}
		if (file.isEmpty() || file.getSize() > MAX_BYTES) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File empty or over 5MB");
		}
		UUID userId = tokens.requireUserId(jwt);
		String ext = guessExt(file.getOriginalFilename(), file.getContentType());
		String key = "users/" + userId + "/" + kind + "/" + UUID.randomUUID() + ext;
		storage.put(key, file.getInputStream(), file.getSize(), file.getContentType());
		UserAccount account = profiles.attachMedia(userId, kind, key);
		return profiles.toView(account);
	}

	@GetMapping
	public ResponseEntity<byte[]> download(
		@AuthenticationPrincipal Jwt jwt,
		@RequestParam("key") String key) {
		UUID me = tokens.requireUserId(jwt);
		boolean admin = "ADMIN".equals(jwt.getClaimAsString("role"));
		String prefix = "users/" + me + "/";
		if (!admin && (key == null || !key.startsWith(prefix))) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot read this media");
		}
		if (admin && (key == null || !key.startsWith("users/"))) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid key");
		}
		byte[] bytes = storage.getBytes(key);
		return ResponseEntity.ok()
			.header(HttpHeaders.CACHE_CONTROL, "private, max-age=60")
			.contentType(MediaType.APPLICATION_OCTET_STREAM)
			.body(bytes);
	}

	private static String guessExt(String name, String contentType) {
		if (name != null && name.contains(".")) {
			return name.substring(name.lastIndexOf('.'));
		}
		if (contentType != null && contentType.contains("png")) {
			return ".png";
		}
		if (contentType != null && contentType.contains("jpeg")) {
			return ".jpg";
		}
		return ".bin";
	}
}
