package cz.mendelu.ea.domain.activity;

import cz.mendelu.ea.domain.demographic.Demographic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;


@RestController
@RequestMapping("/activities_lifestyle")
@Validated
@Tag(name = "Activity", description = "CRUD operations for activity.")
public class ActivityController {

    private final ActivityService service;

    public ActivityController(ActivityService service) {
        this.service = service;
    }

    @GetMapping(produces = "application/json")
    @Operation(summary = "Get all Activity", description = "Returns all records of Activity.")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "List of records"))
    @Cacheable(cacheNames = "activities")
    public List<ActivityResponse> getAll() {
        return service.getAll().stream()
                .map(ActivityResponse::new)
                .toList();
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Get Activity by ID", description = "Returns one record by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Record found"),
            @ApiResponse(responseCode = "404", description = "Record not found", content = @Content(schema = @Schema(hidden = true)))
    })
    public ActivityResponse getById(@PathVariable Long id) {
        return service.getById(id)
                .map(ActivityResponse::new)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Activity with id " + id + " not found")
                );
    }

    @PostMapping(produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create Activity", description = "Creates a new record.")
    @ApiResponses(@ApiResponse(responseCode = "201", description = "Record created"))
    @CacheEvict(cacheNames = "activities", allEntries = true)
    public ActivityResponse create(@RequestBody @Valid ActivityRequest request) {
        Activity created = service.create(request.toEntity());
        return new ActivityResponse(created);
    }

    @PutMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Update Activity", description = "Updates an existing record.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Record updated"),
            @ApiResponse(responseCode = "404", description = "Record not found", content = @Content(schema = @Schema(hidden = true)))
    })
    @CacheEvict(cacheNames = "activities", allEntries = true)
    public ActivityResponse update(@PathVariable Long id,
                                   @RequestBody @Valid ActivityRequest request) {
        Activity existing = service.getById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Activity with id " + id + " not found"));
        try {
            Activity updated = service.update(id, request.toEntity());
            return new ActivityResponse(updated);
        } catch (NoSuchElementException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Activity with id " + id + " not found");
        }
    }

    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete Activity", description = "Deletes a record by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Record deleted"),
            @ApiResponse(responseCode = "404", description = "Record not found", content = @Content(schema = @Schema(hidden = true)))
    })
    @CacheEvict(cacheNames = "activities", allEntries = true)
    public void delete(@PathVariable Long id) {
        try {
            service.delete(id);
        } catch (NoSuchElementException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Activity with id " + id + " not found");
        }
    }
}