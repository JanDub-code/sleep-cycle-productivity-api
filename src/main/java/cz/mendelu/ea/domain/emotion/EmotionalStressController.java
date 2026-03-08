package cz.mendelu.ea.domain.emotion;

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
@RequestMapping("/emotional_stress")
@Validated
@Tag(name = "EmotionalStress", description = "CRUD operations for emotional stress.")
public class EmotionalStressController {

    private final EmotionalStressService service;

    @Autowired
    public EmotionalStressController(EmotionalStressService service) {
        this.service = service;
    }

    @GetMapping(produces = "application/json")
    @Operation(summary = "Get all EmotionalStress", description = "Returns all records of EmotionalStress.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of records")
    })
    @Cacheable(cacheNames = "emotionalStress")
    public List<EmotionalStressResponse> getAll() {
        return service.getAll().stream()
                .map(EmotionalStressResponse::new)
                .toList();
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Get EmotionalStress by ID", description = "Returns one record by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Record found"),
            @ApiResponse(responseCode = "404", description = "Record not found", content = @Content(schema = @Schema(hidden = true)))
    })
    public EmotionalStressResponse getById(@PathVariable Long id) {
        return service.getById(id)
                .map(EmotionalStressResponse::new)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "EmotionalStress with id " + id + " not found"
                ));
    }

    @PostMapping(produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create EmotionalStress", description = "Creates a new record.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Record created")
    })
    @CacheEvict(cacheNames = "emotionalStress", allEntries = true)
    public EmotionalStressResponse create(@RequestBody @Valid EmotionalStressRequest request) {
        EmotionalStress entity = request.toEntity();
        EmotionalStress created = service.create(entity);
        return new EmotionalStressResponse(created);
    }

    @PutMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Update EmotionalStress", description = "Updates an existing record.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Record updated"),
            @ApiResponse(responseCode = "404", description = "Record not found", content = @Content(schema = @Schema(hidden = true)))
    })
    @CacheEvict(cacheNames = "emotionalStress", allEntries = true)
    public EmotionalStressResponse update(@PathVariable Long id,
                                          @RequestBody @Valid EmotionalStressRequest request) {
        // 1) Kontrola existence
        EmotionalStress existing = service.getById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "EmotionalStress with id " + id + " not found"
                ));

        // 2) Pokus o aktualizaci
        try {
            EmotionalStress updated = service.update(id, request.toEntity());
            return new EmotionalStressResponse(updated);
        } catch (NoSuchElementException ex) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "EmotionalStress with id " + id + " not found"
            );
        }
    }

    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete EmotionalStress", description = "Deletes a record by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Record deleted"),
            @ApiResponse(responseCode = "404", description = "Record not found", content = @Content(schema = @Schema(hidden = true)))
    })
    @CacheEvict(cacheNames = "emotionalStress", allEntries = true)
    public void delete(@PathVariable Long id) {
        try {
            service.delete(id);
        } catch (NoSuchElementException ex) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "EmotionalStress with id " + id + " not found"
            );
        }
    }
}