package in.thebuddies.api.identity;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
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

		mockMvc.perform(put("/api/v1/me")
				.header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"displayName\":\"Admin Buddy\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.displayName").value("Admin Buddy"));

		mockMvc.perform(post("/api/v1/me/submit-verification")
				.header("Authorization", "Bearer " + token))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("PENDING_REVIEW"));

		mockMvc.perform(get("/api/v1/admin/profiles/pending")
				.header("Authorization", "Bearer " + token))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].id").value(userId));

		mockMvc.perform(post("/api/v1/admin/profiles/" + userId + "/verify")
				.header("Authorization", "Bearer " + token))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("VERIFIED"))
			.andExpect(jsonPath("$.deleteAfter").value(""));
	}
}
