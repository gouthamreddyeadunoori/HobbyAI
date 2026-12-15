
package com.hobbyai.backend.service;

import com.hobbyai.backend.dto.UserCreateRequest;
import com.hobbyai.backend.dto.UserResponse;
import com.hobbyai.backend.entity.AppUser;
import com.hobbyai.backend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponse createUser(UserCreateRequest request) {

        AppUser user = new AppUser(
            request.name(),
            request.hobbies()
        );

        return convertToResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(String id) {

        AppUser user = findUser(id);

        return convertToResponse(user);
    }

    @Transactional
    public UserResponse updateUser(String id, UserCreateRequest request) {

        AppUser user = findUser(id);

        user.setName(request.name());
        user.setHobbies(request.hobbies());

        return convertToResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(String id) {

        AppUser user = findUser(id);

        userRepository.delete(user);
    }

    private AppUser findUser(String id) {

        try {
            UUID userId = UUID.fromString(id);

            return userRepository.findById(userId)
                    .orElseThrow(() ->
                        new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "User not found"
                        )
                    );

        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid user ID"
            );
        }
    }

    private UserResponse convertToResponse(AppUser user) {

        return new UserResponse(
            user.getId().toString(),
            user.getName(),
            new java.util.ArrayList<>(user.getHobbies())
        );
    }
}
