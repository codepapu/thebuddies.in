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

/**
 * Core user + profile verification state (P01).
 *
 * @author code.papu
 */
@Entity
@Table(name = "user_accounts")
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

	public UUID getId() {
		return id;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getDisplayName() {
		return displayName;
	}

	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}

	public ProfileStatus getStatus() {
		return status;
	}

	public void setStatus(ProfileStatus status) {
		this.status = status;
	}

	public UserRole getRole() {
		return role;
	}

	public void setRole(UserRole role) {
		this.role = role;
	}

	public AuthProvider getAuthProvider() {
		return authProvider;
	}

	public void setAuthProvider(AuthProvider authProvider) {
		this.authProvider = authProvider;
	}

	public String getGoogleSub() {
		return googleSub;
	}

	public void setGoogleSub(String googleSub) {
		this.googleSub = googleSub;
	}

	public String getTelegramId() {
		return telegramId;
	}

	public void setTelegramId(String telegramId) {
		this.telegramId = telegramId;
	}

	public LocalDate getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(LocalDate dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}

	public boolean isAgeAttested() {
		return ageAttested;
	}

	public void setAgeAttested(boolean ageAttested) {
		this.ageAttested = ageAttested;
	}

	public boolean isSeekerEnabled() {
		return seekerEnabled;
	}

	public void setSeekerEnabled(boolean seekerEnabled) {
		this.seekerEnabled = seekerEnabled;
	}

	public boolean isCompanionEnabled() {
		return companionEnabled;
	}

	public void setCompanionEnabled(boolean companionEnabled) {
		this.companionEnabled = companionEnabled;
	}

	public String getBio() {
		return bio;
	}

	public void setBio(String bio) {
		this.bio = bio;
	}

	public String getGenderSelf() {
		return genderSelf;
	}

	public void setGenderSelf(String genderSelf) {
		this.genderSelf = genderSelf;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getServiceLocalities() {
		return serviceLocalities;
	}

	public void setServiceLocalities(String serviceLocalities) {
		this.serviceLocalities = serviceLocalities;
	}

	public String getActivities() {
		return activities;
	}

	public void setActivities(String activities) {
		this.activities = activities;
	}

	public String getSkillsTags() {
		return skillsTags;
	}

	public void setSkillsTags(String skillsTags) {
		this.skillsTags = skillsTags;
	}

	public String getModesOffered() {
		return modesOffered;
	}

	public void setModesOffered(String modesOffered) {
		this.modesOffered = modesOffered;
	}

	public String getAvatarKey() {
		return avatarKey;
	}

	public void setAvatarKey(String avatarKey) {
		this.avatarKey = avatarKey;
	}

	public String getPhotoKeys() {
		return photoKeys;
	}

	public void setPhotoKeys(String photoKeys) {
		this.photoKeys = photoKeys;
	}

	public String getIdDocumentKey() {
		return idDocumentKey;
	}

	public void setIdDocumentKey(String idDocumentKey) {
		this.idDocumentKey = idDocumentKey;
	}

	public String getLivenessSelfieKey() {
		return livenessSelfieKey;
	}

	public void setLivenessSelfieKey(String livenessSelfieKey) {
		this.livenessSelfieKey = livenessSelfieKey;
	}

	public String getIntroMediaKey() {
		return introMediaKey;
	}

	public void setIntroMediaKey(String introMediaKey) {
		this.introMediaKey = introMediaKey;
	}

	public String getPortfolioUrl() {
		return portfolioUrl;
	}

	public void setPortfolioUrl(String portfolioUrl) {
		this.portfolioUrl = portfolioUrl;
	}

	public String getPhotoVisibility() {
		return photoVisibility;
	}

	public void setPhotoVisibility(String photoVisibility) {
		this.photoVisibility = photoVisibility;
	}

	public boolean isGhostMode() {
		return ghostMode;
	}

	public void setGhostMode(boolean ghostMode) {
		this.ghostMode = ghostMode;
	}

	public boolean isDisplayNamePrivacy() {
		return displayNamePrivacy;
	}

	public void setDisplayNamePrivacy(boolean displayNamePrivacy) {
		this.displayNamePrivacy = displayNamePrivacy;
	}

	public boolean isPreferWomenCompanions() {
		return preferWomenCompanions;
	}

	public void setPreferWomenCompanions(boolean preferWomenCompanions) {
		this.preferWomenCompanions = preferWomenCompanions;
	}

	public String getTermsVersionAccepted() {
		return termsVersionAccepted;
	}

	public void setTermsVersionAccepted(String termsVersionAccepted) {
		this.termsVersionAccepted = termsVersionAccepted;
	}

	public String getRejectReason() {
		return rejectReason;
	}

	public void setRejectReason(String rejectReason) {
		this.rejectReason = rejectReason;
	}

	public boolean isDeleteExtendedOnce() {
		return deleteExtendedOnce;
	}

	public void setDeleteExtendedOnce(boolean deleteExtendedOnce) {
		this.deleteExtendedOnce = deleteExtendedOnce;
	}

	public boolean isReminder6hSent() {
		return reminder6hSent;
	}

	public void setReminder6hSent(boolean reminder6hSent) {
		this.reminder6hSent = reminder6hSent;
	}

	public boolean isReminder20hSent() {
		return reminder20hSent;
	}

	public void setReminder20hSent(boolean reminder20hSent) {
		this.reminder20hSent = reminder20hSent;
	}

	public boolean isTrainingQuizPassed() {
		return trainingQuizPassed;
	}

	public void setTrainingQuizPassed(boolean trainingQuizPassed) {
		this.trainingQuizPassed = trainingQuizPassed;
	}

	public boolean isBackgroundSelfDeclared() {
		return backgroundSelfDeclared;
	}

	public void setBackgroundSelfDeclared(boolean backgroundSelfDeclared) {
		this.backgroundSelfDeclared = backgroundSelfDeclared;
	}

	public String getVibeAnswersJson() {
		return vibeAnswersJson;
	}

	public void setVibeAnswersJson(String vibeAnswersJson) {
		this.vibeAnswersJson = vibeAnswersJson;
	}

	public Instant getVibeTakenAt() {
		return vibeTakenAt;
	}

	public void setVibeTakenAt(Instant vibeTakenAt) {
		this.vibeTakenAt = vibeTakenAt;
	}

	public boolean isSafetyHold() {
		return safetyHold;
	}

	public void setSafetyHold(boolean safetyHold) {
		this.safetyHold = safetyHold;
	}

	public boolean isCompanionFitnessOk() {
		return companionFitnessOk;
	}

	public void setCompanionFitnessOk(boolean companionFitnessOk) {
		this.companionFitnessOk = companionFitnessOk;
	}

	public boolean isRomanceIntentFlag() {
		return romanceIntentFlag;
	}

	public void setRomanceIntentFlag(boolean romanceIntentFlag) {
		this.romanceIntentFlag = romanceIntentFlag;
	}

	public boolean isConsentAge() {
		return consentAge;
	}

	public void setConsentAge(boolean consentAge) {
		this.consentAge = consentAge;
	}

	public boolean isConsentMarketing() {
		return consentMarketing;
	}

	public void setConsentMarketing(boolean consentMarketing) {
		this.consentMarketing = consentMarketing;
	}

	public boolean isConsentVibe() {
		return consentVibe;
	}

	public void setConsentVibe(boolean consentVibe) {
		this.consentVibe = consentVibe;
	}

	public boolean isBadgeEmail() {
		return badgeEmail;
	}

	public void setBadgeEmail(boolean badgeEmail) {
		this.badgeEmail = badgeEmail;
	}

	public boolean isBadgeGoogle() {
		return badgeGoogle;
	}

	public void setBadgeGoogle(boolean badgeGoogle) {
		this.badgeGoogle = badgeGoogle;
	}

	public boolean isBadgeId() {
		return badgeId;
	}

	public void setBadgeId(boolean badgeId) {
		this.badgeId = badgeId;
	}

	public boolean isBadgeTraining() {
		return badgeTraining;
	}

	public void setBadgeTraining(boolean badgeTraining) {
		this.badgeTraining = badgeTraining;
	}

	public boolean isBadgeFace() {
		return badgeFace;
	}

	public void setBadgeFace(boolean badgeFace) {
		this.badgeFace = badgeFace;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public Instant getVerifiedAt() {
		return verifiedAt;
	}

	public void setVerifiedAt(Instant verifiedAt) {
		this.verifiedAt = verifiedAt;
	}

	public Instant getDeleteAfter() {
		return deleteAfter;
	}

	public void setDeleteAfter(Instant deleteAfter) {
		this.deleteAfter = deleteAfter;
	}

	public String getLanguages() {
		return languages;
	}

	public void setLanguages(String languages) {
		this.languages = languages;
	}

	public boolean isOnlineNow() {
		return onlineNow;
	}

	public void setOnlineNow(boolean onlineNow) {
		this.onlineNow = onlineNow;
	}

	public Instant getLastSeenAt() {
		return lastSeenAt;
	}

	public void setLastSeenAt(Instant lastSeenAt) {
		this.lastSeenAt = lastSeenAt;
	}

	public boolean isLastSeenVisible() {
		return lastSeenVisible;
	}

	public void setLastSeenVisible(boolean lastSeenVisible) {
		this.lastSeenVisible = lastSeenVisible;
	}

	public Instant getAutoReplyUntil() {
		return autoReplyUntil;
	}

	public void setAutoReplyUntil(Instant autoReplyUntil) {
		this.autoReplyUntil = autoReplyUntil;
	}

	public String getAutoReplyMessage() {
		return autoReplyMessage;
	}

	public void setAutoReplyMessage(String autoReplyMessage) {
		this.autoReplyMessage = autoReplyMessage;
	}

	public int getCreditBalance() {
		return creditBalance;
	}

	public void setCreditBalance(int creditBalance) {
		this.creditBalance = creditBalance;
	}

	public int getSeekerStrikes() {
		return seekerStrikes;
	}

	public void setSeekerStrikes(int seekerStrikes) {
		this.seekerStrikes = seekerStrikes;
	}

	public int getCompanionStrikes() {
		return companionStrikes;
	}

	public void setCompanionStrikes(int companionStrikes) {
		this.companionStrikes = companionStrikes;
	}

	public int getBookingsCompleted() {
		return bookingsCompleted;
	}

	public void setBookingsCompleted(int bookingsCompleted) {
		this.bookingsCompleted = bookingsCompleted;
	}
}
