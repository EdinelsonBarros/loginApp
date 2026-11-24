package org.example.loginapp.services;

import org.example.loginapp.domain.CompanySystem;
import org.example.loginapp.domain.UserEntity;
import org.example.loginapp.dto.MenuSystemResponse;
import org.example.loginapp.repositories.CompanySystemRepository;
import org.example.loginapp.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import org.example.loginapp.domain.Role;
import org.example.loginapp.domain.SystemEntity;
import org.example.loginapp.domain.UserRole;
import org.example.loginapp.repositories.UserRoleRepository;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MenuService {

    private final UserRepository userRepository;
    private final CompanySystemRepository companySystemRepository;
    private final UserRoleRepository userRoleRepository;

    public MenuService(
            UserRepository userRepository,
            CompanySystemRepository companySystemRepository,
            UserRoleRepository userRoleRepository
    ) {
        this.userRepository = userRepository;
        this.companySystemRepository = companySystemRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Transactional(readOnly = true)
    public List<MenuSystemResponse> findSystemsForUser(String email) {
        UserEntity user = userRepository.findByUserEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuário não encontrado: " + email
                ));

        if (user.getCompany() == null) {
            return List.of();
        }

        Set<String> authorizedSystemIds = userRoleRepository
                .findByUserEntity(user)
                .stream()
                .filter(UserRole::isActive)
                .map(UserRole::getRole)
                .filter(role -> role != null && role.isActive())
                .filter(role -> role.getCompany() != null
                        && role.getCompany().getId().equals(user.getCompany().getId()))
                .map(Role::getSystemEntity)
                .filter(system -> system != null && system.isActive())
                .map(SystemEntity::getId)
                .collect(Collectors.toSet());

        return companySystemRepository.findByCompany(user.getCompany())
                .stream()
                .filter(CompanySystem::isActive)
                .map(CompanySystem::getSystemEntity)
                .filter(system -> system != null && system.isActive())
                .filter(system -> authorizedSystemIds.contains(system.getId()))
                .map(system -> new MenuSystemResponse(
                        system.getSystemCode(),
                        system.getSystemName(),
                        system.getCategory(),
                        system.getUrl(),
                        system.getIconPath()
                ))
                .toList();
    }
}