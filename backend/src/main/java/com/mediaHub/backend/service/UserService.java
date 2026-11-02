package com.mediaHub.backend.service;

import com.mediaHub.backend.dto.LoginReq;
import com.mediaHub.backend.dto.LoginRes;
import com.mediaHub.backend.dto.RegisterReq;
import com.mediaHub.backend.dto.RegisterRes;
import com.mediaHub.backend.model.User;
import com.mediaHub.backend.repository.UserRepository;
import com.mediaHub.backend.security.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    private final boolean secureCookie;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${app.cookie.secure:false}") boolean secureCookie
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.secureCookie = secureCookie;
    }

    public RegisterRes register(RegisterReq req, HttpServletResponse response) {
        String fullName = normalize(req.getFullName());
        String email = normalize(req.getEmail());
        String username = normalize(req.getUsername());

        if (fullName == null || email == null || username == null
                || req.getPassword() == null || req.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "All fields are important.");
        }

        email = email.toLowerCase(Locale.ROOT);
        username = username.toLowerCase(Locale.ROOT);

        if (userRepository.existsByUsernameIgnoreCase(username) || userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User already exists with this email or username.");
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setUsername(username);
        user.setDateOfBirth(req.getDateOfBirth());
        user.setPassword(passwordEncoder.encode(req.getPassword()));

        User savedUser = userRepository.save(user);


        //yaha pe ye fn call ho rha hai aur token generate hoke cookie me set ho rha hai.
        setTokenCookie(savedUser, response);
        return mapToDto(savedUser,"User registered successfully.");


    }




    public LoginRes login(LoginReq req, HttpServletResponse response) {
        String emailOrUsername = normalize(req.getUsernameOrEmail());

        if (emailOrUsername == null || req.getPassword() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid login credentials."
            );
        }

        emailOrUsername = emailOrUsername.toLowerCase(Locale.ROOT);

        Optional<User> user = userRepository.findByEmailIgnoreCase(emailOrUsername);

        if (user.isEmpty()) {
            user = userRepository.findByUsernameIgnoreCase(emailOrUsername);
        }

        if (user.isEmpty() ||
                !passwordEncoder.matches(
                        req.getPassword(),
                        user.get().getPassword()
                )) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid login credentials."
            );
        }

        User authenticatedUser = user.get();

        // Generate JWT and set cookie after successful login.
        setTokenCookie(authenticatedUser, response);

        LoginRes res = new LoginRes();
        res.setMessage("Login successful.");

        return res;
    }

    public RegisterRes getAuthenticatedUser(Authentication authentication) {
        UUID userId;
        try {
            userId = UUID.fromString(authentication.getName());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid authentication token.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User account was not found."));
        return mapToDto(user, "Profile loaded.");
    }





    public void logout(HttpServletResponse response){
        ResponseCookie cookie = ResponseCookie
                .from("token","")
                .httpOnly(true)
                .secure(secureCookie)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                cookie.toString()
        );

    }

    private void setTokenCookie(User user, HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie
                .from("token", jwtService.generateToken(user))
                .httpOnly(true)
                .secure(secureCookie)
                .path("/")
                .maxAge(JwtService.TOKEN_TTL)
                .sameSite("Lax")
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }


        private String normalize(String value){
            if(value == null){
                return null;
            }
            String trimmedValue = value.trim();

            if(trimmedValue.isEmpty()){
                return null;
            }
            return trimmedValue;

        }

        private RegisterRes mapToDto(User user,String message){
            RegisterRes res = new RegisterRes();
            res.setFullName(user.getFullName());
            res.setEmail(user.getEmail());
            res.setUsername(user.getUsername());
            res.setDateOfBirth(user.getDateOfBirth());
            res.setMessage(message);

            return res;
        }


}
