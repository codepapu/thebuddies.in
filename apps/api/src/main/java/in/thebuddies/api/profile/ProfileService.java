package in.thebuddies.api.profile;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.thebuddies.api.catalog.ActivityWhitelist;
import in.thebuddies.api.catalog.CityRepository;
import in.thebuddies.api.catalog.PriceBand;
import in.thebuddies.api.catalog.PriceBandRepository;
import in.thebuddies.api.media.MediaStorage;
import in.thebuddies.api.nearby.SubscriptionTier;
import lombok.RequiredArgsConstructor;

/**
 * Profile self-service, completeness, submit, admin decisions, anonymize.
 *
 * @author code.papu
 */
@Service
@RequiredArgsConstructor
public class ProfileService {

	public static final String CURRENT_TERMS_VERSION = "2026-11-10";
	private static final int MAX_PHOTOS = 6;

	private final UserAccountRepository users;
	private final MediaStorage media;
	private final CityRepository cities;
	private final PriceBandRepository bands;

	public Map<String, Object> toView(UserAccount account) {
		Map<String, Object> view = new LinkedHashMap<>();
		view.put("id", account.getId().toString());
		view.put("email", account.getEmail());
		view.put("displayName", nullToEmpty(account.getDisplayName()));
		view.put("publicDisplayName", publicDisplayName(account));
		view.put("role", account.getRole().name());
		view.put("status", account.getStatus().name());
		view.put("authProvider", account.getAuthProvider().name());
		view.put("createdAt", account.getCreatedAt().toString());
		view.put("verifiedAt", account.getVerifiedAt() == null ? "" : account.getVerifiedAt().toString());
		view.put("deleteAfter", account.getDeleteAfter() == null ? "" : account.getDeleteAfter().toString());
		view.put("hoursUntilDelete", hoursUntilDelete(account));
		view.put("dateOfBirth", account.getDateOfBirth() == null ? "" : account.getDateOfBirth().toString());
		view.put("ageAttested", account.isAgeAttested());
		view.put("seekerEnabled", account.isSeekerEnabled());
		view.put("companionEnabled", account.isCompanionEnabled());
		view.put("bio", nullToEmpty(account.getBio()));
		view.put("genderSelf", nullToEmpty(account.getGenderSelf()));
		view.put("city", nullToEmpty(account.getCity()));
		view.put("serviceLocalities", nullToEmpty(account.getServiceLocalities()));
		view.put("activities", nullToEmpty(account.getActivities()));
		view.put("skillsTags", nullToEmpty(account.getSkillsTags()));
		view.put("modesOffered", nullToEmpty(account.getModesOffered()));
		view.put("avatarKey", nullToEmpty(account.getAvatarKey()));
		view.put("photoKeys", nullToEmpty(account.getPhotoKeys()));
		view.put("idDocumentKey", nullToEmpty(account.getIdDocumentKey()));
		view.put("livenessSelfieKey", nullToEmpty(account.getLivenessSelfieKey()));
		view.put("introMediaKey", nullToEmpty(account.getIntroMediaKey()));
		view.put("portfolioUrl", nullToEmpty(account.getPortfolioUrl()));
		view.put("photoVisibility", nullToEmpty(account.getPhotoVisibility()));
		view.put("ghostMode", account.isGhostMode());
		view.put("displayNamePrivacy", account.isDisplayNamePrivacy());
		view.put("preferWomenCompanions", account.isPreferWomenCompanions());
		view.put("termsVersionAccepted", nullToEmpty(account.getTermsVersionAccepted()));
		view.put("rejectReason", nullToEmpty(account.getRejectReason()));
		view.put("trainingQuizPassed", account.isTrainingQuizPassed());
		view.put("backgroundSelfDeclared", account.isBackgroundSelfDeclared());
		view.put("vibeAnswersJson", nullToEmpty(account.getVibeAnswersJson()));
		view.put("vibeTakenAt", account.getVibeTakenAt() == null ? "" : account.getVibeTakenAt().toString());
		view.put("safetyHold", account.isSafetyHold());
		view.put("companionFitnessOk", account.isCompanionFitnessOk());
		view.put("romanceIntentFlag", account.isRomanceIntentFlag());
		view.put("consentAge", account.isConsentAge());
		view.put("consentMarketing", account.isConsentMarketing());
		view.put("consentVibe", account.isConsentVibe());
		view.put("badges", Map.of(
			"email", account.isBadgeEmail(),
			"google", account.isBadgeGoogle(),
			"id", account.isBadgeId(),
			"training", account.isBadgeTraining(),
			"face", account.isBadgeFace()));
		view.put("completenessPercent", completenessPercent(account));
		view.put("allowedActivities", ActivityWhitelist.all());
		view.put("languages", nullToEmpty(account.getLanguages()));
		view.put("onlineNow", account.isOnlineNow());
		view.put("lastSeenVisible", account.isLastSeenVisible());
		view.put("creditBalance", account.getCreditBalance());
		view.put("bookingsCompleted", account.getBookingsCompleted());
		view.put("subscriptionTier", account.getSubscriptionTier());
		view.put("serviceAreaLat", account.getServiceAreaLat());
		view.put("serviceAreaLng", account.getServiceAreaLng());
		view.put("hourlyRateInr", account.getHourlyRateInr());
		view.put("sBand", nullToEmpty(account.getSBand()));
		view.put("vacationPause", account.isVacationPause());
		view.put("citiesServed", nullToEmpty(account.getCitiesServed()));
		view.put("offlineSessionsCompleted", account.getOfflineSessionsCompleted());
		view.put("visitorMode", account.isVisitorMode());
		view.put("youEarnPlaceholder", "You earn ~82% after platform fee (draft 18%)");
		view.put("premiumBadge", !"SILVER".equalsIgnoreCase(account.getSubscriptionTier()));
		view.put("featuredUntil", account.getFeaturedUntil() == null ? "" : account.getFeaturedUntil().toString());
		view.put("referralCode", nullToEmpty(account.getReferralCode()));
		view.put("s5EliteFlag", account.isS5EliteFlag());
		view.put("pwdFriendlyMeetup", account.isPwdFriendlyMeetup());
		view.put("demoProfile", account.isDemoProfile());
		view.put("suspended", account.isSuspended());
		view.put("companionRatingAvg", account.getCompanionRatingAvg());
		return view;
	}

	public Map<String, Object> toPublicCard(UserAccount account) {
		Map<String, Object> card = new LinkedHashMap<>();
		card.put("id", account.getId().toString());
		card.put("displayName", publicDisplayName(account));
		card.put("city", nullToEmpty(account.getCity()));
		card.put("activities", nullToEmpty(account.getActivities()));
		card.put("modesOffered", nullToEmpty(account.getModesOffered()));
		card.put("avatarKey", nullToEmpty(account.getAvatarKey()));
		card.put("skillsTags", nullToEmpty(account.getSkillsTags()));
		card.put("badges", Map.of(
			"email", account.isBadgeEmail(),
			"google", account.isBadgeGoogle(),
			"id", account.isBadgeId(),
			"training", account.isBadgeTraining(),
			"face", account.isBadgeFace()));
		card.put("status", account.getStatus().name());
		card.put("subscriptionTier", account.getSubscriptionTier());
		card.put("premiumBadge", !"SILVER".equalsIgnoreCase(account.getSubscriptionTier()));
		card.put("featured", account.getFeaturedUntil() != null && account.getFeaturedUntil().isAfter(Instant.now()));
		card.put("featuredLabel", "Featured");
		card.put("sBand", nullToEmpty(account.getSBand()));
		card.put("hourlyRateInr", account.getHourlyRateInr() == null ? 0 : account.getHourlyRateInr());
		card.put("demo", account.isDemoProfile());
		card.put("demoLabel", account.isDemoProfile() ? "DEMO" : "");
		card.put("pwdFriendlyMeetup", account.isPwdFriendlyMeetup());
		card.put("sessionsCompleted", account.getBookingsCompleted());
		return card;
	}

	@Transactional(readOnly = true)
	public UserAccount requireUser(UUID id) {
		return users.findById(id)
			.filter(u -> u.getStatus() != ProfileStatus.DELETED)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
	}

	@Transactional
	public UserAccount updateProfile(UUID id, ProfileUpdateCommand cmd) {
		UserAccount account = requireUser(id);
		if (cmd.displayName() != null) {
			account.setDisplayName(cmd.displayName().trim());
		}
		if (cmd.dateOfBirth() != null) {
			AgeGate.requireAdult(cmd.dateOfBirth());
			account.setDateOfBirth(cmd.dateOfBirth());
			account.setAgeAttested(true);
			account.setConsentAge(true);
		}
		if (cmd.bio() != null) {
			account.setBio(cmd.bio().trim());
		}
		if (cmd.genderSelf() != null) {
			account.setGenderSelf(cmd.genderSelf().trim());
		}
		if (cmd.city() != null) {
			account.setCity(cmd.city().trim());
		}
		if (cmd.serviceLocalities() != null) {
			account.setServiceLocalities(cmd.serviceLocalities().trim());
		}
		if (cmd.activities() != null) {
			account.setActivities(ActivityWhitelist.normalizeCsv(cmd.activities()));
		}
		if (cmd.skillsTags() != null) {
			account.setSkillsTags(sanitizeTags(cmd.skillsTags()));
		}
		if (cmd.modesOffered() != null) {
			account.setModesOffered(normalizeModes(cmd.modesOffered()));
		}
		if (cmd.seekerEnabled() != null) {
			account.setSeekerEnabled(cmd.seekerEnabled());
		}
		if (cmd.companionEnabled() != null) {
			if (cmd.companionEnabled() && !account.isCompanionFitnessOk()) {
				throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Companion fitness gate blocked");
			}
			if (cmd.companionEnabled() && !account.isTrainingQuizPassed()) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pass companion training quiz first");
			}
			if (cmd.companionEnabled() && !account.isBackgroundSelfDeclared()) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Background self-declaration required");
			}
			account.setCompanionEnabled(cmd.companionEnabled());
		}
		if (cmd.ghostMode() != null) {
			account.setGhostMode(cmd.ghostMode());
		}
		if (cmd.displayNamePrivacy() != null) {
			account.setDisplayNamePrivacy(cmd.displayNamePrivacy());
		}
		if (cmd.preferWomenCompanions() != null) {
			account.setPreferWomenCompanions(cmd.preferWomenCompanions());
		}
		if (cmd.photoVisibility() != null) {
			account.setPhotoVisibility(normalizeVisibility(cmd.photoVisibility()));
		}
		if (cmd.portfolioUrl() != null) {
			String url = cmd.portfolioUrl().trim();
			if (url.toLowerCase(Locale.ROOT).contains("pay") && url.toLowerCase(Locale.ROOT).contains("upi")) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Off-platform payment links not allowed");
			}
			account.setPortfolioUrl(url);
		}
		if (cmd.termsAccepted() != null && cmd.termsAccepted()) {
			account.setTermsVersionAccepted(CURRENT_TERMS_VERSION);
		}
		if (cmd.consentMarketing() != null) {
			account.setConsentMarketing(cmd.consentMarketing());
		}
		if (cmd.consentVibe() != null) {
			account.setConsentVibe(cmd.consentVibe());
		}
		if (cmd.languages() != null) {
			account.setLanguages(cmd.languages().trim());
		}
		if (cmd.lastSeenVisible() != null) {
			account.setLastSeenVisible(cmd.lastSeenVisible());
		}
		if (cmd.autoReplyMessage() != null) {
			account.setAutoReplyMessage(cmd.autoReplyMessage().trim());
		}
		if (cmd.serviceAreaLat() != null && cmd.serviceAreaLng() != null) {
			account.setServiceAreaLat(cmd.serviceAreaLat());
			account.setServiceAreaLng(cmd.serviceAreaLng());
		}
		if (cmd.citiesServed() != null) {
			account.setCitiesServed(cmd.citiesServed().trim());
		}
		if (cmd.visitorMode() != null) {
			SubscriptionTier tier = SubscriptionTier.from(account.getSubscriptionTier());
			if (Boolean.TRUE.equals(cmd.visitorMode())
				&& tier != SubscriptionTier.DIAMOND
				&& tier != SubscriptionTier.BUSINESS) {
				throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Visitor / multi-city mode needs Diamond or Business");
			}
			account.setVisitorMode(cmd.visitorMode());
		}
		if (cmd.vacationPause() != null) {
			account.setVacationPause(cmd.vacationPause());
		}
		if (cmd.pwdFriendlyMeetup() != null) {
			account.setPwdFriendlyMeetup(cmd.pwdFriendlyMeetup());
		}
		if (cmd.hourlyRateInr() != null || cmd.sBand() != null) {
			applyRate(account, cmd.sBand(), cmd.hourlyRateInr());
		}
		return users.save(account);
	}

	private void applyRate(UserAccount account, String sBand, Integer rate) {
		SubscriptionTier tier = SubscriptionTier.from(account.getSubscriptionTier());
		String band = sBand == null || sBand.isBlank()
			? (account.getSBand() == null ? "S1" : account.getSBand())
			: sBand.toUpperCase(Locale.ROOT);
		if (!tier.bands().contains(band)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
				"Band " + band + " locked for " + tier.name() + " — upgrade to unlock");
		}
		if ("S5".equals(band)) {
			Double rating = account.getCompanionRatingAvg();
			if (!account.isS5EliteFlag() || rating == null || rating < 4.5) {
				throw new ResponseStatusException(HttpStatus.FORBIDDEN,
					"S5 elite requires admin flag + rating ≥ 4.5");
			}
		}
		var city = cities.findByCodeIgnoreCase("BLR").orElse(null);
		if (city != null && rate != null) {
			PriceBand pb = bands.findByCityIdOrderByBandAsc(city.getId()).stream()
				.filter(b -> band.equals(b.getBand()))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown S-band"));
			if (rate < pb.getMinInr() || rate > pb.getMaxInr()) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Rate must stay inside " + band + " ₹" + pb.getMinInr() + "–₹" + pb.getMaxInr());
			}
			account.setHourlyRateInr(rate);
		} else if (rate != null) {
			account.setHourlyRateInr(rate);
		}
		account.setSBand(band);
	}

	@Transactional
	public UserAccount submitForReview(UUID id) {
		UserAccount account = requireUser(id);
		if (account.getStatus() == ProfileStatus.VERIFIED) {
			return account;
		}
		if (completenessPercent(account) < 70) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Profile completeness must be at least 70%");
		}
		if (account.getDisplayName() == null || account.getDisplayName().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "displayName required before submit");
		}
		if (account.getDateOfBirth() == null || !AgeGate.isAdult(account.getDateOfBirth())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid 18+ dateOfBirth required");
		}
		if (account.getCity() == null || account.getCity().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "city required");
		}
		if (account.getBio() == null || account.getBio().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "bio required");
		}
		if (account.getIdDocumentKey() == null || account.getIdDocumentKey().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID document upload required");
		}
		if (CURRENT_TERMS_VERSION.equals(account.getTermsVersionAccepted()) == false) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Accept current terms version");
		}
		account.setStatus(ProfileStatus.PENDING_REVIEW);
		account.setRejectReason(null);
		return users.save(account);
	}

	@Transactional(readOnly = true)
	public List<UserAccount> listPendingReview() {
		return users.findByStatusOrderByCreatedAtDesc(ProfileStatus.PENDING_REVIEW);
	}

	@Transactional
	public UserAccount verify(UUID id) {
		UserAccount account = requireUser(id);
		account.setStatus(ProfileStatus.VERIFIED);
		account.setVerifiedAt(Instant.now());
		account.setDeleteAfter(null);
		account.setRejectReason(null);
		account.setBadgeId(account.getIdDocumentKey() != null);
		account.setBadgeFace(account.getLivenessSelfieKey() != null);
		account.setBadgeTraining(account.isTrainingQuizPassed());
		if (account.getReferralCode() == null || account.getReferralCode().isBlank()) {
			account.setReferralCode("TB" + id.toString().replace("-", "").substring(0, 8).toUpperCase());
		}
		if (account.isCompanionEnabled()) {
			account.setNewCompanionBoostUntil(Instant.now().plus(14, ChronoUnit.DAYS));
		}
		return users.save(account);
	}

	@Transactional
	public UserAccount reject(UUID id, String reason) {
		UserAccount account = requireUser(id);
		account.setStatus(ProfileStatus.REJECTED);
		account.setRejectReason(reason == null || reason.isBlank() ? "Rejected by admin" : reason.trim());
		return users.save(account);
	}

	@Transactional
	public UserAccount extendDeleteOnce(UUID id) {
		UserAccount account = requireUser(id);
		if (account.isDeleteExtendedOnce()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "24h already extended once");
		}
		if (account.getDeleteAfter() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No delete deadline to extend");
		}
		account.setDeleteAfter(account.getDeleteAfter().plus(24, ChronoUnit.HOURS));
		account.setDeleteExtendedOnce(true);
		account.setReminder6hSent(false);
		account.setReminder20hSent(false);
		return users.save(account);
	}

	@Transactional
	public void anonymizeDeleted(UserAccount account) {
		deleteKey(account.getAvatarKey());
		deleteKey(account.getIdDocumentKey());
		deleteKey(account.getLivenessSelfieKey());
		deleteKey(account.getIntroMediaKey());
		if (account.getPhotoKeys() != null) {
			for (String key : account.getPhotoKeys().split(",")) {
				if (!key.isBlank()) {
					media.delete(key.trim());
				}
			}
		}
		account.setEmail("deleted-" + account.getId() + "@anon.invalid");
		account.setDisplayName(null);
		account.setBio(null);
		account.setGenderSelf(null);
		account.setCity(null);
		account.setServiceLocalities(null);
		account.setActivities(null);
		account.setSkillsTags(null);
		account.setAvatarKey(null);
		account.setPhotoKeys(null);
		account.setIdDocumentKey(null);
		account.setLivenessSelfieKey(null);
		account.setIntroMediaKey(null);
		account.setPortfolioUrl(null);
		account.setGoogleSub(null);
		account.setTelegramId(null);
		account.setDateOfBirth(null);
		account.setVibeAnswersJson(null);
		account.setStatus(ProfileStatus.DELETED);
		account.setDeleteAfter(null);
		users.save(account);
	}

	@Transactional
	public UserAccount attachMedia(UUID id, String kind, String objectKey) {
		UserAccount account = requireUser(id);
		return switch (kind) {
			case "avatar" -> {
				account.setAvatarKey(objectKey);
				yield users.save(account);
			}
			case "id" -> {
				account.setIdDocumentKey(objectKey);
				yield users.save(account);
			}
			case "liveness" -> {
				account.setLivenessSelfieKey(objectKey);
				yield users.save(account);
			}
			case "intro" -> {
				account.setIntroMediaKey(objectKey);
				yield users.save(account);
			}
			case "gallery" -> {
				List<String> keys = new ArrayList<>();
				if (account.getPhotoKeys() != null && !account.getPhotoKeys().isBlank()) {
					for (String k : account.getPhotoKeys().split(",")) {
						if (!k.isBlank()) {
							keys.add(k.trim());
						}
					}
				}
				if (keys.size() >= MAX_PHOTOS) {
					throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Photo gallery limit is " + MAX_PHOTOS);
				}
				keys.add(objectKey);
				account.setPhotoKeys(String.join(",", keys));
				yield users.save(account);
			}
			default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown media kind");
		};
	}

	@Transactional
	public UserAccount saveVibe(UUID id, String answersJson, boolean romanceIntent, boolean fitnessOk, boolean safetyHold) {
		UserAccount account = requireUser(id);
		if (!account.isConsentVibe()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Consent vibe personalization required");
		}
		account.setVibeAnswersJson(answersJson);
		account.setVibeTakenAt(Instant.now());
		account.setRomanceIntentFlag(romanceIntent);
		account.setCompanionFitnessOk(fitnessOk);
		account.setSafetyHold(safetyHold);
		if (!fitnessOk) {
			account.setCompanionEnabled(false);
		}
		return users.save(account);
	}

	@Transactional
	public UserAccount passTrainingQuiz(UUID id) {
		UserAccount account = requireUser(id);
		account.setTrainingQuizPassed(true);
		account.setBadgeTraining(true);
		return users.save(account);
	}

	@Transactional
	public UserAccount declareBackground(UUID id) {
		UserAccount account = requireUser(id);
		account.setBackgroundSelfDeclared(true);
		return users.save(account);
	}

	@Transactional(readOnly = true)
	public List<UserAccount> listVerifiedCompanions(String city) {
		List<UserAccount> base = (city == null || city.isBlank())
			? users.findByStatusAndCompanionEnabledTrueAndGhostModeFalseOrderByCreatedAtDesc(
				ProfileStatus.VERIFIED)
			: users.findByStatusAndCompanionEnabledTrueAndGhostModeFalseAndCityIgnoreCaseOrderByCreatedAtDesc(
				ProfileStatus.VERIFIED, city.trim());
		return base.stream()
			.filter(u -> !u.isSuspended() && !u.isShadowBanned() && u.getDeletedAt() == null)
			.toList();
	}

	public int completenessPercent(UserAccount account) {
		int score = 0;
		int total = 10;
		if (notBlank(account.getDisplayName())) {
			score++;
		}
		if (account.getDateOfBirth() != null) {
			score++;
		}
		if (notBlank(account.getBio())) {
			score++;
		}
		if (notBlank(account.getCity())) {
			score++;
		}
		if (notBlank(account.getActivities())) {
			score++;
		}
		if (notBlank(account.getAvatarKey()) || notBlank(account.getPhotoKeys())) {
			score++;
		}
		if (notBlank(account.getIdDocumentKey())) {
			score++;
		}
		if (notBlank(account.getModesOffered())) {
			score++;
		}
		if (CURRENT_TERMS_VERSION.equals(account.getTermsVersionAccepted())) {
			score++;
		}
		if (account.isConsentAge()) {
			score++;
		}
		return (int) Math.round((score * 100.0) / total);
	}

	private void deleteKey(String key) {
		if (key != null && !key.isBlank()) {
			media.delete(key);
		}
	}

	private static String publicDisplayName(UserAccount account) {
		String name = account.getDisplayName();
		if (name == null || name.isBlank()) {
			return "";
		}
		if (!account.isDisplayNamePrivacy()) {
			return name;
		}
		String[] parts = name.trim().split("\\s+");
		if (parts.length == 1) {
			return parts[0];
		}
		return parts[0] + " " + parts[parts.length - 1].charAt(0) + ".";
	}

	private static long hoursUntilDelete(UserAccount account) {
		if (account.getDeleteAfter() == null) {
			return -1;
		}
		long hours = ChronoUnit.HOURS.between(Instant.now(), account.getDeleteAfter());
		return Math.max(0, hours);
	}

	private static String normalizeModes(String raw) {
		String upper = raw.trim().toUpperCase(Locale.ROOT);
		return switch (upper) {
			case "CHAT", "VOICE", "VIDEO", "ALL" -> upper;
			default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "modesOffered must be CHAT|VOICE|VIDEO|ALL");
		};
	}

	private static String normalizeVisibility(String raw) {
		String upper = raw.trim().toUpperCase(Locale.ROOT).replace('-', '_');
		return switch (upper) {
			case "PUBLIC", "MEMBERS_ONLY", "AFTER_MATCH" -> upper;
			default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid photoVisibility");
		};
	}

	private static String sanitizeTags(String raw) {
		String lower = raw.toLowerCase(Locale.ROOT);
		if (lower.contains("caste") || lower.contains("religion") || lower.contains("height") || lower.contains("body type")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tags must not include caste/religion/body filters");
		}
		return raw.trim();
	}

	private static boolean notBlank(String s) {
		return s != null && !s.isBlank();
	}

	private static String nullToEmpty(String s) {
		return s == null ? "" : s;
	}

	public record ProfileUpdateCommand(
		String displayName,
		LocalDate dateOfBirth,
		String bio,
		String genderSelf,
		String city,
		String serviceLocalities,
		String activities,
		String skillsTags,
		String modesOffered,
		Boolean seekerEnabled,
		Boolean companionEnabled,
		Boolean ghostMode,
		Boolean displayNamePrivacy,
		Boolean preferWomenCompanions,
		String photoVisibility,
		String portfolioUrl,
		Boolean termsAccepted,
		Boolean consentMarketing,
		Boolean consentVibe,
		String languages,
		Boolean lastSeenVisible,
		String autoReplyMessage,
		Double serviceAreaLat,
		Double serviceAreaLng,
		Integer hourlyRateInr,
		String sBand,
		String citiesServed,
		Boolean vacationPause,
		Boolean visitorMode,
		Boolean pwdFriendlyMeetup) {
	}
}
