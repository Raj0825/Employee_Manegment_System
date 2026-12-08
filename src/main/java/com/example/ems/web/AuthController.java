package com.example.ems.web;
import com.example.ems.model.AppUser;
import com.example.ems.repo.UserRepo;
import com.example.ems.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
public class AuthController {
    private final UserRepo users;
    private final PasswordEncoder enc;
    private final JwtUtil jwt;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        return users.findByUsername(body.get("username"))
                .filter(u -> enc.matches(body.getOrDefault("password", ""), u.getPassword()))
                .<ResponseEntity<?>>map(u -> ok(u))
                .orElse(ResponseEntity.status(401).body(Map.of("error", "Invalid username or password")));
    }

    // Public registration: always creates an EMPLOYEE (read-only). Role is never taken from the client.
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String username = body.getOrDefault("username", "").trim();
        String password = body.getOrDefault("password", "");
        if (username.length() < 3)
            return ResponseEntity.badRequest().body(Map.of("error", "Username must be at least 3 characters"));
        if (password.length() < 6)
            return ResponseEntity.badRequest().body(Map.of("error", "Password must be at least 6 characters"));
        if (users.findByUsername(username).isPresent())
            return ResponseEntity.status(409).body(Map.of("error", "Username already taken"));
        AppUser u = users.save(new AppUser(null, username, enc.encode(password), "EMPLOYEE"));
        return ok(u);
    }

    private ResponseEntity<?> ok(AppUser u) {
        return ResponseEntity.ok(Map.of("token", jwt.generate(u.getUsername(), u.getRole()),
                "role", u.getRole(), "username", u.getUsername()));
    }
}