package com.ayaammi.ecominventoryservice.listener;

import com.ayaammi.ecominventoryservice.event.OrderPlacedEvent;
import com.ayaammi.ecominventoryservice.exception.InsufficientStockException;
import com.ayaammi.ecominventoryservice.model.Inventory;
import com.ayaammi.ecominventoryservice.model.ProcessedOrder;
import com.ayaammi.ecominventoryservice.repository.InventoryRepository;
import com.ayaammi.ecominventoryservice.repository.ProcessedOrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderPlacedListenerTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private ProcessedOrderRepository processedOrderRepository;

    @InjectMocks
    private OrderPlacedListener orderPlacedListener;

    @Test
    void shouldDecrementStockAndSaveProcessedOrderWhenStockIsSufficient() {
        // given
        OrderPlacedEvent event = new OrderPlacedEvent("ORD-001", "CLAV-001", 3, LocalDateTime.now());
        Inventory inventory = new Inventory("CLAV-001", 10);
        when(processedOrderRepository.existsById("ORD-001")).thenReturn(false);
        when(inventoryRepository.findById("CLAV-001")).thenReturn(Optional.of(inventory));

        // when
        orderPlacedListener.handleOrderPlaced(event);

        // then
        assertEquals(7, inventory.getQuantity());
        verify(inventoryRepository).save(inventory);
        verify(processedOrderRepository).save(any(ProcessedOrder.class));
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenSkuDoesNotExist() {
        // given
        OrderPlacedEvent event = new OrderPlacedEvent("ORD-002", "UNKNOWN-SKU", 1, LocalDateTime.now());
        when(processedOrderRepository.existsById("ORD-002")).thenReturn(false);
        when(inventoryRepository.findById("UNKNOWN-SKU")).thenReturn(Optional.empty());

        // when / then
        assertThrows(IllegalStateException.class, () -> orderPlacedListener.handleOrderPlaced(event));
        verify(inventoryRepository, never()).save(any());
        verify(processedOrderRepository, never()).save(any());
    }

    @Test
    void shouldThrowInsufficientStockExceptionWhenQuantityExceedsAvailableStock() {
        // given
        OrderPlacedEvent event = new OrderPlacedEvent("ORD-003", "CLAV-001", 15, LocalDateTime.now());
        Inventory inventory = new Inventory("CLAV-001", 5);
        when(processedOrderRepository.existsById("ORD-003")).thenReturn(false);
        when(inventoryRepository.findById("CLAV-001")).thenReturn(Optional.of(inventory));

        // when / then
        assertThrows(InsufficientStockException.class, () -> orderPlacedListener.handleOrderPlaced(event));
        assertEquals(5, inventory.getQuantity());
        verify(inventoryRepository, never()).save(any());
        verify(processedOrderRepository, never()).save(any());
    }

    @Test
    void shouldIgnoreEventWhenOrderWasAlreadyProcessed() {
        // given
        OrderPlacedEvent event = new OrderPlacedEvent("ORD-001", "CLAV-001", 3, LocalDateTime.now());
        when(processedOrderRepository.existsById("ORD-001")).thenReturn(true);

        // when
        orderPlacedListener.handleOrderPlaced(event);

        // then
        verify(inventoryRepository, never()).findById(any());
        verify(inventoryRepository, never()).save(any());
        verify(processedOrderRepository, never()).save(any());
    }
}
