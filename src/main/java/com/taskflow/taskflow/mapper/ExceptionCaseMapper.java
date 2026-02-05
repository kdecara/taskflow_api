package com.taskflow.taskflow.mapper;

import com.taskflow.taskflow.domain.TradeException;
import com.taskflow.taskflow.dto.CreateExceptionRequest;

import java.time.Instant;
import java.util.function.Predicate;

public class ExceptionCaseMapper {
    public static TradeException toEntity(CreateExceptionRequest request) {
        TradeException e = new TradeException();
        e.setTitle(request.title());
        e.setDescription(request.description());
        e.setStatus(TradeException.Status.OPEN);
        e.setCreatedAt(Instant.now());
        e.setUpdatedAt(Instant.now());
        return e;
    }

    public static CreateExceptionRequest toDto(TradeException entity) {
        return new CreateExceptionRequest(
            entity.getTitle(),
            null, // type field not in entity
            entity.getDescription(),
            null, // sourceSystem not in entity
            null, // externalRef not in entity
            entity.getAssignedTo() != null ? entity.getAssignedTo().getId() : null
        );
    }

    public static Predicate<CreateExceptionRequest> isAssignedToCurrentUser() {
        return (request) -> request.title() != null && !request.title().isEmpty()
                && request.type() != null && !request.type().isEmpty();

    }

}
