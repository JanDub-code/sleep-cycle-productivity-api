package cz.mendelu.ea.domain.demographic;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/demographics")
@Validated
@Tag(name = "Demographic", description = "CRUD operations for demographic.")
public class DemographicController {

    private final DemographicService service;

    @Autowired
    public DemographicController(DemographicService service) {
        this.service = service;
    }

    @GetMapping(produces = "application/json")
    @Operation(summary = "Get all Demographic", description = "Returns all records of Demographic.")
    @ApiResponses(@ApiResponse(responseCode = "200", description = "List of records"))
    @Cacheable(cacheNames = "demographics")
    public List<DemographicResponse> getAll() {
        return service.getAll().stream()
                .map(DemographicResponse::new)
                .toList();
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Get Demographic by ID", description = "Returns one record by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Record found"),
            @ApiResponse(responseCode = "404", description = "Record not found", content = @Content(schema = @Schema(hidden = true)))
    })
    public DemographicResponse getById(@PathVariable Long id) {
        return service.getById(id)
                .map(DemographicResponse::new)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Demographic with id " + id + " not found")
                );
    }

    @PostMapping(produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create Demographic", description = "Creates a new record.")
    @ApiResponses(@ApiResponse(responseCode = "201", description = "Record created"))
    @CacheEvict(cacheNames = "demographics", allEntries = true)
    public DemographicResponse create(@RequestBody @Valid DemographicRequest request) {
        Demographic created = service.create(request.toEntity());
        return new DemographicResponse(created);
    }

    @PutMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Update Demographic", description = "Updates an existing record.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Record updated"),
            @ApiResponse(responseCode = "404", description = "Record not found", content = @Content(schema = @Schema(hidden = true)))
    })
    @CacheEvict(cacheNames = "demographics", allEntries = true)
    public DemographicResponse update(@PathVariable Long id,
                                      @RequestBody @Valid DemographicRequest request) {
        Demographic existing = service.getById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Demographic with id " + id + " not found"));
        try {
            Demographic updated = service.update(id, request.toEntity());
            return new DemographicResponse(updated);
        } catch (NoSuchElementException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Demographic with id " + id + " not found");
        }
    }

    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete Demographic", description = "Deletes a record by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Record deleted"),
            @ApiResponse(responseCode = "404", description = "Record not found", content = @Content(schema = @Schema(hidden = true)))
    })
    @CacheEvict(cacheNames = "demographics", allEntries = true)
    public void delete(@PathVariable Long id) {
        try {
            service.delete(id);
        } catch (NoSuchElementException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Demographic with id " + id + " not found");
        }
    }
}