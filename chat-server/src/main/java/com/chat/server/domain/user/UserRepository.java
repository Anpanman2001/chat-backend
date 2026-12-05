package com.chat.server.domain.user;

import java.util.Optional;

public interface UserRepository {

    Optional<User> findById(Long id);

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    User save(User user);

    void updateNickname(Long id, String nickname);

    void updateAvatar(Long id, String avatarUrl);
}
