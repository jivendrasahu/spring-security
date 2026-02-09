package com.example.spring.security.service;

import com.example.spring.security.dto.AuthorityDTO;
import com.example.spring.security.dto.RoleDTO;
import com.example.spring.security.dto.UserDTO;
import com.example.spring.security.entity.Authority;
import com.example.spring.security.entity.Role;
import com.example.spring.security.entity.User;
import com.example.spring.security.model.AuthenticatedUser;
import com.example.spring.security.repository.AuthorityRepository;
import com.example.spring.security.repository.RolesRepository;
import com.example.spring.security.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final RolesRepository rolesRepository;
    private final AuthorityRepository authorityRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, RolesRepository rolesRepository, AuthorityRepository authorityRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.rolesRepository = rolesRepository;
        this.authorityRepository = authorityRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(UserDTO userDTO) {
        System.out.println("Request body: " + userDTO);

        User u = new User();
        u.setEmail(userDTO.getEmail());
        u.setUsername(userDTO.getUsername());
        u.setPassword(passwordEncoder.encode(userDTO.getPassword()));

        Set<Role> roles = userDTO.getRoles().stream().map(roleDTO -> {
            //Single role
            Role role = getOrCreateRole(roleDTO);

            //multiple authorities
            Set<Authority> authorities = getAuthoritiesFromRequest(roleDTO);

            role.setAuthorities(authorities);

            return role;
        }).collect(Collectors.toSet());

        u.setRoles(roles);

        return userRepository.save(u);
    }

    private Set<Authority> getAuthoritiesFromRequest(RoleDTO roleDTO) {
        return roleDTO.getAuthorities().stream().map(authorityDTO -> {
            return getOrCreateAuthority(authorityDTO);
        }).collect(Collectors.toSet());
    }

    private Authority getOrCreateAuthority(AuthorityDTO authorityDTO) {
        return authorityRepository.findByName(authorityDTO.getName()).orElseGet(() -> {
            Authority auth = new Authority();
            auth.setName(authorityDTO.getName());
            return authorityRepository.save(auth);
        });
    }

    private Role getOrCreateRole(RoleDTO roleDTO) {
        return rolesRepository.findByName(roleDTO.getName()).orElseGet(() -> {
            Role r = new Role();
            r.setName(roleDTO.getName());
            return rolesRepository.save(r);
        });
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User u = userRepository.findByUsername(username);
        //fetch the authorities
        List<GrantedAuthority> authorities = u.getRoles().stream()
                .flatMap(role -> role.getAuthorities().stream().map(authority -> new SimpleGrantedAuthority(role.getName()+"_"+authority.getName()))).collect(Collectors.toList());

        System.out.println("authorities:::::::::" + authorities);

        //fetch the role
        authorities.addAll(u.getRoles().stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r.getName())).collect(Collectors.toList()));
        System.out.println("Role:::::::::" + authorities);

        return new AuthenticatedUser(u, authorities);
    }
}
