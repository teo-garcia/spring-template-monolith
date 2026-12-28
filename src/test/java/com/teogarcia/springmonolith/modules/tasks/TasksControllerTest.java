package com.teogarcia.springmonolith.modules.tasks;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TasksControllerTest {

  @Autowired MockMvc mockMvc;

  @Test
  void healthLiveReturnsOk() throws Exception {
    mockMvc
        .perform(get("/health/live").header("X-Request-ID", "health-check"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("ok"))
        .andExpect(jsonPath("$.success").doesNotExist())
        .andExpect(header().string("X-Request-ID", "health-check"))
        .andExpect(header().string("X-Content-Type-Options", "nosniff"))
        .andExpect(header().string("X-Frame-Options", "DENY"));
  }

  @Test
  void operationalEndpointsExposeRealDocumentsAndMetrics() throws Exception {
    String ui =
        mockMvc
            .perform(get("/docs"))
            .andExpect(status().is3xxRedirection())
            .andReturn()
            .getResponse()
            .getRedirectedUrl();
    mockMvc
        .perform(get(ui))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Swagger UI")))
        .andExpect(header().string("Content-Security-Policy", containsString("style-src 'self'")));
    mockMvc
        .perform(get("/openapi.json/swagger-config"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.validatorUrl").value(""))
        .andExpect(jsonPath("$.url").value("/openapi.json"));

    mockMvc
        .perform(get("/openapi.json"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.servers[0].url").value("/"))
        .andExpect(jsonPath("$.openapi").exists())
        .andExpect(jsonPath("$.paths['/api/v1/tasks']").exists())
        .andExpect(jsonPath("$.paths['/api/v1/tasks'].post.responses['201']").exists())
        .andExpect(jsonPath("$.paths['/api/v1/tasks'].post.responses['200']").doesNotExist())
        .andExpect(jsonPath("$.paths['/api/v1/tasks/{id}'].delete.responses['204']").exists());

    mockMvc
        .perform(get("/metrics"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("# HELP")));
  }

  @Test
  void createTaskExamplesMatchTheHttpContract() throws Exception {
    String spec =
        mockMvc
            .perform(get("/openapi.json"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
    String operation = "$.paths['/api/v1/tasks'].post";
    var mapper = new tools.jackson.databind.json.JsonMapper();
    Object example =
        JsonPath.read(
            spec, operation + ".requestBody.content['application/json'].examples.task.value");
    String request = mapper.writeValueAsString(example);
    mockMvc
        .perform(post("/api/v1/tasks").contentType(MediaType.APPLICATION_JSON).content(request))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.title").value("Plan the release"))
        .andExpect(jsonPath("$.data.status").value("PENDING"));

    String created =
        operation + ".responses['201'].content['application/json'].examples.created.value";
    org.junit.jupiter.api.Assertions.assertEquals(
        example, JsonPath.read(spec, created + ".data['title','description','priority','status']"));

    String validation =
        operation + ".responses['422'].content['application/json'].examples.blankTitle.value";
    String message = JsonPath.read(spec, validation + ".errors.title[0]");
    mockMvc
        .perform(
            post("/api/v1/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"  \"}"))
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.message").value("Validation failed"))
        .andExpect(jsonPath("$.error").value("ValidationError"))
        .andExpect(jsonPath("$.errors.title[0]").value(message));
  }

  @Test
  void createRejectsCoercedAndUnknownInput() throws Exception {
    for (String body : new String[] {"{\"title\":123}", "{\"title\":\"ok\",\"unexpected\":1}"}) {
      mockMvc
          .perform(post("/api/v1/tasks").contentType(MediaType.APPLICATION_JSON).content(body))
          .andExpect(status().isUnprocessableContent())
          .andExpect(jsonPath("$.success").value(false))
          .andExpect(jsonPath("$.error").value("ValidationError"));
    }
  }

  @Test
  void everyValidationFailureMapsFieldsToMessageLists() throws Exception {
    String[][] cases = {
      {"GET", "/api/v1/tasks?page=0", "", "page"},
      {"GET", "/api/v1/tasks?status=nope", "", "status"},
      {"POST", "/api/v1/tasks", "{\"title\":\"ok\",\"unexpected\":1}", "unexpected"},
      {"POST", "/api/v1/tasks", "{\"title\":123}", "title"},
      {"POST", "/api/v1/tasks", "[1]", "body"},
      {"POST", "/api/v1/tasks", "{\"title\":\"ok\",\"status\":\"nope\"}", "status"},
      {"PATCH", "/api/v1/tasks/any", "{\"title\":null}", "title"},
    };
    for (String[] c : cases) {
      var request =
          c[0].equals("GET")
              ? get(c[1])
              : (c[0].equals("POST") ? post(c[1]) : patch(c[1]))
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(c[2]);
      mockMvc
          .perform(request)
          .andExpect(status().isUnprocessableContent())
          .andExpect(jsonPath("$.error").value("ValidationError"))
          .andExpect(jsonPath("$.errors.length()").value(1))
          .andExpect(jsonPath("$.errors['" + c[3] + "'][0]").isString());
    }
  }

  @Test
  void openApiDescribesTheClientContract() throws Exception {
    mockMvc
        .perform(get("/openapi.json"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.components.schemas.TaskResponse.required.length()").value(7))
        .andExpect(jsonPath("$.components.schemas.TaskResponse.properties.length()").value(7))
        .andExpect(
            jsonPath(
                    "$.components.schemas.ErrorEnvelope.properties.errors.additionalProperties.type")
                .value("array"))
        .andExpect(
            jsonPath("$.components.schemas.TaskSuccessEnvelope.required").value(hasItem("data")));
  }

  @Test
  void updateRejectsABlankTitle() throws Exception {
    mockMvc
        .perform(
            patch("/api/v1/tasks/any")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"  \"}"))
        .andExpect(status().isUnprocessableContent());
  }

  @Test
  void invalidQueriesAndContentReturnTheErrorEnvelope() throws Exception {
    for (String query :
        new String[] {"page=0", "page=abc", "pageSize=0", "pageSize=101", "status=nope"}) {
      mockMvc
          .perform(get("/api/v1/tasks?" + query))
          .andExpect(status().isUnprocessableContent())
          .andExpect(jsonPath("$.error").value("ValidationError"));
    }
    mockMvc
        .perform(post("/api/v1/tasks").contentType(MediaType.TEXT_PLAIN).content("title=a"))
        .andExpect(status().isUnsupportedMediaType())
        .andExpect(jsonPath("$.success").value(false));
    mockMvc
        .perform(delete("/api/v1/tasks"))
        .andExpect(status().isMethodNotAllowed())
        .andExpect(jsonPath("$.success").value(false));
    mockMvc
        .perform(
            post("/api/v1/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"a\\u0000b\"}"))
        .andExpect(status().isUnprocessableContent());
  }

  @Test
  void replacesAnInvalidRequestId() throws Exception {
    mockMvc
        .perform(get("/health/live").header("X-Request-ID", "bad id <script>"))
        .andExpect(
            header().string("X-Request-ID", org.hamcrest.Matchers.matchesPattern("[\\w.-]{36}")));
  }

  @Test
  void patchDistinguishesAbsentFromNullDescription() throws Exception {
    String created =
        mockMvc
            .perform(
                post("/api/v1/tasks")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"title\":\"Patch\",\"description\":\"kept\"}"))
            .andReturn()
            .getResponse()
            .getContentAsString();
    String id = JsonPath.read(created, "$.data.id");
    mockMvc
        .perform(
            patch("/api/v1/tasks/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Renamed\"}"))
        .andExpect(jsonPath("$.data.description").value("kept"));
    mockMvc
        .perform(
            patch("/api/v1/tasks/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"description\":null}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.description").value(org.hamcrest.Matchers.nullValue()));
  }

  @Test
  void createAndListTasks() throws Exception {
    String body =
        """
        {"title":"Test task","description":"from test","priority":5}
        """;
    mockMvc
        .perform(post("/api/v1/tasks").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.success").value(true))
        .andExpect(jsonPath("$.statusCode").value(201))
        .andExpect(jsonPath("$.path").value("/api/v1/tasks"))
        .andExpect(jsonPath("$.meta.version").value("1"))
        .andExpect(jsonPath("$.data.title").value("Test task"))
        .andExpect(jsonPath("$.data.createdAt").isNotEmpty())
        .andExpect(jsonPath("$.data.updatedAt").isNotEmpty());

    mockMvc
        .perform(get("/api/v1/tasks").param("page", "1").param("pageSize", "10"))
        .andExpect(status().isOk())
        .andExpect(header().exists("X-RateLimit-Limit"))
        .andExpect(header().exists("X-RateLimit-Remaining"))
        .andExpect(header().exists("X-RateLimit-Reset"))
        .andExpect(jsonPath("$.success").value(true))
        .andExpect(jsonPath("$.data.data").isArray())
        .andExpect(jsonPath("$.data.meta.total").isNumber());

    // validation error → 422 with ValidationError envelope (not wrapped)
    mockMvc
        .perform(
            post("/api/v1/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"\"}"))
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.error").value("ValidationError"));

    mockMvc
        .perform(post("/api/v1/tasks").contentType(MediaType.APPLICATION_JSON).content("{"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.error").value("BadRequestError"));
  }

  @Test
  void notFoundReturnsEnvelope() throws Exception {
    mockMvc
        .perform(get("/api/v1/tasks/does-not-exist"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.error").value("NotFoundError"))
        .andExpect(header().exists("X-Request-ID"));
  }

  @Test
  void taskLifecyclePreservesTheHttpContract() throws Exception {
    String createdBody =
        mockMvc
            .perform(
                post("/api/v1/tasks")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"title\":\"Lifecycle task\",\"priority\":4}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.success").value(true))
            .andReturn()
            .getResponse()
            .getContentAsString();
    String id = JsonPath.read(createdBody, "$.data.id");

    mockMvc
        .perform(get("/api/v1/tasks/{id}", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.title").value("Lifecycle task"));

    mockMvc
        .perform(
            patch("/api/v1/tasks/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"COMPLETED\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.title").value("Lifecycle task"))
        .andExpect(jsonPath("$.data.status").value("COMPLETED"));

    mockMvc
        .perform(delete("/api/v1/tasks/{id}", id))
        .andExpect(status().isNoContent())
        .andExpect(content().string(""));

    mockMvc
        .perform(get("/api/v1/tasks/{id}", id))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.error").value("NotFoundError"));
  }
}
