package in.thebuddies.api.identity;

/**
 * How the account authenticated. SMS is never a provider in v1.
 *
 * @author code.papu
 */
public enum AuthProvider {
	EMAIL,
	GOOGLE,
	TELEGRAM
}
