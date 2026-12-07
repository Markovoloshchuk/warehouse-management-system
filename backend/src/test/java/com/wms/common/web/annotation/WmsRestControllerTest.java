
package com.wms.common.web.annotation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class WmsRestControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new TestController())
                .build();
    }

    @Test
    void composedAnnotation_registersBasePathAndRestControllerBehavior()
            throws Exception {

        mockMvc.perform(get("/test-api/ping"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.message").value("pong"));
    }

    @WmsRestController("/test-api")
    static class TestController {

        @GetMapping("/ping")
        public Map<String, String> ping() {
            return Map.of("message", "pong");
        }
    }
}
