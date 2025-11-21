package queries;

public class RegistrationQuery {
	
	public static final String REGISTER = "INSERT INTO users (username, email, password_hash, role, organization_id) VALUES (?, ?, ?, ?, ?)";
}
