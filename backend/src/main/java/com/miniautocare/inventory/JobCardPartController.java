package com.miniautocare.inventory;

import com.miniautocare.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/job-cards/{jobCardId}/parts")
public class JobCardPartController {

    private final InventoryUsageService usageService;

    public JobCardPartController(InventoryUsageService usageService) {
        this.usageService = usageService;
    }

    @GetMapping
    public ApiResponse<List<JobCardPartResponse>> list(@PathVariable Long jobCardId) {
        return ApiResponse.ok(usageService.listByJobCard(jobCardId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<JobCardPartResponse> add(@PathVariable Long jobCardId,
                                                @Valid @RequestBody AddPartRequest request) {
        return ApiResponse.ok("Part added",
                usageService.addPart(jobCardId, request.itemId(), request.quantity()));
    }

    @DeleteMapping("/{usageId}")
    public ApiResponse<Void> remove(@PathVariable Long jobCardId,
                                    @PathVariable Long usageId) {
        usageService.removePart(jobCardId, usageId);
        return ApiResponse.ok("Part removed", null);
    }
}
