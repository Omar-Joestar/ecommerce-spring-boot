
package com.example.ecommerce.user.controller;

import com.example.ecommerce.user.dto.UserDTO;
import com.example.ecommerce.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public UserDTO getMyProfile(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        return userService.getUserDTOById(userId);
    }

    @PostMapping
    public UserDTO createUser(@RequestBody UserDTO userDTO) {
        return userService.createUser(userDTO);
    }

    @PutMapping("/me")
    public UserDTO updateMyProfile(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody UserDTO userDTO) {

        Long userId = Long.valueOf(jwt.getSubject());

        return userService.updateUserProfile(
                userId,
                userDTO.getFirstName(),
                userDTO.getLastName()
        );
    }

    @GetMapping
    public List<UserDTO> getAllUsers() {
        return userService.getAllUsers();
    }
}
