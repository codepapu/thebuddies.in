package in.thebuddies.api.pay;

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
 * P07 payment AuthZ + stub escrow path.
 *
 * @author code.papu
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class PaymentAuthzTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private OtpStore otpStore;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void paymentEscrowAndPayoutAuthz() throws Exception {
		mockMvc.perform(get("/api/v1/payments/status"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.currency").value("INR"))
			.andExpect(jsonPath("$.liveCheckoutAllowed").value(false));

		mockMvc.perform(get("/api/v1/payments/earnings-preview")
				.param("amountPaise", "50000")
				.param("whoPays", "EACH_OWN"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.youEarnPaise").value(41000));

		mockMvc.perform(post("/api/v1/payments/booking")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"bookingId\":\"00000000-0000-0000-0000-000000000001\",\"amountPaise\":50000}"))
			.andExpect(status().isUnauthorized());

		String admin = login("admin@thebuddies.in");
		String seeker = login("pay-seeker-p07@example.com");
		String stranger = login("pay-stranger-p07@example.com");
		String companionId = setupVerified(admin, "Pay Companion", true);
		setupVerifiedUser(seeker, "Pay Seeker", false);
		setupVerifiedUser(stranger, "Pay Stranger", false);

		String starts = Instant.now().plus(26, ChronoUnit.HOURS).toString();
		MvcResult created = mockMvc.perform(post("/api/v1/bookings")
				.header("Authorization", "Bearer " + seeker)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{"companionId":"%s","activity":"GYM","startsAt":"%s","durationHours":1,
					"mode":"ONLINE","platonicAck":true,"whoPays":"SEEKER_TREATS"}
					""".formatted(companionId, starts)))
			.andExpect(status().isOk())
			.andReturn();
		String bookingId = objectMapper.readTree(created.getResponse().getContentAsString()).path("id").asText();

		mockMvc.perform(post("/api/v1/payments/booking")
				.header("Authorization", "Bearer " + stranger)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"bookingId\":\"" + bookingId + "\",\"amountPaise\":50000,\"idempotencyKey\":\"p07-stranger\"}"))
			.andExpect(status().isForbidden());

		MvcResult pay = mockMvc.perform(post("/api/v1/payments/booking")
				.header("Authorization", "Bearer " + seeker)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"bookingId\":\"" + bookingId + "\",\"amountPaise\":50000,\"idempotencyKey\":\"p07-ok\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("PENDING"))
			.andExpect(jsonPath("$.currency").value("INR"))
			.andReturn();
		String intentId = objectMapper.readTree(pay.getResponse().getContentAsString()).path("id").asText();

		mockMvc.perform(post("/api/v1/payments/intents/" + intentId + "/confirm")
				.header("Authorization", "Bearer " + stranger)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
			.andExpect(status().isForbidden());

		mockMvc.perform(post("/api/v1/payments/intents/" + intentId + "/confirm")
				.header("Authorization", "Bearer " + seeker)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("CAPTURED"));

		mockMvc.perform(get("/api/v1/payments/escrow/" + bookingId)
				.header("Authorization", "Bearer " + seeker))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("HELD"));

		mockMvc.perform(post("/api/v1/payouts/me/kyc")
				.header("Authorization", "Bearer " + admin)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"pan\":\"ABCDE1234F\",\"upi\":\"companion@upi\",\"schedule\":\"INSTANT\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.verified").value(true));

		mockMvc.perform(get("/api/v1/payouts/me").header("Authorization", "Bearer " + admin))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.marketplaceNote").exists());

		mockMvc.perform(post("/api/v1/public/payments/razorpay/webhook")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"event\":\"payment.failed\",\"payload\":{\"payment\":{\"entity\":{\"id\":\"pay_x\",\"order_id\":\"missing\"}}}}"))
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

	private String setupVerified(String token, String name, boolean companion) throws Exception {
		return setupVerifiedUser(token, name, companion);
	}

	private String setupVerifiedUser(String token, String name, boolean companion) throws Exception {
		String dob = LocalDate.now().minusYears(22).toString();
		mockMvc.perform(put("/api/v1/me")
				.header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{"displayName":"%s","dateOfBirth":"%s","bio":"pay","city":"Bengaluru",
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
		String adminToken = login("admin@thebuddies.in");
		mockMvc.perform(post("/api/v1/admin/profiles/" + userId + "/verify")
				.header("Authorization", "Bearer " + adminToken))
			.andExpect(status().isOk());
		return userId;
	}
}
