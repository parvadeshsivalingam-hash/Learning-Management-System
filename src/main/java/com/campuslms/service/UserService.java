package com.campuslms.service;

import com.campuslms.dto.AdminUserForm;
import com.campuslms.dto.RegisterForm;
import com.campuslms.exception.BusinessException;
import com.campuslms.exception.ResourceNotFoundException;
import com.campuslms.model.Role;
import com.campuslms.model.User;
import com.campuslms.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegisterForm form) {
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new BusinessException("Password and confirmation do not match.");
        }
        return createUser(form.getFullName(), form.getEmail(), form.getPassword(), Role.STUDENT);
    }

    @Transactional
    public User createFromAdminForm(AdminUserForm form) {
        return createUser(form.getFullName(), form.getEmail(), form.getPassword(), form.getRole());
    }

    @Transactional
    public User createUser(String fullName, String email, String rawPassword, Role role) {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessException("An account with this email already exists.");
        }
        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setEnabled(true);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<User> findByRole(Role role) {
        return userRepository.findByRoleOrderByFullNameAsc(role);
    }

    @Transactional
    public void toggleEnabled(Long id, User actingAdmin) {
        User user = getById(id);
        if (user.getId().equals(actingAdmin.getId())) {
            throw new BusinessException("You cannot disable your own account.");
        }
        if (user.getRole() == Role.ADMIN && user.isEnabled() && userRepository.countByRole(Role.ADMIN) <= 1) {
            throw new BusinessException("At least one active administrator is required.");
        }
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
    }

    @Transactional
    public void changeRole(Long id, Role role, User actingAdmin) {
        User user = getById(id);
        if (user.getId().equals(actingAdmin.getId())) {
            throw new BusinessException("You cannot change your own role.");
        }
        if (user.getRole() == Role.ADMIN && role != Role.ADMIN && userRepository.countByRole(Role.ADMIN) <= 1) {
            throw new BusinessException("At least one administrator is required.");
        }
        user.setRole(role);
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public long count() {
        return userRepository.count();
    }

    @Transactional(readOnly = true)
    public long countByRole(Role role) {
        return userRepository.countByRole(role);
    }
}
