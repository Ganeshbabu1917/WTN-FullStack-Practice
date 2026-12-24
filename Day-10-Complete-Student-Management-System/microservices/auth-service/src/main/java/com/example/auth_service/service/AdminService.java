
package com.example.auth_service.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.dao.DataIntegrityViolationException;

import com.example.auth_service.dto.StudentDTO;
import com.example.auth_service.dto.UserResponse;
import com.example.auth_service.model.Role;
import com.example.auth_service.model.User;
import com.example.auth_service.repository.UserRepository;

@Service
public class AdminService {

    private final UserRepository userRepository;

    private final RestClient restClient;

    public AdminService(UserRepository userRepository) {

        this.userRepository = userRepository;

        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8081")
                .build();
    }

    // Get All Registered Users
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Get User By ID
    public UserResponse getUserById(Long userId) {

        return toResponse(findUser(userId));
    }

    // Link Student Account
    @Transactional
    public UserResponse linkStudent(
            Long userId,
            Integer studentId,
            String authorization) {

        User user = findUser(userId);

        if (user.getRole() != Role.STUDENT) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only student accounts can be linked");
        }

        if (user.getStudentId() != null
                && !user.getStudentId().equals(studentId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User is already linked to another student");
        }

        userRepository.findByStudentId(studentId)
                .ifPresent(existingUser -> {

                    if (!existingUser.getId().equals(userId)) {

                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Student ID is already linked");
                    }
                });

        StudentDTO student =
                validateStudent(studentId, authorization);

        if (student.email() == null
                || !user.getEmail().equalsIgnoreCase(
                        student.email().trim())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User email must match student email");
        }

        user.setStudentId(studentId);

        try {

            return toResponse(
                    userRepository.saveAndFlush(user));

        } catch (DataIntegrityViolationException ex) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student ID is already linked");
        }
    }

    // Validate Student Using Student Service
    private StudentDTO validateStudent(
            Integer studentId,
            String authorization) {

        try {

            StudentDTO student = restClient.get()
                    .uri("/students/{id}", studentId)
                    .header("Authorization", authorization)
                    .retrieve()
                    .body(StudentDTO.class);

            if (student == null
                    || student.studentId() != studentId) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Invalid response from Student Service");
            }

            return student;

        } catch (RestClientResponseException ex) {

            if (ex.getStatusCode().value() == 404) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found");
            }

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Student Service request failed");

        } catch (RestClientException ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Student Service is unavailable");
        }
    }

    // Find User
    private User findUser(Long userId) {

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"));
    }

    // Convert User To Safe Response
    private UserResponse toResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                user.getStudentId()
        );
    }
}
