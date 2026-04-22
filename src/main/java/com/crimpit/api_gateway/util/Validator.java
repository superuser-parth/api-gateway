package com.crimpit.api_gateway.util;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.crimpit.api_gateway.entity.User;
import com.crimpit.api_gateway.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class Validator {
        private final UserRepository userRepository;
        private final ObjectMapper objectMapper;

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    public void validateRegistration(User request){

        Map<String, String> errors = new LinkedHashMap<>();

        if (!isValidEmail(request.getEmail())) {
            errors.put("invalidEmail", "Invalid email");
        }
        if (!isUniqueEmail(request.getEmail())) {
            errors.put("duplicateEmail", "Email already taken");
        }
        if (!isUniqueUsername(request.getUsername())) {
            errors.put("duplicateUsername", "Username already taken");
        }
        
        if (!errors.isEmpty()) {
            String json;
            try {
                json = objectMapper.writeValueAsString(Map.of("messages", errors));
            } catch (Exception e) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Validation failed");
            }
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, json);
        }
    }

    public boolean isValidEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    public boolean isUniqueEmail(String email){
        List<User> existingEmail = userRepository.findByEmail(email);
        if(!existingEmail.isEmpty()){
            return false;
        }

        return true;
    }

    public boolean isUniqueUsername(String username){
        User existingUsername = userRepository.findByUsername(username);
        if(existingUsername!=null){
            return false;
        }

        return true;
    }


}
