package in.thebuddies.api.booking;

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
 * P02 booking + chat AuthZ.
 *
 * @author code.papu
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class BookingChatAuthzTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private OtpStore otpStore;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void bookingAndChatAuthz() throws Exception {
		String adminToken = login("admin@thebuddies.in");
		String seekerToken = login("seeker-p02@example.com");
		String strangerToken = login("stranger-p02@example.com");

		String companionId = setupVerifiedCompanion(adminToken, "Admin Companion");
		setupVerifiedSeeker(seekerToken, "Seeker P02");
		setupVerifiedSeeker(strangerToken, "Stranger");

		String starts = Instant.now().plus(26, ChronoUnit.HOURS).toString();
		MvcResult created = mockMvc.perform(post("/api/v1/bookings")
				.header("Authorization", "Bearer " + seekerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{
					  "companionId":"%s",
					  "activity":"GYM",
					  "startsAt":"%s",
					  "durationHours":1,
					  "mode":"ONLINE",
					  "platonicAck":true,
					  "whoPays":"EACH_OWN"
					}
					""".formatted(companionId, starts)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("PENDING"))
			.andReturn();

		String bookingId = objectMapper.readTree(created.getResponse().getContentAsString()).path("id").asText();

		mockMvc.perform(post("/api/v1/bookings/" + bookingId + "/accept")
				.header("Authorization", "Bearer " + adminToken))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("ACCEPTED"));

		mockMvc.perform(post("/api/v1/bookings/" + bookingId + "/messages")
				.header("Authorization", "Bearer " + seekerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"body\":\"Hi buddy — gym at 7?\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.body").value("Hi buddy — gym at 7?"));

		mockMvc.perform(get("/api/v1/bookings/" + bookingId + "/messages")
				.header("Authorization", "Bearer " + strangerToken))
			.andExpect(status().isForbidden());

		mockMvc.perform(post("/api/v1/bookings/" + bookingId + "/messages")
				.header("Authorization", "Bearer " + strangerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"body\":\"intruder\"}"))
			.andExpect(status().isForbidden());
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

	private String setupVerifiedCompanion(String token, String name) throws Exception {
		return setupVerified(token, name, true);
	}

	private String setupVerifiedSeeker(String token, String name) throws Exception {
		return setupVerified(token, name, false);
	}

	private String setupVerified(String token, String name, boolean companion) throws Exception {
		String dob = LocalDate.now().minusYears(22).toString();
		mockMvc.perform(put("/api/v1/me")
				.header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{
					  "displayName":"%s",
					  "dateOfBirth":"%s",
					  "bio":"Platonic buddy for tests",
					  "city":"Bengaluru",
					  "activities":"GYM,STUDY",
					  "modesOffered":"ALL",
					  "seekerEnabled":true,
					  "termsAccepted":true,
					  "consentVibe":true,
					  "languages":"en,hi"
					}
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

		// admin verifies — need admin token
		String adminToken = login("admin@thebuddies.in");
		mockMvc.perform(post("/api/v1/admin/profiles/" + userId + "/verify")
				.header("Authorization", "Bearer " + adminToken))
			.andExpect(status().isOk());
		return userId;
	}
}
