package com.alipe.techflow.interfaces.rest;

import com.alipe.techflow.application.project.ProjectResponse;
import com.alipe.techflow.application.project.ProjectService;
import com.alipe.techflow.domain.model.ProjectStatus;
import com.alipe.techflow.infrastructure.security.CurrentUser;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProjectController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProjectControllerTest {
    @Autowired
    MockMvc mvc;

    @MockitoBean
    ProjectService projectService;

    @MockitoBean
    CurrentUser currentUser;

    private final ProjectResponse response =
            new ProjectResponse(1L, "TechFlow", null, ProjectStatus.PLANNED, 1L, null);

    @Test
    void shouldReturn201OnCreate() throws Exception {
        given(projectService.create(any())).willReturn(response);

        mvc.perform(post("/api/v1/projects").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"TechFlow\",\"status\":\"PLANNED\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldReturn400OnInvalidBody() throws Exception {
        mvc.perform(post("/api/v1/projects").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn200OnFind() throws Exception {
        given(currentUser.id()).willReturn(1L);
        given(projectService.findById(1L, 1L)).willReturn(response);

        mvc.perform(get("/api/v1/projects/1")).andExpect(status().isOk());
    }

    @Test
    void shouldReturn404WhenMissing() throws Exception {
        given(currentUser.id()).willReturn(1L);
        given(projectService.findById(9L, 1L)).willThrow(new NoSuchElementException("Projeto não encontrado"));

        mvc.perform(get("/api/v1/projects/9")).andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn204OnDelete() throws Exception {
        mvc.perform(delete("/api/v1/projects/1")).andExpect(status().isNoContent());
    }
}
