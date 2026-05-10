package sn.polytech.actualites.service;

import java.util.LinkedHashSet;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import sn.polytech.actualites.domain.entity.Role;
import sn.polytech.actualites.domain.entity.User;
import sn.polytech.actualites.dto.UserDto;
import sn.polytech.actualites.exception.BadRequestException;
import sn.polytech.actualites.exception.ResourceNotFoundException;
import sn.polytech.actualites.repository.UserRepository;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
    }

    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
    }

    public User create(UserDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new BadRequestException("Ce login existe deja");
        }
        if (!StringUtils.hasText(dto.getPassword())) {
            throw new BadRequestException("Le mot de passe est obligatoire");
        }
        User user = new User();
        applyDto(user, dto);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        return userRepository.save(user);
    }

    public User update(Long id, UserDto dto) {
        User user = findById(id);
        userRepository.findByUsername(dto.getUsername())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BadRequestException("Ce login existe deja");
                });
        applyDto(user, dto);
        if (StringUtils.hasText(dto.getPassword())) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        return userRepository.save(user);
    }

    public void delete(Long id) {
        userRepository.delete(findById(id));
    }

    public UserDto toDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFullName(user.getFullName());
        dto.setEnabled(user.isEnabled());
        dto.setRoles(new LinkedHashSet<>(user.getRoles()));
        return dto;
    }

    private void applyDto(User user, UserDto dto) {
        user.setUsername(dto.getUsername().trim());
        user.setFullName(dto.getFullName());
        user.setEnabled(dto.isEnabled());
        LinkedHashSet<Role> roles = new LinkedHashSet<>(dto.getRoles());
        if (roles.isEmpty()) {
            roles.add(Role.EDITOR);
        }
        if (roles.contains(Role.ADMIN)) {
            roles.add(Role.EDITOR);
        }
        user.setRoles(roles);
    }
}
