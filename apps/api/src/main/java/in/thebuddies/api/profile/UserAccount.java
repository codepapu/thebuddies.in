package in.thebuddies.api.profile;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import in.thebuddies.api.identity.AuthProvider;
import in.thebuddies.api.identity.UserRole;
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
 * Core user + profile verification state (P01).
 *
 * @author code.papu
 */
@Entity
@Table(name = "user_accounts")
@Getter
@Setter
public class UserAccount {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(nullable = false, unique = true, length = 320)
	private String email;

	@Column(name = "display_name", length = 120)
	private String displayName;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private ProfileStatus status = ProfileStatus.DRAFT;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private UserRole role = UserRole.USER;

	@Enumerated(EnumType.STRING)
	@Column(name = "auth_provider", nullable = false, length = 32)
	private AuthProvider authProvider = AuthProvider.EMAIL;

	@Column(name = "google_sub", length = 128, unique = true)
	private String googleSub;

	@Column(name = "telegram_id", length = 64, unique = true)
	private String telegramId;

	@Column(name = "date_of_birth")
	private LocalDate dateOfBirth;

	@Column(name = "age_attested", nullable = false)
	private boolean ageAttested;

	@Column(name = "seeker_enabled", nullable = false)
	private boolean seekerEnabled = true;

	@Column(name = "companion_enabled", nullable = false)
	private boolean companionEnabled;

	@Column(length = 500)
	private String bio;

	@Column(name = "gender_self", length = 64)
	private String genderSelf;

	@Column(length = 120)
	private String city;

	@Column(name = "service_localities", length = 500)
	private String serviceLocalities;

	@Column(length = 500)
	private String activities;

	@Column(name = "skills_tags", length = 500)
	private String skillsTags;

	@Column(name = "modes_offered", length = 64)
	private String modesOffered = "CHAT";

	@Column(name = "avatar_key", length = 512)
	private String avatarKey;

	@Column(name = "photo_keys", length = 2000)
	private String photoKeys;

	@Column(name = "id_document_key", length = 512)
	private String idDocumentKey;

	@Column(name = "liveness_selfie_key", length = 512)
	private String livenessSelfieKey;

	@Column(name = "intro_media_key", length = 512)
	private String introMediaKey;

	@Column(name = "portfolio_url", length = 512)
	private String portfolioUrl;

	@Column(name = "photo_visibility", nullable = false, length = 32)
	private String photoVisibility = "PUBLIC";

	@Column(name = "ghost_mode", nullable = false)
	private boolean ghostMode;

	@Column(name = "display_name_privacy", nullable = false)
	private boolean displayNamePrivacy = true;

	@Column(name = "prefer_women_companions", nullable = false)
	private boolean preferWomenCompanions;

	@Column(name = "terms_version_accepted", length = 32)
	private String termsVersionAccepted;

	@Column(name = "reject_reason", length = 1000)
	private String rejectReason;

	@Column(name = "delete_extended_once", nullable = false)
	private boolean deleteExtendedOnce;

	@Column(name = "reminder_6h_sent", nullable = false)
	private boolean reminder6hSent;

	@Column(name = "reminder_20h_sent", nullable = false)
	private boolean reminder20hSent;

	@Column(name = "training_quiz_passed", nullable = false)
	private boolean trainingQuizPassed;

	@Column(name = "background_self_declared", nullable = false)
	private boolean backgroundSelfDeclared;

	@Column(name = "vibe_answers_json", length = 4000)
	private String vibeAnswersJson;

	@Column(name = "vibe_taken_at")
	private Instant vibeTakenAt;

	@Column(name = "safety_hold", nullable = false)
	private boolean safetyHold;

	@Column(name = "companion_fitness_ok", nullable = false)
	private boolean companionFitnessOk = true;

	@Column(name = "romance_intent_flag", nullable = false)
	private boolean romanceIntentFlag;

	@Column(name = "consent_age", nullable = false)
	private boolean consentAge;

	@Column(name = "consent_marketing", nullable = false)
	private boolean consentMarketing;

	@Column(name = "consent_vibe", nullable = false)
	private boolean consentVibe;

	@Column(name = "badge_email", nullable = false)
	private boolean badgeEmail;

	@Column(name = "badge_google", nullable = false)
	private boolean badgeGoogle;

	@Column(name = "badge_id", nullable = false)
	private boolean badgeId;

	@Column(name = "badge_training", nullable = false)
	private boolean badgeTraining;

	@Column(name = "badge_face", nullable = false)
	private boolean badgeFace;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	@Column(name = "verified_at")
	private Instant verifiedAt;

	@Column(name = "delete_after")
	private Instant deleteAfter;

	@Column(length = 250)
	private String languages = "en,hi";

	@Column(name = "online_now", nullable = false)
	private boolean onlineNow;

	@Column(name = "last_seen_at")
	private Instant lastSeenAt;

	@Column(name = "last_seen_visible", nullable = false)
	private boolean lastSeenVisible = true;

	@Column(name = "auto_reply_until")
	private Instant autoReplyUntil;

	@Column(name = "auto_reply_message", length = 250)
	private String autoReplyMessage;

	@Column(name = "credit_balance", nullable = false)
	private int creditBalance = 100;

	@Column(name = "seeker_strikes", nullable = false)
	private int seekerStrikes;

	@Column(name = "companion_strikes", nullable = false)
	private int companionStrikes;

	@Column(name = "bookings_completed", nullable = false)
	private int bookingsCompleted;

	@Column(name = "subscription_tier", nullable = false, length = 32)
	private String subscriptionTier = "SILVER";

	@Column(name = "service_area_lat")
	private Double serviceAreaLat;

	@Column(name = "service_area_lng")
	private Double serviceAreaLng;

	@Column(name = "hourly_rate_inr")
	private Integer hourlyRateInr;

	@Column(name = "s_band", length = 8)
	private String sBand;

	@Column(name = "vacation_pause", nullable = false)
	private boolean vacationPause;

	@Column(name = "cities_served", length = 500)
	private String citiesServed;

	@Column(name = "offline_sessions_completed", nullable = false)
	private int offlineSessionsCompleted;

	@Column(name = "visitor_mode", nullable = false)
	private boolean visitorMode;

	@Column(name = "pending_subscription_tier", length = 32)
	private String pendingSubscriptionTier;

	@Column(name = "subscription_period_end")
	private Instant subscriptionPeriodEnd;

	@Column(name = "subscription_cancel_at_period_end", nullable = false)
	private boolean subscriptionCancelAtPeriodEnd;

	@Column(name = "subscription_grace_until")
	private Instant subscriptionGraceUntil;

	@Column(name = "coin_spend_today", nullable = false)
	private int coinSpendToday;

	@Column(name = "coin_spend_week", nullable = false)
	private int coinSpendWeek;

	@Column(name = "coin_spend_day_key", length = 16)
	private String coinSpendDayKey;

	@Column(name = "coin_spend_week_key", length = 16)
	private String coinSpendWeekKey;

	@Column(name = "daily_coin_cap")
	private Integer dailyCoinCap;

	@Column(name = "weekly_coin_cap")
	private Integer weeklyCoinCap;

	@Column(name = "referred_by_user_id")
	private UUID referredByUserId;

	@Column(name = "referral_code", length = 32)
	private String referralCode;

	@Column(name = "referral_rewarded", nullable = false)
	private boolean referralRewarded;

	@Column(name = "featured_until")
	private Instant featuredUntil;

	@Column(name = "new_companion_boost_until")
	private Instant newCompanionBoostUntil;

	@Column(name = "s5_elite_flag", nullable = false)
	private boolean s5EliteFlag;

	@Column(name = "companion_rating_avg")
	private Double companionRatingAvg;

	@Column(name = "business_seats")
	private Integer businessSeats;

	@Column(name = "business_contract_start")
	private Instant businessContractStart;

	@Column(name = "business_contract_end")
	private Instant businessContractEnd;

	@Column(name = "business_sla_notes", length = 2000)
	private String businessSlaNotes;

	@Column(nullable = false)
	private boolean suspended;

	@Column(name = "shadow_banned", nullable = false)
	private boolean shadowBanned;

	@Column(name = "suspend_reason", length = 500)
	private String suspendReason;

	@Column(name = "demo_profile", nullable = false)
	private boolean demoProfile;

	@Column(name = "device_fingerprint_hint", length = 128)
	private String deviceFingerprintHint;

	@Column(name = "pwd_friendly_meetup", nullable = false)
	private boolean pwdFriendlyMeetup;

	@Column(name = "deleted_at")
	private Instant deletedAt;

	@Column(name = "ban_appeal_used", nullable = false)
	private boolean banAppealUsed;

	@Column(name = "pan_last4", length = 4)
	private String panLast4;

	@Column(name = "payout_upi", length = 120)
	private String payoutUpi;

	@Column(name = "payout_account_verified", nullable = false)
	private boolean payoutAccountVerified;

	@Column(name = "payout_schedule", nullable = false, length = 16)
	private String payoutSchedule = "WEEKLY";

	@Column(name = "strong_kyc_verified", nullable = false)
	private boolean strongKycVerified;

	@Column(name = "digilocker_ref", length = 128)
	private String digilockerRef;

	@Column(name = "phone_e164", length = 20)
	private String phoneE164;

	@Column(name = "phone_verified", nullable = false)
	private boolean phoneVerified;

	@Column(name = "inr_spend_today", nullable = false)
	private int inrSpendToday;

	@Column(name = "inr_spend_week", nullable = false)
	private int inrSpendWeek;

	@Column(name = "inr_spend_day_key", length = 16)
	private String inrSpendDayKey;

	@Column(name = "inr_spend_week_key", length = 16)
	private String inrSpendWeekKey;

	@Column(name = "daily_inr_cap")
	private Integer dailyInrCap;

	@Column(name = "weekly_inr_cap")
	private Integer weeklyInrCap;

	@Column(name = "payout_balance_paise", nullable = false)
	private long payoutBalancePaise;
}
