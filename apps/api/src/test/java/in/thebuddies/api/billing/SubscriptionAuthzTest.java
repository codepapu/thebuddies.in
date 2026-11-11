package in.thebuddies.api.billing;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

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
 * P05 entitlements: upgrade unlock, downgrade schedule, admin coins, AuthZ.
 *
 * @author code.papu
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class SubscriptionAuthzTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private OtpStore otpStore;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void upgradeImmediateAndDowngradeScheduled() throws Exception {
		String admin = login("admin@thebuddies.in");
		String user = login("billing-p05@example.com");
		setupVerified(admin, user, "Billing User", false);

		mockMvc.perform(get("/api/v1/billing/plans").header("Authorization", "Bearer " + user))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].tier").value("SILVER"));

		mockMvc.perform(post("/api/v1/billing/me/change-plan")
				.header("Authorization", "Bearer " + user)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"tier\":\"GOLD\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.tier").value("GOLD"))
			.andExpect(jsonPath("$.entitlements.radiusKm").value(10))
			.andExpect(jsonPath("$.entitlements.instantBook").value(false));

		mockMvc.perform(get("/api/v1/billing/me/wallet").header("Authorization", "Bearer " + user))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.closedLoop").value(true))
			.andExpect(jsonPath("$.withdrawable").value(false));

		mockMvc.perform(post("/api/v1/billing/me/change-plan")
				.header("Authorization", "Bearer " + user)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"tier\":\"SILVER\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.tier").value("GOLD"))
			.andExpect(jsonPath("$.pendingTier").value("SILVER"));

		MvcResult me = mockMvc.perform(get("/api/v1/me").header("Authorization", "Bearer " + user))
			.andExpect(status().isOk())
			.andReturn();
		String userId = objectMapper.readTree(me.getResponse().getContentAsString()).path("id").asText();

		mockMvc.perform(post("/api/v1/admin/billing/users/" + userId + "/coins")
				.header("Authorization", "Bearer " + admin)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"amount\":40,\"note\":\"Launch promo\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.balance").exists());

		mockMvc.perform(post("/api/v1/admin/billing/users/" + userId + "/subscription")
				.header("Authorization", "Bearer " + admin)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"tier\":\"DIAMOND\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.tier").value("DIAMOND"))
			.andExpect(jsonPath("$.entitlements.instantBook").value(true));

		mockMvc.perform(post("/api/v1/billing/me/change-plan")
				.header("Authorization", "Bearer " + user)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"tier\":\"BUSINESS\"}"))
			.andExpect(status().isBadRequest());

		mockMvc.perform(post("/api/v1/billing/business-leads")
				.header("Authorization", "Bearer " + user)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"companyName\":\"Acme\",\"contactEmail\":\"ops@acme.test\",\"cities\":\"BLR\",\"monthlyHours\":40}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("submitted"));

		String stranger = login("stranger-billing@example.com");
		mockMvc.perform(post("/api/v1/admin/billing/users/" + userId + "/coins")
				.header("Authorization", "Bearer " + stranger)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"amount\":1}"))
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

	private void setupVerified(String adminToken, String token, String name, boolean companion) throws Exception {
		String dob = LocalDate.now().minusYears(22).toString();
		mockMvc.perform(put("/api/v1/me")
				.header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{"displayName":"%s","dateOfBirth":"%s","bio":"billing","city":"Bengaluru",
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
