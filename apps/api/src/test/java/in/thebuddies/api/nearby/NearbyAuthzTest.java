package in.thebuddies.api.nearby;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import in.thebuddies.api.identity.OtpStore;

/**
 * P04 Nearby + live-location AuthZ.
 *
 * @author code.papu
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
@TestPropertySource(properties = "app.offline.offline-unlock-online-sessions=0")
class NearbyAuthzTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private OtpStore otpStore;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void nearbyAndLiveLocationAuthz() throws Exception {
		String adminToken = login("admin@thebuddies.in");
		String seekerToken = login("seeker-p04@example.com");
		String strangerToken = login("stranger-p04@example.com");

		String companionId = setupVerified(adminToken, adminToken, "Near Companion", true);
		setupVerified(adminToken, seekerToken, "Near Seeker", false);
		setupVerified(adminToken, strangerToken, "Stranger", false);

		mockMvc.perform(put("/api/v1/me")
				.header("Authorization", "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"serviceAreaLat\":12.9784,\"serviceAreaLng\":77.6408,\"sBand\":\"S2\",\"hourlyRateInr\":499}"))
			.andExpect(status().isOk());

		mockMvc.perform(get("/api/v1/nearby")
				.header("Authorization", "Bearer " + seekerToken)
				.param("lat", "12.9784")
				.param("lng", "77.6408")
				.param("activity", "GYM"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.radiusKm").value(5))
			.andExpect(jsonPath("$.pins[0].approxLat").exists());

		mockMvc.perform(get("/api/v1/cities/BLR").header("Authorization", "Bearer " + seekerToken))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.bands[0].band").value("S1"));

		String starts = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"))
			.plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0)
			.toInstant().toString();
		MvcResult created = mockMvc.perform(post("/api/v1/bookings")
				.header("Authorization", "Bearer " + seekerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{
					  "companionId":"%s",
					  "activity":"GYM",
					  "startsAt":"%s",
					  "durationHours":1,
					  "mode":"OFFLINE",
					  "platonicAck":true,
					  "whoPays":"EACH_OWN",
					  "meetupVenueType":"GYM",
					  "meetupName":"Cult Indiranagar",
					  "meetupLat":12.9784,
					  "meetupLng":77.6408
					}
					""".formatted(companionId, starts)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.mode").value("OFFLINE"))
			.andReturn();
		String bookingId = objectMapper.readTree(created.getResponse().getContentAsString()).path("id").asText();

		mockMvc.perform(post("/api/v1/bookings/" + bookingId + "/accept")
				.header("Authorization", "Bearer " + adminToken))
			.andExpect(status().isOk());

		mockMvc.perform(post("/api/v1/bookings/" + bookingId + "/share-trip")
				.header("Authorization", "Bearer " + seekerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"consent\":true,\"lat\":12.97,\"lng\":77.64}"))
			.andExpect(status().isOk());

		mockMvc.perform(get("/api/v1/bookings/" + bookingId + "/live-location")
				.header("Authorization", "Bearer " + strangerToken))
			.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/v1/bookings/" + bookingId + "/live-location")
				.header("Authorization", "Bearer " + adminToken))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.approxLat").exists());

		mockMvc.perform(post("/api/v1/bookings/" + bookingId + "/sos")
				.header("Authorization", "Bearer " + seekerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"message\":\"Need help\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("sos_sent"));

		mockMvc.perform(post("/api/v1/me/nearby-watches")
				.header("Authorization", "Bearer " + seekerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"lat\":12.9784,\"lng\":77.6408,\"activity\":\"GYM\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.channels[0]").exists());

		mockMvc.perform(post("/api/v1/me/presence")
				.header("Authorization", "Bearer " + adminToken))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.onlineNow").value(true));

		mockMvc.perform(get("/api/v1/notifications")
				.header("Authorization", "Bearer " + seekerToken))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[?(@.type == 'NEARBY_AVAILABLE')]").exists());

		// residence banned
		String starts2 = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"))
			.plusDays(2).withHour(11).withMinute(0).withSecond(0).withNano(0)
			.toInstant().toString();
		mockMvc.perform(post("/api/v1/bookings")
				.header("Authorization", "Bearer " + seekerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{
					  "companionId":"%s",
					  "activity":"CAFE",
					  "startsAt":"%s",
					  "durationHours":1,
					  "mode":"OFFLINE",
					  "platonicAck":true,
					  "meetupVenueType":"HOME",
					  "meetupName":"My flat",
					  "meetupLat":12.97,
					  "meetupLng":77.64
					}
					""".formatted(companionId, starts2)))
			.andExpect(status().isBadRequest());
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

	private String setupVerified(String adminToken, String token, String name, boolean companion) throws Exception {
		String dob = LocalDate.now().minusYears(22).toString();
		mockMvc.perform(put("/api/v1/me")
				.header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{
					  "displayName":"%s",
					  "dateOfBirth":"%s",
					  "bio":"Nearby tests",
					  "city":"Bengaluru",
					  "activities":"GYM,CAFE,STUDY",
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
		mockMvc.perform(post("/api/v1/admin/profiles/" + userId + "/verify")
				.header("Authorization", "Bearer " + adminToken))
			.andExpect(status().isOk());
		return userId;
	}
}
