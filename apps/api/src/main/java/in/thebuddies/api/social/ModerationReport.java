package in.thebuddies.api.social;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Report queue item (message / user / booking).
 *
 * @author code.papu
 */
@Entity
@Table(name = "moderation_reports")
public class ModerationReport {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "reporter_id", nullable = false)
	private UUID reporterId;

	@Column(name = "target_user_id")
	private UUID targetUserId;

	@Column(name = "booking_id")
	private UUID bookingId;

	@Column(name = "message_id")
	private UUID messageId;

	@Column(nullable = false, length = 64)
	private String reason;

	@Column(length = 1000)
	private String details;

	@Column(nullable = false, length = 32)
	private String status = "OPEN";

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	public UUID getId() {
		return id;
	}

	public UUID getReporterId() {
		return reporterId;
	}

	public void setReporterId(UUID reporterId) {
		this.reporterId = reporterId;
	}

	public UUID getTargetUserId() {
		return targetUserId;
	}

	public void setTargetUserId(UUID targetUserId) {
		this.targetUserId = targetUserId;
	}

	public UUID getBookingId() {
		return bookingId;
	}

	public void setBookingId(UUID bookingId) {
		this.bookingId = bookingId;
	}

	public UUID getMessageId() {
		return messageId;
	}

	public void setMessageId(UUID messageId) {
		this.messageId = messageId;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public String getDetails() {
		return details;
	}

	public void setDetails(String details) {
		this.details = details;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}
}
