package com.miniautocare.inventory;

import com.miniautocare.common.BadRequestException;
import com.miniautocare.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class InventoryUsageService {

    private final JobCardPartRepository parts;
    private final InventoryItemRepository items;
    private final JobCardLookup jobCards;

    public InventoryUsageService(JobCardPartRepository parts,
                                 InventoryItemRepository items,
                                 JobCardLookup jobCards) {
        this.parts = parts;
        this.items = items;
        this.jobCards = jobCards;
    }

    @Transactional
    public JobCardPartResponse addPart(Long jobCardId, Long itemId, int quantity) {
        if (quantity < 1) {
            throw new BadRequestException("Quantity must be at least 1");
        }
        if (!jobCards.isOpenOrInProgress(jobCardId)) {
            throw new BadRequestException("Only OPEN or IN_PROGRESS job cards accept parts");
        }

        InventoryItem item = items.lockById(itemId)
                .orElseThrow(() -> new NotFoundException("Item not found"));

        if (item.getQuantity() < quantity) {
            throw new BadRequestException("Not enough stock");
        }

        item.setQuantity(item.getQuantity() - quantity);

        JobCardPart saved = parts.save(new JobCardPart(
                jobCardId,
                item.getId(),
                item.getName(),
                item.getUnitPrice(),
                quantity
        ));
        return toDto(saved);
    }

    @Transactional
    public void removePart(Long jobCardId, Long usageId) {
        if (!jobCards.isOpenOrInProgress(jobCardId)) {
            throw new BadRequestException("Only OPEN or IN_PROGRESS job cards can be modified");
        }

        JobCardPart part = parts.findById(usageId)
                .orElseThrow(() -> new NotFoundException("Part usage not found"));

        if (!part.getJobCardId().equals(jobCardId)) {
            throw new NotFoundException("Part usage not found");
        }

        items.lockById(part.getItemId())
                .ifPresent(item -> item.setQuantity(item.getQuantity() + part.getQuantity()));

        parts.delete(part);
    }

    @Transactional(readOnly = true)
    public List<JobCardPartResponse> listByJobCard(Long jobCardId) {
        return parts.findByJobCardIdOrderByIdAsc(jobCardId).stream()
                .map(this::toDto)
                .toList();
    }

    private JobCardPartResponse toDto(JobCardPart part) {
        BigDecimal unitPrice = part.getUnitPrice().setScale(2, RoundingMode.HALF_UP);
        BigDecimal lineTotal = unitPrice
                .multiply(BigDecimal.valueOf(part.getQuantity()))
                .setScale(2, RoundingMode.HALF_UP);
        return new JobCardPartResponse(
                part.getId(),
                part.getJobCardId(),
                part.getItemId(),
                part.getItemName(),
                unitPrice,
                part.getQuantity(),
                lineTotal
        );
    }
}
