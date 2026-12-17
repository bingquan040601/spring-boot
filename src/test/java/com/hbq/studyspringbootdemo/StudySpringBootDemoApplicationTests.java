package com.hbq.studyspringbootdemo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StudySpringBootDemoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
    }

    @Test
    void shouldGenerateOpenApiDocumentation() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").value("3.0.1"))
                .andExpect(jsonPath("$.info.title").value("study-spring-boot-demo 接口文档"))
                .andExpect(jsonPath("$.paths['/hello'].get").exists())
                .andExpect(jsonPath("$.paths['/hello'].post").doesNotExist())
                .andExpect(jsonPath("$.paths['/hello'].put").doesNotExist())
                .andExpect(jsonPath("$.paths['/hello'].delete").doesNotExist())
                .andExpect(jsonPath("$.paths['/hello'].patch").doesNotExist())
                .andExpect(jsonPath("$.paths['/hello'].options").doesNotExist())
                .andExpect(jsonPath("$.paths['/hello'].head").doesNotExist())
                .andExpect(jsonPath("$.paths['/user'].get").exists())
                .andExpect(jsonPath("$.paths['/save_user'].get").exists())
                .andExpect(jsonPath("$.paths['/user/{userId}/roles/{roleId}'].get").exists())
                .andExpect(jsonPath("$.paths['/html']").doesNotExist());
    }
}