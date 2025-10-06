package com.example.JwtAuthentication.controller;

// AuthController.java
import com.example.JwtAuthentication.entity.JwtUtil;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
public class AuthController {
    private final JwtUtil jwtUtil;

    private Map<String,String> users=new HashMap<>();

    public AuthController(JwtUtil jwtUtil){
        this.jwtUtil=jwtUtil;
        users.put("Ambika","password1");
        users.put("Vaishnavi","password2");

    }
    @PostMapping("/login")
    public Map<String,String> login(@RequestBody Map<String,String> loginRequest){
        String userName=loginRequest.get("username");
        String password=loginRequest.get("password");

        Map<String,String> response=new HashMap<>();

        if(users.containsKey(userName) && users.get(userName).equals(password)){

            String token= jwtUtil.generateToken(userName);
            response.put("status","success");
            response.put("token",token);
            response.put("message","Login Succesful!");

        }else{
            response.put("status","error");
            response.put("message","Invalid username or password");
        }
        return response;
    }
    // PROTECTED endpoint
    @GetMapping("/dashboard")
    public Map<String, String> dashboard(@RequestHeader("Authorization") String authHeader) {
        Map<String, String> response = new HashMap<>();

        // Check if Authorization header is present
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.put("status", "error");
            response.put("message", "Missing or invalid authorization header");
            return response;
        }

        // Extract token
        String token = authHeader.substring(7);

        // Validate token
        if (jwtUtil.validateToken(token)) {
            String username = jwtUtil.getUsernameFromToken(token);
            response.put("status", "success");
            response.put("message", "Welcome to your dashboard, " + username + "!");
            response.put("secretData", "This is protected information!");
        } else {
            response.put("status", "error");
            response.put("message", "Invalid or expired token");
        }

        return response;
    }

    // PUBLIC endpoint
    @GetMapping("/public")
    public Map<String, String> publicEndpoint() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "This is public data - no login required!");
        return response;
    }
}