package com.onlikee.module.application.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SiteOwnershipController.class)
class SiteOwnershipControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CacheManager cacheManager;

    @Test
    void returnsPlainTextOwnershipProofWithoutLogin() throws Exception {
        mockMvc.perform(get("/onlikee-verify/UnderHear1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string("True"));
    }

    @Test
    void doesNotServeAnOwnershipProofForAnotherNickname() throws Exception {
        mockMvc.perform(get("/onlikee-verify/OtherUser"))
                .andExpect(status().isNotFound());
    }
}
