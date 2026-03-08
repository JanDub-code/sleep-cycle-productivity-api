package cz.mendelu.ea.domain.sleep;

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
@RequestMapping("/sleep_metrics")
@Validated
@Tag(name = "SleepMetric", description = "CRUD operations for sleep metrics.")
public class SleepMetricController {

    private final SleepMetricService service;

    @Autowired
    public SleepMetricController(SleepMetricService service) {
        this.service = service;
    }

    @GetMapping(produces = "application/json")
    @Operation(summary = "Get all SleepMetrics", description = "Returns all records of SleepMetric.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of records")
    })
    @Cacheable(cacheNames = "sleepMetrics")
    public List<SleepMetricResponse> getAll() {
        return service.getAll().stream()
                .map(SleepMetricResponse::new)
                .toList();
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Get SleepMetric by ID", description = "Returns one record by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Record found"),
            @ApiResponse(responseCode = "404", description = "Record not found", content = @Content(schema = @Schema(hidden = true)))
    })
    public SleepMetricResponse getById(@PathVariable Long id) {
        return service.getById(id)
                .map(SleepMetricResponse::new)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "SleepMetric with id " + id + " not found"
                ));
    }

    @PostMapping(produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create SleepMetric", description = "Creates a new record.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Record created")
    })
    @CacheEvict(cacheNames = "sleepMetrics", allEntries = true)
    public SleepMetricResponse create(@RequestBody @Valid SleepMetricRequest request) {
        SleepMetric entity = request.toEntity();
        SleepMetric created = service.create(entity);
        return new SleepMetricResponse(created);
    }

    @PutMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Update SleepMetric", description = "Updates an existing record.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Record updated"),
            @ApiResponse(responseCode = "404", description = "Record not found", content = @Content(schema = @Schema(hidden = true)))
    })
    @CacheEvict(cacheNames = "sleepMetrics", allEntries = true)
    public SleepMetricResponse update(@PathVariable Long id,
                                      @RequestBody @Valid SleepMetricRequest request) {
        // 1) existence check
        SleepMetric existing = service.getById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "SleepMetric with id " + id + " not found"
                ));
        // 2) update
        try {
            SleepMetric updated = service.update(id, request.toEntity());
            return new SleepMetricResponse(updated);
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "SleepMetric with id " + id + " not found"
            );
        }
    }

    @DeleteMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete SleepMetric", description = "Deletes a record by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Record deleted"),
            @ApiResponse(responseCode = "404", description = "Record not found", content = @Content(schema = @Schema(hidden = true)))
    })
    @CacheEvict(cacheNames = "sleepMetrics", allEntries = true)
    public void delete(@PathVariable Long id) {
        try {
            service.delete(id);
        } catch (NoSuchElementException ex) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "SleepMetric with id " + id + " not found"
            );
        }
    }
}
