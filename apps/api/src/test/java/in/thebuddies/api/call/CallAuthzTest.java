package in.thebuddies.api.call;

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
 * P03 LiveKit call AuthZ — stranger rejected; chat-only blocked from video.
 *
 * @author code.papu
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class CallAuthzTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private OtpStore otpStore;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void callTokenAuthzAndModes() throws Exception {
		String adminToken = login("admin@thebuddies.in");
		String seekerToken = login("seeker-p03@example.com");
		String strangerToken = login("stranger-p03@example.com");
		String chatOnlyToken = login("chatonly-p03@example.com");

		String companionId = setupVerified(adminToken, adminToken, "Call Companion", true, "ALL");
		setupVerified(adminToken, seekerToken, "Call Seeker", false, "ALL");
		setupVerified(adminToken, strangerToken, "Stranger", false, "ALL");
		setupVerified(adminToken, chatOnlyToken, "Chat Only", false, "CHAT");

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
			.andReturn();
		String bookingId = objectMapper.readTree(created.getResponse().getContentAsString()).path("id").asText();

		mockMvc.perform(post("/api/v1/bookings/" + bookingId + "/accept")
				.header("Authorization", "Bearer " + adminToken))
			.andExpect(status().isOk());

		mockMvc.perform(post("/api/v1/bookings/" + bookingId + "/call/token")
				.header("Authorization", "Bearer " + seekerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"mode\":\"VOICE\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.token").isNotEmpty())
			.andExpect(jsonPath("$.provider").value("LIVEKIT"))
			.andExpect(jsonPath("$.recordingEnabled").value(false));

		mockMvc.perform(post("/api/v1/bookings/" + bookingId + "/call/token")
				.header("Authorization", "Bearer " + seekerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"mode\":\"VIDEO\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.mode").value("VIDEO"));

		mockMvc.perform(post("/api/v1/bookings/" + bookingId + "/call/token")
				.header("Authorization", "Bearer " + strangerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"mode\":\"VOICE\"}"))
			.andExpect(status().isForbidden());

		mockMvc.perform(post("/api/v1/bookings/" + bookingId + "/call/events")
				.header("Authorization", "Bearer " + seekerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"eventType\":\"JOIN\",\"mode\":\"VOICE\"}"))
			.andExpect(status().isOk());

		mockMvc.perform(get("/api/v1/bookings/" + bookingId + "/call/audit")
				.header("Authorization", "Bearer " + seekerToken))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].eventType").exists());

		mockMvc.perform(get("/api/v1/bookings/" + bookingId + "/call/audit")
				.header("Authorization", "Bearer " + strangerToken))
			.andExpect(status().isForbidden());

		// chat-only user cannot join another booking — create booking where chat-only is companion side
		String chatOnlyId = objectMapper.readTree(
			mockMvc.perform(get("/api/v1/me").header("Authorization", "Bearer " + chatOnlyToken))
				.andReturn().getResponse().getContentAsString()).path("id").asText();
		mockMvc.perform(post("/api/v1/me/training-quiz/pass").header("Authorization", "Bearer " + chatOnlyToken))
			.andExpect(status().isOk());
		mockMvc.perform(post("/api/v1/me/background-declaration").header("Authorization", "Bearer " + chatOnlyToken))
			.andExpect(status().isOk());
		mockMvc.perform(put("/api/v1/me")
				.header("Authorization", "Bearer " + chatOnlyToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"companionEnabled\":true,\"modesOffered\":\"CHAT\"}"))
			.andExpect(status().isOk());

		String starts2 = Instant.now().plus(30, ChronoUnit.HOURS).toString();
		MvcResult created2 = mockMvc.perform(post("/api/v1/bookings")
				.header("Authorization", "Bearer " + seekerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{
					  "companionId":"%s",
					  "activity":"CAFE",
					  "startsAt":"%s",
					  "durationHours":1,
					  "mode":"ONLINE",
					  "platonicAck":true,
					  "whoPays":"EACH_OWN"
					}
					""".formatted(chatOnlyId, starts2)))
			.andExpect(status().isOk())
			.andReturn();
		String booking2 = objectMapper.readTree(created2.getResponse().getContentAsString()).path("id").asText();
		mockMvc.perform(post("/api/v1/bookings/" + booking2 + "/accept")
				.header("Authorization", "Bearer " + chatOnlyToken))
			.andExpect(status().isOk());

		mockMvc.perform(post("/api/v1/bookings/" + booking2 + "/call/token")
				.header("Authorization", "Bearer " + seekerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"mode\":\"VIDEO\"}"))
			.andExpect(status().isForbidden());

		mockMvc.perform(post("/api/v1/bookings/" + bookingId + "/call/report-end")
				.header("Authorization", "Bearer " + seekerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"reason\":\"CALL_SAFETY\",\"details\":\"Mid-call report\",\"mode\":\"VOICE\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.endCall").value(true));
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

	private String setupVerified(
		String adminToken,
		String token,
		String name,
		boolean companion,
		String modes) throws Exception {
		String dob = LocalDate.now().minusYears(22).toString();
		mockMvc.perform(put("/api/v1/me")
				.header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{
					  "displayName":"%s",
					  "dateOfBirth":"%s",
					  "bio":"Platonic buddy for call tests",
					  "city":"Bengaluru",
					  "activities":"GYM,STUDY,CAFE",
					  "modesOffered":"%s",
					  "seekerEnabled":true,
					  "termsAccepted":true,
					  "consentVibe":true,
					  "languages":"en,hi"
					}
					""".formatted(name, dob, modes)))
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
		return userId;
	}
}
