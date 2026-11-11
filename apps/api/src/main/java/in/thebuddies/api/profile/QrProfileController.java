package in.thebuddies.api.profile;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.thebuddies.api.identity.TokenService;
import lombok.RequiredArgsConstructor;

/**
 * QR profile exchange — deep link to app profile, never phone number.
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/me/qr")
@RequiredArgsConstructor
public class QrProfileController {

	private final TokenService tokens;

	@GetMapping
	public Map<String, Object> qr(@AuthenticationPrincipal Jwt jwt) {
		UUID me = tokens.requireUserId(jwt);
		Map<String, Object> out = new LinkedHashMap<>();
		out.put("profilePath", "/c/" + me);
		out.put("deepLink", "https://thebuddies.in/c/" + me);
		out.put("note", "Share app profile only — never phone numbers");
		return out;
	}
}
