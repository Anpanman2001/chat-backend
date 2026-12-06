package com.chat.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserSecurityContractTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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
