package com.chat.message.infrastructure.persistence.message;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "text", columnDefinition = "text")
    private String text;

    @Column(name = "image_url", length = 512)
    private String imageUrl;

    @Column(name = "user_id", nullable = false, length = 64)
    private String userId;

    @Column(name = "user_name", nullable = false, length = 128)
    private String userName;

    @Column(name = "sender_nickname", length = 255)
    private String senderNickname;

    @Column(name = "sender_avatar", length = 500)
    private String senderAvatar;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
