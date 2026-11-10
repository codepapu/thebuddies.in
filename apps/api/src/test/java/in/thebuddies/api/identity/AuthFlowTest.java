package in.thebuddies.api.identity;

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

/**
 * P01 auth + profile + admin verify flow.
 *
 * @author code.papu
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class AuthFlowTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private OtpStore otpStore;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void emailOtpLoginProfileSubmitAndAdminVerify() throws Exception {
		String email = "admin@thebuddies.in";

		mockMvc.perform(get("/api/v1/auth/providers"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.emailOtp").value(true))
			.andExpect(jsonPath("$.sms").value(false));

		mockMvc.perform(post("/api/v1/auth/email/request-otp")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"" + email + "\"}"))
			.andExpect(status().isAccepted());

		String code = otpStore.find(email).orElseThrow();

		MvcResult login = mockMvc.perform(post("/api/v1/auth/email/verify-otp")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"" + email + "\",\"code\":\"" + code + "\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.accessToken").isNotEmpty())
			.andExpect(jsonPath("$.user.role").value("ADMIN"))
			.andExpect(jsonPath("$.user.status").value("DRAFT"))
			.andExpect(jsonPath("$.user.deleteAfter").isNotEmpty())
			.andReturn();

		JsonNode body = objectMapper.readTree(login.getResponse().getContentAsString());
		String token = body.path("accessToken").asText();
		String userId = body.path("user").path("id").asText();

		String dob = LocalDate.now().minusYears(20).toString();
		mockMvc.perform(put("/api/v1/me")
				.header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{
					  "displayName":"Admin Buddy",
					  "dateOfBirth":"%s",
					  "bio":"Platonic gym and study buddy.",
					  "city":"Bengaluru",
					  "activities":"GYM,STUDY",
					  "modesOffered":"ALL",
					  "seekerEnabled":true,
					  "termsAccepted":true,
					  "consentMarketing":false,
					  "consentVibe":true
					}
					""".formatted(dob)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.displayName").value("Admin Buddy"))
			.andExpect(jsonPath("$.completenessPercent").isNumber());

		MockMultipartFile file = new MockMultipartFile(
			"file",
			"id.png",
			"image/png",
			new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47});
		mockMvc.perform(multipart("/api/v1/me/media")
				.file(file)
				.param("kind", "id")
				.header("Authorization", "Bearer " + token))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.idDocumentKey").isNotEmpty());

		mockMvc.perform(post("/api/v1/me/submit-verification")
				.header("Authorization", "Bearer " + token))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("PENDING_REVIEW"));

		mockMvc.perform(get("/api/v1/admin/profiles/pending")
				.header("Authorization", "Bearer " + token))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].id").value(userId))
			.andExpect(jsonPath("$[0].hoursUntilDelete").isNumber())
			.andExpect(jsonPath("$[0].idDocumentKey").isNotEmpty());

		mockMvc.perform(post("/api/v1/admin/profiles/" + userId + "/verify")
				.header("Authorization", "Bearer " + token))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("VERIFIED"))
			.andExpect(jsonPath("$.deleteAfter").value(""));

		mockMvc.perform(get("/api/v1/companions")
				.header("Authorization", "Bearer " + token))
			.andExpect(status().isOk());
	}

	@Test
	void under18Rejected() throws Exception {
		String email = "teen@example.com";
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
		String token = objectMapper.readTree(login.getResponse().getContentAsString()).path("accessToken").asText();
		String dob = LocalDate.now().minusYears(16).toString();
		mockMvc.perform(put("/api/v1/me")
				.header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"dateOfBirth\":\"" + dob + "\"}"))
			.andExpect(status().isForbidden());
	}
}
