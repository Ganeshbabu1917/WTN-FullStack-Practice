
package com.example.auth_service.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.auth_service.dto.LinkStudentRequest;
import com.example.auth_service.dto.UserResponse;
import com.example.auth_service.service.AdminService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth/admin/users")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {

        this.adminService = adminService;
    }

    // Get All Users
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        return ResponseEntity.ok(
                adminService.getAllUsers());
    }

    // Get User By ID
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                adminService.getUserById(userId));
    }

    // Link User To Student
    @PutMapping("/{userId}/link-student")
    public ResponseEntity<UserResponse> linkStudent(

            @PathVariable Long userId,

            @Valid @RequestBody
            LinkStudentRequest request,

            @RequestHeader("Authorization")
            String authorization) {

        return ResponseEntity.ok(
                adminService.linkStudent(
                        userId,
                        request.studentId(),
                        authorization));
    }
}
