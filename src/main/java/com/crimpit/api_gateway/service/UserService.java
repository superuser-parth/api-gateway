package com.crimpit.api_gateway.service;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.crimpit.api_gateway.entity.User;
import com.crimpit.api_gateway.repository.UserRepository;
import com.crimpit.api_gateway.util.JwtUtil;
import com.crimpit.api_gateway.util.Validator;

import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final JwtUtil jwtutil;
    private final PasswordEncoder encoder;
    private final Validator validator;

    @Transactional
    public RegResponse register(RegRequest request){
        String pw_hash = encoder.encode(request.password());
        String newUserId = "user-" + UUID.randomUUID().toString();
        String userRole = request.role().isBlank()  ? "U" : request.role();
        String userEmail = request.email();
        String username = request.username();


        User userEntity = new User();
        userEntity.setId(newUserId);
        userEntity.setPasswordHash(pw_hash);
        userEntity.setRole(userRole);
        userEntity.setEmail(userEmail);
        userEntity.setUsername(username);
        
        validator.validateRegistration(userEntity);
        String token = jwtutil.generateToken(username, userRole, newUserId);
        UserDTO userdto = new UserDTO(username, userRole, userEmail);
        userRepository.save(userEntity);
        
        return new RegResponse(userdto , token);
        
    }

    @Transactional
    public AuthResponse login(AuthRequest request){
        String loginId = request.username();
        User user;

        if (validator.isValidEmail(loginId)) {
            List<User> users = userRepository.findByEmail(loginId);
            user = users.isEmpty() ? null : users.getFirst();
        } else {
            user = userRepository.findByUsername(loginId);
        }

        if(user == null ){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username/email or password");
        }
        if(!encoder.matches(request.password(), user.getPasswordHash())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }        
        String role = user.getRole();
        String userId = user.getId();
        UserDTO userDto = new UserDTO(user.getUsername(), role, user.getEmail());
        String token = jwtutil.generateToken(user.getUsername(), role, userId);
        return new AuthResponse(userDto, token);
        
    }

    public record RegRequest(@NotBlank(message="Username is mandatory")String username,@NotBlank(message = "Password is mandatory") String password, String role,@NotBlank(message="Email is mandatory") String email){}
    public record AuthRequest(String username, String password){}
    public record AuthResponse(UserDTO userDto, String token){}
    public record UserDTO(String username, String role, String email) {}
    public record RegResponse(UserDTO userDto, String token) {}
}
