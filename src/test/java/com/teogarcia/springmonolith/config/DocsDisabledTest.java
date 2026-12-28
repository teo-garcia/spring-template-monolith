package com.teogarcia.springmonolith.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "DOCS_ENABLED=false")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DocsDisabledTest {

  @Autowired MockMvc mockMvc;

  @Test
  void hidesSwaggerUiAndSchemas() throws Exception {
    for (String path :
        new String[] {
          "/docs",
          "/swagger-ui/index.html",
          "/openapi.json",
          "/openapi.json/swagger-config",
          "/webjars/swagger-ui/index.html",
          "/webjars/swagger-ui/5.32.2/swagger-ui-bundle.js"
        }) {
      mockMvc.perform(get(path)).andExpect(status().isNotFound());
    }
    mockMvc.perform(get("/health/live")).andExpect(status().isOk());
  }
}
