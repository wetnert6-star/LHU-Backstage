import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        System.out.println("生成測試帳號的密碼哈希：\n");
        
        // admin123
        String adminHash = encoder.encode("admin123");
        System.out.println("admin123 的 BCrypt Hash:");
        System.out.println(adminHash);
        System.out.println("SQL: UPDATE users SET password = N'" + adminHash + "', student_id = N'admin' WHERE username = N'admin';\n");
        
        // user123
        String userHash = encoder.encode("user123");
        System.out.println("user123 的 BCrypt Hash:");
        System.out.println(userHash);
        System.out.println("SQL: UPDATE users SET password = N'" + userHash + "', student_id = N'user' WHERE username = N'user';\n");
        
        // student123
        String studentHash = encoder.encode("student123");
        System.out.println("student123 的 BCrypt Hash:");
        System.out.println(studentHash);
        System.out.println("SQL: UPDATE users SET password = N'" + studentHash + "' WHERE username = N'student';\n");
    }
}
