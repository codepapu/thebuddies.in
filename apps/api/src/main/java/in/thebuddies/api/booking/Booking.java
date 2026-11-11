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
import lombok.Getter;
import lombok.Setter;

/**
 * Platonic hangout booking request.
 *
 * @author code.papu
 */
@Entity
@Table(name = "bookings")
@Getter
@Setter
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

	@Column(name = "meetup_venue_type", length = 32)
	private String meetupVenueType;

	@Column(name = "meetup_name", length = 250)
	private String meetupName;

	@Column(name = "meetup_lat")
	private Double meetupLat;

	@Column(name = "meetup_lng")
	private Double meetupLng;

	@Column(name = "meetup_photo_key", length = 512)
	private String meetupPhotoKey;

	@Column(name = "check_in_at")
	private Instant checkInAt;

	@Column(name = "check_out_at")
	private Instant checkOutAt;

	@Column(name = "share_trip_consent", nullable = false)
	private boolean shareTripConsent;

	@Column(name = "live_lat")
	private Double liveLat;

	@Column(name = "live_lng")
	private Double liveLng;

	@Column(name = "live_until")
	private Instant liveUntil;

	@Column(name = "force_majeure", nullable = false)
	private boolean forceMajeure;

	@Column(name = "illness_cancel", nullable = false)
	private boolean illnessCancel;

	@Column(name = "compassion_cancel", nullable = false)
	private boolean compassionCancel;

	@Column(name = "first_meet", nullable = false)
	private boolean firstMeet;

	@Column(name = "buffer_minutes", nullable = false)
	private int bufferMinutes = 30;

	@Column(name = "seeker_checkout_at")
	private Instant seekerCheckoutAt;

	@Column(name = "companion_checkout_at")
	private Instant companionCheckoutAt;

	@Column(name = "amount_paise")
	private Integer amountPaise;

	@Column(nullable = false, length = 3)
	private String currency = "INR";

	@Column(name = "payment_required", nullable = false)
	private boolean paymentRequired;
}
