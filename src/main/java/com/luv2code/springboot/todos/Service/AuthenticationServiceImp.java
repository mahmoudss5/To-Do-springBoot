package com.luv2code.springboot.todos.Service;

import com.luv2code.springboot.todos.Entity.Authority;
import com.luv2code.springboot.todos.Entity.User;
import com.luv2code.springboot.todos.Repositroy.UserRepository;
import com.luv2code.springboot.todos.Request.AuthenicationRequest;
import com.luv2code.springboot.todos.Request.RegisterRequest;
import com.luv2code.springboot.todos.Response.AuthencationResponse;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Service
public class AuthenticationServiceImp implements AuthenticationService {

    final private UserRepository userRepository;
    final private PasswordEncoder passwordEncoder;
    final private AuthenticationManager authenticationManager;
    final private JwtService jwtService;
    public AuthenticationServiceImp(JwtService jwtService  ,UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }


    @Transactional
    @Override
    public void RegisterUser(RegisterRequest input) throws Exception {
        User user = buildNewUser(input);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public AuthencationResponse loginUser(AuthenicationRequest input) throws Exception{
     authenticationManager.authenticate(
             new UsernamePasswordAuthenticationToken(
                     input.getEmail(),
                     input.getPassword()
     )
     );
        User user = userRepository.findByEmail(input.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String jwt = jwtService.generateToken(new HashMap<String, Object>(), user);
        AuthencationResponse response = new AuthencationResponse(jwt);
        return response;
    }


    private User buildNewUser(RegisterRequest input) throws Exception {
        if (userRepository.existsByEmail(input.getEmail())) {
            throw new Exception("Email is already in use");
        }
        User user = new User();
        user.setId(0);
        user.setFirstName(input.getFirstName());
        user.setLastName(input.getLastName());
        user.setEmail(input.getEmail());
        String encodedPassword = passwordEncoder.encode(input.getPassword());
        user.setPassword(encodedPassword);
        user.setAuthorities(intialAuthority());
        return user;
    }

    private List<Authority> intialAuthority() {
        boolean IsFristUser = userRepository.count() == 0;
        List<Authority> authorities = new ArrayList<>();
        authorities.add(new Authority("ROLE_EMPLOYEE"));
        if (IsFristUser) {
            authorities.add(new Authority("ROLE_ADMIN"));
        }
        return authorities;
    }




}


