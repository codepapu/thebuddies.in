package in.thebuddies.api.trust;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import in.thebuddies.api.identity.OtpStore;

/**
 * P06 trust: public help, ratings AuthZ, DPDP, admin flags 403 for non-admin.
 *
 * @author code.papu
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class TrustAuthzTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private OtpStore otpStore;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void publicHelpAndStatusNoAuth() throws Exception {
		mockMvc.perform(get("/api/v1/public/help"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].slug").exists());

		mockMvc.perform(get("/api/v1/public/status"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.brand").value("The Buddies"));

		mockMvc.perform(get("/api/v1/public/legal-index"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.ageGate").value("18+ only"));

		mockMvc.perform(post("/api/v1/public/city-waitlist")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"wait@example.com\",\"city\":\"Pune\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("joined"));
	}

	@Test
	void ratingRequiresCompletedBookingAndAdminFlagsForbidden() throws Exception {
		String admin = login("admin@thebuddies.in");
		String seeker = login("trust-seeker@example.com");
		String companion = login("trust-companion@example.com");
		setupVerified(admin, seeker, "Trust Seeker", false);
		setupVerified(admin, companion, "Trust Companion", true);

		MvcResult companionMe = mockMvc.perform(get("/api/v1/me").header("Authorization", "Bearer " + companion))
			.andExpect(status().isOk())
			.andReturn();
		String companionId = objectMapper.readTree(companionMe.getResponse().getContentAsString()).path("id").asText();

		Instant start = Instant.now().plus(2, ChronoUnit.HOURS);
		MvcResult bookingRes = mockMvc.perform(post("/api/v1/bookings")
				.header("Authorization", "Bearer " + seeker)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{"companionId":"%s","activity":"GYM","mode":"ONLINE","durationHours":1,
					"startsAt":"%s","platonicAck":true}
					""".formatted(companionId, start.toString())))
			.andExpect(status().isOk())
			.andReturn();
		String bookingId = objectMapper.readTree(bookingRes.getResponse().getContentAsString()).path("id").asText();

		mockMvc.perform(post("/api/v1/trust/ratings")
				.header("Authorization", "Bearer " + seeker)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"bookingId\":\"" + bookingId + "\",\"stars\":5,\"feltSafe\":true}"))
			.andExpect(status().isBadRequest());

		mockMvc.perform(post("/api/v1/bookings/" + bookingId + "/accept")
				.header("Authorization", "Bearer " + companion))
			.andExpect(status().isOk());
		mockMvc.perform(post("/api/v1/bookings/" + bookingId + "/start")
				.header("Authorization", "Bearer " + seeker))
			.andExpect(status().isOk());
		mockMvc.perform(post("/api/v1/bookings/" + bookingId + "/complete")
				.header("Authorization", "Bearer " + seeker))
			.andExpect(status().isOk());

		mockMvc.perform(post("/api/v1/trust/ratings")
				.header("Authorization", "Bearer " + seeker)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"bookingId\":\"" + bookingId + "\",\"stars\":5,\"reviewText\":\"Great gym buddy\",\"feltSafe\":true}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.stars").value(5));

		mockMvc.perform(post("/api/v1/trust/ratings")
				.header("Authorization", "Bearer " + companion)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"bookingId\":\"" + bookingId + "\",\"stars\":4,\"feltSafe\":true}"))
			.andExpect(status().isOk());

		mockMvc.perform(get("/api/v1/trust/me/export").header("Authorization", "Bearer " + seeker))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.purpose").value("DPDP data download"));

		mockMvc.perform(get("/api/v1/admin/trust/flags").header("Authorization", "Bearer " + seeker))
			.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/v1/admin/trust/flags").header("Authorization", "Bearer " + admin))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].key").exists());

		mockMvc.perform(post("/api/v1/trust/feedback")
				.header("Authorization", "Bearer " + seeker)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"kind\":\"BUG\",\"body\":\"offline UX note\"}"))
			.andExpect(status().isOk());
	}

	private String login(String email) throws Exception {
		mockMvc.perform(post("/api/v1/auth/email/request-otp")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"" + email + "\"}"))
			.andExpect(status().isAccepted());
		String code = otpStore.find(email).orElseThrow();
		MvcResult login = mockMvc.perform(post("/api/v1/auth/email/verify-otp")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"" + email + "\",\"code\":\"" + code + "\"}"))
			.andExpect(status().isOk())
			.andReturn();
		return objectMapper.readTree(login.getResponse().getContentAsString()).path("accessToken").asText();
	}

	private void setupVerified(String adminToken, String token, String name, boolean companion) throws Exception {
		String dob = LocalDate.now().minusYears(22).toString();
		mockMvc.perform(put("/api/v1/me")
				.header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{"displayName":"%s","dateOfBirth":"%s","bio":"trust","city":"Bengaluru",
					"activities":"GYM","modesOffered":"ALL","seekerEnabled":true,"termsAccepted":true,
					"consentVibe":true,"languages":"en"}
					""".formatted(name, dob)))
			.andExpect(status().isOk());
		MockMultipartFile file = new MockMultipartFile("file", "id.png", "image/png", new byte[] {1, 2, 3});
		mockMvc.perform(multipart("/api/v1/me/media").file(file).param("kind", "id")
				.header("Authorization", "Bearer " + token))
			.andExpect(status().isOk());
		if (companion) {
			mockMvc.perform(post("/api/v1/me/training-quiz/pass").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());
			mockMvc.perform(post("/api/v1/me/background-declaration").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());
			mockMvc.perform(put("/api/v1/me")
					.header("Authorization", "Bearer " + token)
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"companionEnabled\":true}"))
				.andExpect(status().isOk());
		}
		MvcResult me = mockMvc.perform(get("/api/v1/me").header("Authorization", "Bearer " + token))
			.andExpect(status().isOk())
			.andReturn();
		JsonNode node = objectMapper.readTree(me.getResponse().getContentAsString());
		String userId = node.path("id").asText();
		mockMvc.perform(post("/api/v1/me/submit-verification").header("Authorization", "Bearer " + token))
			.andExpect(status().isOk());
		mockMvc.perform(post("/api/v1/admin/profiles/" + userId + "/verify")
				.header("Authorization", "Bearer " + adminToken))
			.andExpect(status().isOk());
	}
}
