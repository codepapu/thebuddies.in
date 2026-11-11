package in.thebuddies.api.pay;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import in.thebuddies.api.identity.TokenService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

/**
 * INR payments, invoices, tips, DigiLocker stub, optional SMS.
 *
 * @author code.papu
 */
@RestController
@RequestMapping("/api/v1/payments")
@Validated
@RequiredArgsConstructor
public class PaymentController {

	private final PaymentService payments;
	private final InvoiceService invoices;
	private final EscrowService escrow;
	private final EarningsPreviewService earnings;
	private final KycGateService kyc;
	private final OptionalSmsService sms;
	private final TokenService tokens;

	public record CreatePayBody(
		@NotNull UUID bookingId,
		@Size(max = 64) String idempotencyKey,
		@Min(100) Integer amountPaise) {
	}

	public record ConfirmBody(
		@Size(max = 64) String razorpayPaymentId,
		@Size(max = 128) String razorpaySignature) {
	}

	public record TipBody(
		@NotNull UUID toUserId,
		@Min(100) int amountPaise,
		UUID bookingId) {
	}

	public record DigiBody(@Size(max = 128) String ref) {
	}

	public record SmsRequestBody(@Size(max = 20) String phoneE164) {
	}

	public record SmsVerifyBody(@Size(min = 4, max = 8) String code) {
	}

	public record CapsBody(Integer dailyInrCapPaise, Integer weeklyInrCapPaise) {
	}

	@GetMapping("/status")
	public Map<String, Object> status() {
		return payments.status();
	}

	@GetMapping("/earnings-preview")
	public Map<String, Object> preview(
		@RequestParam @Min(100) int amountPaise,
		@RequestParam(required = false) String whoPays) {
		return earnings.preview(amountPaise, whoPays);
	}

	@PostMapping("/booking")
	public Map<String, Object> create(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody @Validated CreatePayBody body) {
		return payments.createBookingPayment(
			tokens.requireUserId(jwt),
			body.bookingId(),
			body.idempotencyKey(),
			body.amountPaise());
	}

	@PostMapping("/intents/{id}/confirm")
	public Map<String, Object> confirm(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID id,
		@RequestBody(required = false) ConfirmBody body) {
		return payments.confirmStubOrVerify(
			tokens.requireUserId(jwt),
			id,
			body == null ? null : body.razorpayPaymentId(),
			body == null ? null : body.razorpaySignature());
	}

	@GetMapping("/escrow/{bookingId}")
	public Map<String, Object> escrowView(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID bookingId) {
		tokens.requireUserId(jwt);
		return escrow.viewForBooking(bookingId);
	}

	@PostMapping("/tips")
	public Map<String, Object> tip(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody @Validated TipBody body) {
		return payments.tipInr(
			tokens.requireUserId(jwt),
			body.toUserId(),
			body.amountPaise(),
			body.bookingId());
	}

	@GetMapping("/invoices")
	public List<Map<String, Object>> listInvoices(@AuthenticationPrincipal Jwt jwt) {
		return invoices.list(tokens.requireUserId(jwt));
	}

	@GetMapping("/invoices/{id}")
	public Map<String, Object> invoice(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID id) {
		return invoices.get(tokens.requireUserId(jwt), id);
	}

	@GetMapping(value = "/invoices/{id}/text", produces = MediaType.TEXT_PLAIN_VALUE)
	public String invoiceText(
		@AuthenticationPrincipal Jwt jwt,
		@PathVariable UUID id) {
		return invoices.plainText(tokens.requireUserId(jwt), id);
	}

	@PostMapping("/me/digilocker")
	public Map<String, Object> digilocker(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody(required = false) DigiBody body) {
		return kyc.markDigilockerStub(
			tokens.requireUserId(jwt),
			body == null ? null : body.ref());
	}

	@GetMapping("/sms/status")
	public Map<String, Object> smsStatus() {
		return sms.status();
	}

	@PostMapping("/sms/request-otp")
	public Map<String, String> smsRequest(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody @Validated SmsRequestBody body) {
		return sms.requestOtp(tokens.requireUserId(jwt), body.phoneE164());
	}

	@PostMapping("/sms/verify-otp")
	public Map<String, Object> smsVerify(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody @Validated SmsVerifyBody body) {
		return sms.verifyOtp(tokens.requireUserId(jwt), body.code());
	}

	@PostMapping("/me/inr-caps")
	public Map<String, Object> caps(
		@AuthenticationPrincipal Jwt jwt,
		@RequestBody CapsBody body) {
		return payments.setInrCaps(
			tokens.requireUserId(jwt),
			body.dailyInrCapPaise(),
			body.weeklyInrCapPaise());
	}
}
