package in.thebuddies.api.profile;

import java.time.LocalDate;
import java.time.Period;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Hard 18+ gate (server-side).
 *
 * @author code.papu
 */
public final class AgeGate {

	private AgeGate() {
	}

	public static void requireAdult(LocalDate dateOfBirth) {
		if (dateOfBirth == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dateOfBirth required");
		}
		int years = Period.between(dateOfBirth, LocalDate.now()).getYears();
		if (years < 18) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Must be 18 or older");
		}
	}

	public static boolean isAdult(LocalDate dateOfBirth) {
		if (dateOfBirth == null) {
			return false;
		}
		return Period.between(dateOfBirth, LocalDate.now()).getYears() >= 18;
	}
}
