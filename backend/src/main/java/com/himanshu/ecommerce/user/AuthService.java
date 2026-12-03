package com.himanshu.ecommerce.user;

import com.himanshu.ecommerce.common.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AuthenticationManager authManager;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt,
                       AuthenticationManager authManager) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
        this.authManager = authManager;
    }

    public AuthResponse register(RegisterRequest req) {
        if (users.existsByEmail(req.email())) {
            throw new RuntimeException("Email already registered");
        }
        User u = new User();
        u.setEmail(req.email());
        u.setPasswordHash(encoder.encode(req.password()));
        u.setName(req.name() != null ? req.name() : req.email());
        users.save(u);
        return issue(u);
    }

    public AuthResponse login(LoginRequest req) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        User u = users.findByEmail(req.email()).orElseThrow();
        return issue(u);
    }

    public UserView me(String email) {
        User u = users.findByEmail(email).orElseThrow();
        return view(u);
    }

    private AuthResponse issue(User u) {
        return new AuthResponse(jwt.generateToken(u.getEmail()), view(u));
    }

    private UserView view(User u) {
        return new UserView(u.getId(), u.getEmail(), u.getName(), u.getRole());
    }
}