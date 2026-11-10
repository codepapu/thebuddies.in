package in.thebuddies.api.booking;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Platonic hangout booking request.
 *
 * @author code.papu
 */
@Entity
@Table(name = "bookings")
public class Booking {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "seeker_id", nullable = false)
	private UUID seekerId;

	@Column(name = "companion_id", nullable = false)
	private UUID companionId;

	@Column(nullable = false, length = 64)
	private String activity;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private BookingStatus status = BookingStatus.PENDING;

	@Column(nullable = false, length = 32)
	private String mode = "ONLINE";

	@Column(name = "duration_hours", nullable = false)
	private int durationHours;

	@Column(name = "starts_at", nullable = false)
	private Instant startsAt;

	@Column(name = "ends_at", nullable = false)
	private Instant endsAt;

	@Column(length = 1000)
	private String notes;

	@Column(name = "dress_code", length = 250)
	private String dressCode;

	@Column(name = "dietary_notes", length = 250)
	private String dietaryNotes;

	@Column(name = "fitness_notes", length = 250)
	private String fitnessNotes;

	@Column(name = "who_pays", nullable = false, length = 32)
	private String whoPays = "EACH_OWN";

	@Column(name = "waive_fee", nullable = false)
	private boolean waiveFee;

	@Column(name = "same_day_honest", nullable = false)
	private boolean sameDayHonest;

	@Column(name = "platonic_ack", nullable = false)
	private boolean platonicAck;

	@Column(name = "reschedule_proposed_at")
	private Instant rescheduleProposedAt;

	@Column(name = "reschedule_starts_at")
	private Instant rescheduleStartsAt;

	@Column(name = "reschedule_by")
	private UUID rescheduleBy;

	@Column(name = "reschedule_used", nullable = false)
	private boolean rescheduleUsed;

	@Column(name = "rain_check_used", nullable = false)
	private boolean rainCheckUsed;

	@Column(name = "overtime_minutes")
	private Integer overtimeMinutes;

	@Column(name = "overtime_accepted", nullable = false)
	private boolean overtimeAccepted;

	@Column(name = "accept_deadline")
	private Instant acceptDeadline;

	@Column(name = "cancel_reason", length = 500)
	private String cancelReason;

	@Column(name = "cancel_credit_percent")
	private Integer cancelCreditPercent;

	@Column(name = "end_early_reason", length = 500)
	private String endEarlyReason;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt = Instant.now();

	public UUID getId() {
		return id;
	}

	public UUID getSeekerId() {
		return seekerId;
	}

	public void setSeekerId(UUID seekerId) {
		this.seekerId = seekerId;
	}

	public UUID getCompanionId() {
		return companionId;
	}

	public void setCompanionId(UUID companionId) {
		this.companionId = companionId;
	}

	public String getActivity() {
		return activity;
	}

	public void setActivity(String activity) {
		this.activity = activity;
	}

	public BookingStatus getStatus() {
		return status;
	}

	public void setStatus(BookingStatus status) {
		this.status = status;
	}

	public String getMode() {
		return mode;
	}

	public void setMode(String mode) {
		this.mode = mode;
	}

	public int getDurationHours() {
		return durationHours;
	}

	public void setDurationHours(int durationHours) {
		this.durationHours = durationHours;
	}

	public Instant getStartsAt() {
		return startsAt;
	}

	public void setStartsAt(Instant startsAt) {
		this.startsAt = startsAt;
	}

	public Instant getEndsAt() {
		return endsAt;
	}

	public void setEndsAt(Instant endsAt) {
		this.endsAt = endsAt;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

	public String getDressCode() {
		return dressCode;
	}

	public void setDressCode(String dressCode) {
		this.dressCode = dressCode;
	}

	public String getDietaryNotes() {
		return dietaryNotes;
	}

	public void setDietaryNotes(String dietaryNotes) {
		this.dietaryNotes = dietaryNotes;
	}

	public String getFitnessNotes() {
		return fitnessNotes;
	}

	public void setFitnessNotes(String fitnessNotes) {
		this.fitnessNotes = fitnessNotes;
	}

	public String getWhoPays() {
		return whoPays;
	}

	public void setWhoPays(String whoPays) {
		this.whoPays = whoPays;
	}

	public boolean isWaiveFee() {
		return waiveFee;
	}

	public void setWaiveFee(boolean waiveFee) {
		this.waiveFee = waiveFee;
	}

	public boolean isSameDayHonest() {
		return sameDayHonest;
	}

	public void setSameDayHonest(boolean sameDayHonest) {
		this.sameDayHonest = sameDayHonest;
	}

	public boolean isPlatonicAck() {
		return platonicAck;
	}

	public void setPlatonicAck(boolean platonicAck) {
		this.platonicAck = platonicAck;
	}

	public Instant getRescheduleProposedAt() {
		return rescheduleProposedAt;
	}

	public void setRescheduleProposedAt(Instant rescheduleProposedAt) {
		this.rescheduleProposedAt = rescheduleProposedAt;
	}

	public Instant getRescheduleStartsAt() {
		return rescheduleStartsAt;
	}

	public void setRescheduleStartsAt(Instant rescheduleStartsAt) {
		this.rescheduleStartsAt = rescheduleStartsAt;
	}

	public UUID getRescheduleBy() {
		return rescheduleBy;
	}

	public void setRescheduleBy(UUID rescheduleBy) {
		this.rescheduleBy = rescheduleBy;
	}

	public boolean isRescheduleUsed() {
		return rescheduleUsed;
	}

	public void setRescheduleUsed(boolean rescheduleUsed) {
		this.rescheduleUsed = rescheduleUsed;
	}

	public boolean isRainCheckUsed() {
		return rainCheckUsed;
	}

	public void setRainCheckUsed(boolean rainCheckUsed) {
		this.rainCheckUsed = rainCheckUsed;
	}

	public Integer getOvertimeMinutes() {
		return overtimeMinutes;
	}

	public void setOvertimeMinutes(Integer overtimeMinutes) {
		this.overtimeMinutes = overtimeMinutes;
	}

	public boolean isOvertimeAccepted() {
		return overtimeAccepted;
	}

	public void setOvertimeAccepted(boolean overtimeAccepted) {
		this.overtimeAccepted = overtimeAccepted;
	}

	public Instant getAcceptDeadline() {
		return acceptDeadline;
	}

	public void setAcceptDeadline(Instant acceptDeadline) {
		this.acceptDeadline = acceptDeadline;
	}

	public String getCancelReason() {
		return cancelReason;
	}

	public void setCancelReason(String cancelReason) {
		this.cancelReason = cancelReason;
	}

	public Integer getCancelCreditPercent() {
		return cancelCreditPercent;
	}

	public void setCancelCreditPercent(Integer cancelCreditPercent) {
		this.cancelCreditPercent = cancelCreditPercent;
	}

	public String getEndEarlyReason() {
		return endEarlyReason;
	}

	public void setEndEarlyReason(String endEarlyReason) {
		this.endEarlyReason = endEarlyReason;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Instant updatedAt) {
		this.updatedAt = updatedAt;
	}
}
