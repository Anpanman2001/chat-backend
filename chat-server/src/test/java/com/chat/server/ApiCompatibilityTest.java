package com.chat.server;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiCompatibilityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void authAndProtectedApisKeepLegacyContract() throws Exception {
        String username = "tester_" + System.nanoTime();
        String registerBody = "{\"username\":\"" + username + "\",\"password\":\"123456\"}";

        MvcResult registerResult = mockMvc.perform(post("/api/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode register = objectMapper.readTree(registerResult.getResponse().getContentAsString());
        String token = register.get("token").asText();
        assertThat(token).isNotBlank();
        assertThat(register.get("user").get("username").asText()).isEqualTo(username);
        assertThat(register.get("user").has("id")).isTrue();
        assertThat(register.get("user").has("avatar_url")).isTrue();

        MvcResult loginResult = mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode login = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String loginToken = login.get("token").asText();
        assertThat(loginToken).isNotBlank();
        assertThat(login.get("user").get("username").asText()).isEqualTo(username);
        mockMvc.perform(get("/api/user/profile").header("Authorization", "Bearer " + loginToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/messages").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        MvcResult messageResult = mockMvc.perform(post("/api/messages")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"hello\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode message = objectMapper.readTree(messageResult.getResponse().getContentAsString());
        assertThat(message.get("text").asText()).isEqualTo("hello");
        assertThat(message.has("image_url")).isTrue();
        assertThat(message.has("sender_nickname")).isTrue();
        assertThat(message.has("sender_avatar")).isTrue();
        assertThat(message.has("created_at")).isTrue();

        MvcResult profile = mockMvc.perform(get("/api/user/profile")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(objectMapper.readTree(profile.getResponse().getContentAsString())
                .get("username").asText()).isEqualTo(username);

        MvcResult nickname = mockMvc.perform(put("/api/user/nickname")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\":\"新昵称\"}"))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(objectMapper.readTree(nickname.getResponse().getContentAsString())
                .get("nickname").asText()).isEqualTo("新昵称");

        MvcResult avatar = mockMvc.perform(put("/api/user/avatar")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"avatar_url\":null}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode avatarJson = objectMapper.readTree(avatar.getResponse().getContentAsString());
        assertThat(avatarJson.has("avatar_url")).isTrue();
        assertThat(avatarJson.get("avatar_url").isNull()).isTrue();

        mockMvc.perform(post("/api/game/score")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"score\":88}"))
                .andExpect(status().isCreated());

        MvcResult leaderboard = mockMvc.perform(get("/api/game/leaderboard")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode board = objectMapper.readTree(leaderboard.getResponse().getContentAsString());
        assertThat(board.isArray()).isTrue();
        assertThat(board.get(0).has("user_id")).isTrue();

        mockMvc.perform(get("/api/game/my-rank").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void missingTokenReturns401AndInvalidTokenReturns403() throws Exception {
        MvcResult missing = mockMvc.perform(get("/api/user/profile"))
                .andExpect(status().isUnauthorized())
                .andReturn();
        assertThat(objectMapper.readTree(missing.getResponse().getContentAsString())
                .get("error").asText()).isEqualTo("请先登录");

        MvcResult invalid = mockMvc.perform(get("/api/user/profile")
                        .header("Authorization", "Bearer invalid.token.value"))
                .andExpect(status().isForbidden())
                .andReturn();
        assertThat(objectMapper.readTree(invalid.getResponse().getContentAsString())
                .get("error").asText()).isEqualTo("登录已过期，请重新登录");
    }
}
