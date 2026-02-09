package com.example.spring.security.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Set;

@Getter
@Setter
@ToString
public class UserDTO {

    /**
     * {
     *     "username": "john_doe",
     *     "password": "password123",
     *     "email": "john.doe@example.com",
     *     "roles": [
     *         {
     *             "name": "ADMIN",
     *             "authorities": [
     *                 {
     *                     "name": "READ_PERM"
     *                 },
     *                 {
     *                     "name": "WRITE_PERM"
     *                 },
     *                 {
     *                     "name": "DELETE_PERM"
     *                 }
     *             ]
     *         }
     *     ]
     * }
     */

    private String username;
    private String password;
    private String email;
    private Set<RoleDTO> roles;
}
