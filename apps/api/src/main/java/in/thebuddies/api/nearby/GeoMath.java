package in.thebuddies.api.nearby;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Haversine + approx pin jitter (never publish exact home GPS).
 *
 * @author code.papu
 */
public final class GeoMath {

	private static final double EARTH_KM = 6371.0;

	private GeoMath() {
	}

	public static double distanceKm(double lat1, double lng1, double lat2, double lng2) {
		double dLat = Math.toRadians(lat2 - lat1);
		double dLng = Math.toRadians(lng2 - lng1);
		double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
			+ Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
			* Math.sin(dLng / 2) * Math.sin(dLng / 2);
		double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
		return EARTH_KM * c;
	}

	/** Jitter ~150–350 m for public approx pins. */
	public static double[] approxPin(double lat, double lng) {
		double meters = 150 + ThreadLocalRandom.current().nextDouble() * 200;
		double bearing = ThreadLocalRandom.current().nextDouble() * 2 * Math.PI;
		double dLat = (meters * Math.cos(bearing)) / 111_320.0;
		double dLng = (meters * Math.sin(bearing)) / (111_320.0 * Math.cos(Math.toRadians(lat)));
		return new double[] {lat + dLat, lng + dLng};
	}
}
