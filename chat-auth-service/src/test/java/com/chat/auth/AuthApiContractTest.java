package com.chat.auth;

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
class AuthApiContractTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void registerLoginAndInternalUserApisKeepContract() throws Exception {
        String username = "tester_" + System.nanoTime();
        String body = "{\"username\":\"" + username + "\",\"password\":\"123456\"}";

        MvcResult registerResult = mockMvc.perform(post("/api/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode register = objectMapper.readTree(registerResult.getResponse().getContentAsString());
        String token = register.get("token").asText();
        assertThat(token).isNotBlank();
        String userId = register.get("user").get("id").asText();
        assertThat(register.get("user").get("username").asText()).isEqualTo(username);

        mockMvc.perform(post("/api/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        MvcResult profile = mockMvc.perform(get("/internal/users/" + userId))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(objectMapper.readTree(profile.getResponse().getContentAsString())
                .get("username").asText()).isEqualTo(username);

        mockMvc.perform(put("/internal/users/" + userId + "/nickname")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\":\"新昵称\"}"))
                .andExpect(status().isOk());

        MvcResult byName = mockMvc.perform(get("/internal/users/by-username/" + username))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(objectMapper.readTree(byName.getResponse().getContentAsString())
                .get("nickname").asText()).isEqualTo("新昵称");
    }

}
