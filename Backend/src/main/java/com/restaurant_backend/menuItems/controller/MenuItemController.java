package com.restaurant_backend.menuItems.controller;

import com.restaurant_backend.menuItems.dto.MenuItem_RequestDTO;
import com.restaurant_backend.menuItems.dto.MenuItem_ResponseDTO;
import com.restaurant_backend.menuItems.service.MenuItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu-items")
public class MenuItemController {

    private final MenuItemService menuItemService;

    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    @PostMapping
    public ResponseEntity<MenuItem_ResponseDTO> createItem(
            @Valid @RequestBody MenuItem_RequestDTO menuItemRequestDTO) {

        MenuItem_ResponseDTO response =
                menuItemService.createItem(menuItemRequestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MenuItem_ResponseDTO> getItem(
            @PathVariable Integer id) {

        MenuItem_ResponseDTO response = menuItemService.getItem(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<MenuItem_ResponseDTO>> getAllItems() {

        List<MenuItem_ResponseDTO> response =
                menuItemService.getAllItems();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MenuItem_ResponseDTO> updateItem(
            @PathVariable Integer id,
            @Valid @RequestBody MenuItem_RequestDTO menuItemRequestDTO) {

        return ResponseEntity.ok(
                menuItemService.updateItem(id, menuItemRequestDTO));
    }

    @PatchMapping("/{id}/availability")
    public ResponseEntity<MenuItem_ResponseDTO> updateAvailability(
            @PathVariable Integer id,
            @RequestParam boolean available) {

        return ResponseEntity.ok(
                menuItemService.updateAvailability(id, available));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Integer id) {

        menuItemService.deleteItem(id);

        return ResponseEntity.noContent().build();
    }
}