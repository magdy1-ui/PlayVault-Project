package service;

import dto.*;
import entity.*;
import exception.BusinessException;
import repository.UserRepository;
import security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private static final String TOKEN_TYPE = "Bearer";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        return UserResponse.from(createUserWithRole(request, Role.CUSTOMER));
    }

    @Transactional
    public UserResponse createEmployee(RegisterRequest request) {
        return UserResponse.from(createUserWithRole(request, Role.EMPLOYEE));
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailOrPhone(request.identifier().toLowerCase(), request.identifier())
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        if (!user.isActive()) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Account is deactivated");
        }
        String accessToken = jwtService.generate(user);
        return new AuthResponse(accessToken, TOKEN_TYPE, jwtService.getExpirationSeconds(), UserResponse.from(user));
    }

    public UserResponse get(Long userId) {
        return UserResponse.from(findUserById(userId));
    }

    public List<UserResponse> list(Role role) {
        List<User> matchingUsers = (role == null) ? userRepository.findAll() : userRepository.findByRole(role);
        return matchingUsers.stream().map(UserResponse::from).toList();
    }

    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        if (userRepository.existsByPhoneAndIdNot(request.phone(), userId)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Phone already registered");
        }
        User user = findUserById(userId);
        user.updateProfile(request.fullName(), request.phone());
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateUserByAdmin(Long userId, AdminUpdateUserRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        String normalizedPhone = request.phone().trim();
        if (userRepository.existsByEmailAndIdNot(normalizedEmail, userId)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Email already registered");
        }
        if (userRepository.existsByPhoneAndIdNot(normalizedPhone, userId)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Phone already registered");
        }
        User user = findUserById(userId);
        user.updateDetails(request.fullName().trim(), normalizedEmail, normalizedPhone);
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse setActive(Long targetUserId, boolean active, Long actingAdminId) {
        User targetUser = findUserById(targetUserId);
        if (!active && targetUserId.equals(actingAdminId)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Admins cannot deactivate their own account");
        }
        if (active) {
            targetUser.activate();
        } else {
            targetUser.deactivate();
        }
        return UserResponse.from(targetUser);
    }

    private User createUserWithRole(RegisterRequest request, Role role) {
        String normalizedEmail = request.email().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Email already registered");
        }
        if (userRepository.existsByPhone(request.phone())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Phone already registered");
        }
        String encodedPassword = passwordEncoder.encode(request.password());
        return userRepository.save(new User(request.fullName(), normalizedEmail, request.phone(), encodedPassword, role));
    }

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
