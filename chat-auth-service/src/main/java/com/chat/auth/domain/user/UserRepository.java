package com.chat.auth.domain.user;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    Optional<User> findById(Long id);

    Optional<User> findByUsername(String username);

    List<Long> findAllIds();

    boolean existsByUsername(String username);

    User save(User user);

    void updateNickname(Long id, String nickname);

    void updateAvatar(Long id, String avatarUrl);
}
