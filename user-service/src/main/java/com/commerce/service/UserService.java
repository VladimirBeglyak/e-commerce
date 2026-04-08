package com.commerce.service;

import com.commerce.entity.User;
import com.commerce.model.RegisterRequest;
import com.commerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;
  private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public User register(RegisterRequest request) {
    String email = request.email();
    String rawPassword = request.password();
    String username = request.username();
    if (userRepository.existsByUsername(username) || userRepository.existsByEmail(email)) {
      throw new RuntimeException("Username or email already exists");
    }
    User user = new User();
    user.setUsername(username);
    user.setEmail(email);
    user.setPassword(passwordEncoder.encode(rawPassword));
    return userRepository.save(user);
  }

  public User findByUsername(String username) {
    return userRepository.findByUsername(username)
        .orElseThrow(() -> new RuntimeException("User not found"));
  }

  public User findById(Long id) {
    return userRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("User not found"));
  }
}