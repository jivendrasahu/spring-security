package com.example.spring.security.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthorityDTO {
    private String name; // eg. "name": "READ_PERM" or  "name":  "WRITE_PERM"
}
