package cz.mendelu.ea.domain.work;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/work_productivity")
@Validated
@Tag(name = "WorkProductivity", description = "CRUD operations for work productivity.")
public class WorkProductivityController {

    private final WorkProductivityService service;

    @Autowired
    public WorkProductivityController(WorkProductivityService service) {
        this.service = service;
    }

    @GetMapping(produces = "application/json")
    @Operation(summary = "Get all WorkProductivity", description = "Returns all records of WorkProductivity.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of records")
    })
    @Cacheable(cacheNames = "workProductivity")
    public List<WorkProductivityResponse> getAll() {
        return service.getAll().stream()
                .map(WorkProductivityResponse::new)
                .toList();
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Get WorkProductivity by ID", description = "Returns one record by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Record found"),
            @ApiResponse(responseCode = "404", description = "Record not found", content = @Content(schema = @Schema(hidden = true)))
    })
    public WorkProductivityResponse getById(@PathVariable Long id) {
        return service.getById(id)
                .map(WorkProductivityResponse::new)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "WorkProductivity with id " + id + " not found"
                ));
    }

    @PostMapping(produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create WorkProductivity", description = "Creates a new record.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Record created")
    })
    @CacheEvict(cacheNames = "workProductivity", allEntries = true)
    public WorkProductivityResponse create(@RequestBody @Valid WorkProductivityRequest request) {
        WorkProductivity entity = request.toEntity();
        WorkProductivity created = service.create(entity);
        return new WorkProductivityResponse(created);
    }

    @PutMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Update WorkProductivity", description = "Updates an existing record.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Record updated"),
            @ApiResponse(responseCode = "404", description = "Record not found", content = @Content(schema = @Schema(hidden = true)))
    })
    @CacheEvict(cacheNames = "workProductivity", allEntries = true)
    public WorkProductivityResponse update(@PathVariable Long id,
                                           @RequestBody @Valid WorkProductivityRequest request) {
        // existence check
        WorkProductivity existing = service.getById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "WorkProductivity with id " + id + " not found"
                ));
        try {
            WorkProductivity updated = service.update(id, request.toEntity());
            return new WorkProductivityResponse(updated);
        } catch (NoSuchElementException ex) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "WorkProductivity with id " + id + " not found"
            );
        }
    }

    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete WorkProductivity", description = "Deletes a record by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Record deleted"),
            @ApiResponse(responseCode = "404", description = "Record not found", content = @Content(schema = @Schema(hidden = true)))
    })
    @CacheEvict(cacheNames = "workProductivity", allEntries = true)
    public void delete(@PathVariable Long id) {
        try {
            service.delete(id);
        } catch (NoSuchElementException ex) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "WorkProductivity with id " + id + " not found"
            );
        }
    }
}
