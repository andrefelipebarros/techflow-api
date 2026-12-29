package com.alipe.techflow.application.project;

import com.alipe.techflow.domain.model.Project;
import com.alipe.techflow.domain.model.ProjectStatus;
import com.alipe.techflow.domain.model.User;
import com.alipe.techflow.domain.repository.ProjectRepository;
import com.alipe.techflow.infrastructure.security.CurrentUser;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ProjectServiceTest {
    private final ProjectRepository projects = mock(ProjectRepository.class);
    private final CurrentUser currentUser = mock(CurrentUser.class);
    private final ProjectService service = new ProjectService(projects, currentUser);
    private final ProjectRequest request = new ProjectRequest(" Novo ", "Desc", ProjectStatus.PLANNED);

    private Project project() {
        return new Project("TechFlow", "Demo", ProjectStatus.IN_PROGRESS,
                new User("Alice", "alice@example.com", "hash"));
    }

    @Test
    void shouldCreateProject() {
        var owner = new User("Alice", "alice@example.com", "hash");
        given(currentUser.get()).willReturn(owner);
        given(projects.save(any())).willAnswer(invocation -> invocation.getArgument(0));

        assertThat(service.create(request).name()).isEqualTo("Novo");
    }

    @Test
    void shouldListOwnProjects() {
        var pageable = PageRequest.of(0, 20);
        given(currentUser.id()).willReturn(1L);
        given(projects.findByOwnerId(1L, pageable)).willReturn(new PageImpl<>(List.of(project())));

        assertThat(service.list(pageable).getContent()).hasSize(1);
    }

    @Test
    void shouldUpdateProject() {
        given(currentUser.id()).willReturn(1L);
        given(projects.findByIdAndOwnerId(10L, 1L)).willReturn(Optional.of(project()));

        assertThat(service.update(10L, request).status()).isEqualTo(ProjectStatus.PLANNED);
    }

    @Test
    void shouldDeleteProject() {
        var project = project();
        given(currentUser.id()).willReturn(1L);
        given(projects.findByIdAndOwnerId(10L, 1L)).willReturn(Optional.of(project));

        service.delete(10L);

        verify(projects).delete(project);
    }

    @Test
    void shouldHideProjectOfAnotherUser() {
        given(currentUser.id()).willReturn(1L);
        given(projects.findByIdAndOwnerId(10L, 1L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(10L, request)).isInstanceOf(NoSuchElementException.class);
    }
}
