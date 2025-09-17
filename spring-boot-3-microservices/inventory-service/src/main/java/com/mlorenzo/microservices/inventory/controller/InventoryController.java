package com.mlorenzo.microservices.inventory.controller;

import com.mlorenzo.microservices.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping(InventoryController.API_BASE_URL)
public class InventoryController {
    public static final String API_BASE_URL = "/api/inventories";

    private final InventoryService inventoryService;

    @GetMapping
    private boolean isInStock(@RequestParam String skuCode, @RequestParam Integer quantity) {
        return inventoryService.isInStock(skuCode, quantity);
    }
}
