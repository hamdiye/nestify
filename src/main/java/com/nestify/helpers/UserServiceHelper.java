package com.nestify.helpers;

import org.springframework.stereotype.Component;

import com.nestify.core.exception.DuplicateResourceException;
import com.nestify.core.exception.ResourceNotFoundException;
import com.nestify.dataAccess.UserRepository;
import com.nestify.entities.User;

import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class UserServiceHelper {
    private final UserRepository userRepository;

    public User getUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + userId));
    }

    public User getUserByEmailOrThrow(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Email bulunamadı: " + email));
    }

    public void emailIsAlreadyInUse(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Bu email adresi zaten kullanımda!");
        }
    }

    public boolean isUserMemberOfAnyHouse(Long userId) {
        return userRepository.existsByIdAndHouseMembershipsIsNotEmpty(userId);
    }
}
