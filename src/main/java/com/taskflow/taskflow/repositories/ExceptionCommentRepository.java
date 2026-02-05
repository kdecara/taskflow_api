package com.taskflow.taskflow.repositories;

import com.taskflow.taskflow.domain.ExceptionComment;
import com.taskflow.taskflow.domain.Task;
import jakarta.persistence.Id;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExceptionCommentRepository extends JpaRepository<ExceptionComment, Long> {

}