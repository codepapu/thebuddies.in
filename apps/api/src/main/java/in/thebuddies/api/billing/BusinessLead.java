package in.thebuddies.api.billing;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Business tier sales lead (custom quote — not self-serve slider).
 *
 * @author code.papu
 */
@Entity
@Table(name = "business_leads")
@Getter
@Setter
public class BusinessLead {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "user_id")
	private UUID userId;

	@Column(name = "company_name", nullable = false, length = 200)
	private String companyName;

	@Column(name = "contact_email", nullable = false, length = 320)
	private String contactEmail;

	@Column(length = 500)
	private String cities;

	@Column(name = "monthly_hours")
	private Integer monthlyHours;

	@Column(length = 2000)
	private String notes;

	@Column(nullable = false, length = 32)
	private String status = "OPEN";

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();
}
