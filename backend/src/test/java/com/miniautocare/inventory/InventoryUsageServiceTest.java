package com.miniautocare.inventory;

import com.miniautocare.common.BadRequestException;
import com.miniautocare.common.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryUsageServiceTest {

    @Mock
    private InventoryItemRepository items;

    @Mock
    private JobCardPartRepository parts;

    @Mock
    private JobCardLookup jobCards;

    @InjectMocks
    private InventoryUsageService service;

    @Test
    void addPart_success_reducesStockAndSavesSnapshot() {
        InventoryItem item = new InventoryItem();
        ReflectionTestUtils.setField(item, "id", 5L);
        item.setName("Engine Oil 5W-30");
        item.setUnitPrice(new BigDecimal("1850.00"));
        item.setQuantity(10);

        when(jobCards.isOpenOrInProgress(14L)).thenReturn(true);
        when(items.lockById(5L)).thenReturn(Optional.of(item));
        when(parts.save(any(JobCardPart.class))).thenAnswer(inv -> {
            JobCardPart p = inv.getArgument(0);
            ReflectionTestUtils.setField(p, "id", 99L);
            return p;
        });

        JobCardPartResponse response = service.addPart(14L, 5L, 4);

        assertEquals(6, item.getQuantity());
        assertEquals(99L, response.id());
        assertEquals("Engine Oil 5W-30", response.itemName());
        assertEquals(new BigDecimal("1850.00"), response.unitPrice());
        assertEquals(4, response.quantity());
        assertEquals(new BigDecimal("7400.00"), response.lineTotal());
        verify(parts).save(any(JobCardPart.class));
    }

    @Test
    void addPart_notEnoughStock_throwsBadRequestAndKeepsStock() {
        InventoryItem item = new InventoryItem();
        ReflectionTestUtils.setField(item, "id", 1L);
        item.setQuantity(2);

        when(jobCards.isOpenOrInProgress(10L)).thenReturn(true);
        when(items.lockById(1L)).thenReturn(Optional.of(item));

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> service.addPart(10L, 1L, 5));

        assertEquals("Not enough stock", ex.getMessage());
        assertEquals(2, item.getQuantity());
        verify(parts, never()).save(any());
    }

    @Test
    void addPart_quantityLessThanOne_throwsBadRequest() {
        assertThrows(BadRequestException.class, () -> service.addPart(10L, 1L, 0));
        verifyNoInteractions(items, parts);
    }

    @Test
    void addPart_jobCardCompleted_throwsBadRequest() {
        when(jobCards.isOpenOrInProgress(10L)).thenReturn(false);

        assertThrows(BadRequestException.class, () -> service.addPart(10L, 1L, 1));
        verifyNoInteractions(items, parts);
    }

    @Test
    void addPart_itemMissing_throwsNotFound() {
        when(jobCards.isOpenOrInProgress(10L)).thenReturn(true);
        when(items.lockById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.addPart(10L, 99L, 1));
        verify(parts, never()).save(any());
    }

    @Test
    void removePart_returnsStockAndDeletesUsage() {
        InventoryItem item = new InventoryItem();
        ReflectionTestUtils.setField(item, "id", 5L);
        item.setQuantity(6);

        JobCardPart usage = new JobCardPart(14L, 5L, "Engine Oil 5W-30", new BigDecimal("1850.00"), 4);
        ReflectionTestUtils.setField(usage, "id", 99L);

        when(jobCards.isOpenOrInProgress(14L)).thenReturn(true);
        when(parts.findById(99L)).thenReturn(Optional.of(usage));
        when(items.lockById(5L)).thenReturn(Optional.of(item));

        service.removePart(14L, 99L);

        assertEquals(10, item.getQuantity());
        verify(parts).delete(usage);
    }

    @Test
    void removePart_wrongJobCard_throwsNotFound() {
        JobCardPart usage = new JobCardPart(999L, 5L, "Engine Oil 5W-30", new BigDecimal("1850.00"), 4);
        ReflectionTestUtils.setField(usage, "id", 99L);

        when(jobCards.isOpenOrInProgress(14L)).thenReturn(true);
        when(parts.findById(99L)).thenReturn(Optional.of(usage));

        assertThrows(NotFoundException.class, () -> service.removePart(14L, 99L));
        verify(parts, never()).delete(any());
    }
}
