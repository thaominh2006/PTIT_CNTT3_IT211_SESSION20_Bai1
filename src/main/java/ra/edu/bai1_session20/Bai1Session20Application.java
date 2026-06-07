package ra.edu.bai1_session20;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Bai1Session20Application {

    public static void main(String[] args) {
        SpringApplication.run(Bai1Session20Application.class, args);
        System.out.println("=== Employee Management System with JWT Authentication ===");
        System.out.println("Application started successfully!");
        System.out.println("API endpoints:");
        System.out.println("  POST /api/auth/login  - Login to get tokens");
        System.out.println("  POST /api/auth/refresh - Refresh access token");
        System.out.println("  POST /api/auth/logout - Logout and revoke tokens");
        System.out.println("  GET  /api/auth/test  - Test authenticated API");
    }
}