package com.chat.auth.infrastructure.persistence.user;

import com.chat.auth.domain.user.User;
import com.chat.auth.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository jpaRepository;

    @Override
    public Optional<User> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return jpaRepository.findByUsername(username).map(this::toDomain);
    }

    @Override
    public List<Long> findAllIds() {
        return jpaRepository.findAll().stream().map(UserEntity::getId).toList();
    }

    @Override
    public boolean existsByUsername(String username) {
        return jpaRepository.existsByUsername(username);
    }

    @Override
    public User save(User user) {
        UserEntity entity = UserEntity.builder()
                .id(user.getId())
                .username(user.getUsername())
                .password(user.getPassword())
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatarUrl())
                .createdAt(user.getCreatedAt() == null ? LocalDateTime.now() : user.getCreatedAt())
                .build();
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public void updateNickname(Long id, String nickname) {
        UserEntity entity = jpaRepository.findById(id).orElseThrow();
        jpaRepository.save(UserEntity.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .password(entity.getPassword())
                .nickname(nickname)
                .avatarUrl(entity.getAvatarUrl())
                .createdAt(entity.getCreatedAt())
                .build());
    }

    @Override
    public void updateAvatar(Long id, String avatarUrl) {
        UserEntity entity = jpaRepository.findById(id).orElseThrow();
        jpaRepository.save(UserEntity.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .password(entity.getPassword())
                .nickname(entity.getNickname())
                .avatarUrl(avatarUrl)
                .createdAt(entity.getCreatedAt())
                .build());
    }

    private User toDomain(UserEntity entity) {
        return User.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .password(entity.getPassword())
                .nickname(entity.getNickname())
                .avatarUrl(entity.getAvatarUrl())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
