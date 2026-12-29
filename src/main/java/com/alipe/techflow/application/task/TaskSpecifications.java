package com.alipe.techflow.application.task;

import com.alipe.techflow.domain.model.Priority;
import com.alipe.techflow.domain.model.Task;
import com.alipe.techflow.domain.model.TaskStatus;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

final class TaskSpecifications {
    private TaskSpecifications() {}

    static Specification<Task> filter(Long projectId, TaskStatus status, Priority priority, String q) {
        return (root, query, cb) -> {
            var predicates = new ArrayList<Predicate>();
            predicates.add(cb.equal(root.get("project").get("id"), projectId));
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (priority != null) {
                predicates.add(cb.equal(root.get("priority"), priority));
            }
            if (q != null && !q.isBlank()) {
                var escaped = q.trim().toLowerCase(Locale.ROOT)
                        .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
                var pattern = "%" + escaped + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.<String>get("title")), pattern, '\\'),
                        cb.like(cb.lower(root.<String>get("description")), pattern, '\\')));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
