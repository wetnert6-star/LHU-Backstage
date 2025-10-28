import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BCryptHashGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        String[] passwords = {"admin123", "user123", "student123"};
        String[] studentIds = {"admin", "user", "student"};
        
        System.out.println("=== BCrypt Hash Generator ===\n");
        
        for (int i = 0; i < passwords.length; i++) {
            String hash = encoder.encode(passwords[i]);
            System.out.println("Password: " + passwords[i]);
            System.out.println("Hash: " + hash);
            System.out.println("SQL: UPDATE users SET password = N'" + hash + "' WHERE student_id = N'" + studentIds[i] + "';");
            System.out.println();
        }
        
        // Verification test
        System.out.println("\n=== Verification Test ===");
        String testHash = encoder.encode("admin123");
        boolean matches = encoder.matches("admin123", testHash);
        System.out.println("Test password: admin123");
        System.out.println("Generated hash: " + testHash);
        System.out.println("Verification: " + (matches ? "SUCCESS" : "FAILED"));
    }
}
