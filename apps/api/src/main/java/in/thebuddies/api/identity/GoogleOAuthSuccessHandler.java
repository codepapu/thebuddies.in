package in.thebuddies.api.identity;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import in.thebuddies.api.profile.UserAccount;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * After Google login, issue app JWT and redirect to web callback.
 *
 * @author code.papu
 */
@Component
public class GoogleOAuthSuccessHandler implements AuthenticationSuccessHandler {

	private final AuthService authService;
	private final TokenService tokenService;
	private final String webCallback;

	public GoogleOAuthSuccessHandler(
		AuthService authService,
		TokenService tokenService,
		@Value("${app.auth.web-callback:http://localhost:3000/auth/callback}") String webCallback) {
		this.authService = authService;
		this.tokenService = tokenService;
		this.webCallback = webCallback;
	}

	@Override
	public void onAuthenticationSuccess(
		HttpServletRequest request,
		HttpServletResponse response,
		Authentication authentication) throws IOException {
		OAuth2User principal = (OAuth2User) authentication.getPrincipal();
		String email = principal.getAttribute("email");
		String sub = principal.getAttribute("sub");
		String name = principal.getAttribute("name");
		if (email == null || sub == null) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Google account missing email");
			return;
		}
		UserAccount account = authService.upsertGoogleUser(email, sub, name);
		String token = tokenService.issue(account);
		String redirect = webCallback + "?accessToken=" + URLEncoder.encode(token, StandardCharsets.UTF_8);
		response.sendRedirect(redirect);
	}
}
