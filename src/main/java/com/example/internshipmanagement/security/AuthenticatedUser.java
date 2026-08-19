package com.example.internshipmanagement.security;

public record AuthenticatedUser(Long userId, String username, String role) {}
