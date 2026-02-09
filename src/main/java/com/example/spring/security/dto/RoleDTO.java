package com.example.spring.security.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class RoleDTO {
    private String name; // eg. ADMIN, USER
    private Set<AuthorityDTO> authorities; // eg.  ["READ_PERM", "WRITE_PERM"]

}
