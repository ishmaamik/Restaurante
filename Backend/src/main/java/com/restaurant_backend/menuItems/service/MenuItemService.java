package com.restaurant_backend.menuItems.service;

import com.restaurant_backend.menuItems.dto.MenuItem_RequestDTO;
import com.restaurant_backend.menuItems.dto.MenuItem_ResponseDTO;
import com.restaurant_backend.menuItems.entity.MenuItem;
import com.restaurant_backend.menuItems.repository.MenuItemRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.awt.*;

@Service
public class MenuItemService {
    
    private final MenuItemRepository menuItemRepository;

    public MenuItemService(MenuItemRepository menuItemRepository){
        this.menuItemRepository= menuItemRepository;
    }

    public MenuItem_ResponseDTO createItem(MenuItem_RequestDTO menuItemRequestDTO){
        String name= menuItemRequestDTO.getName();

        boolean exists= menuItemRepository.existsByName(name);

        if(exists) throw new EntityExistsException("Item with this name already exists");

        MenuItem menuItem= new MenuItem(
                menuItemRequestDTO.getName(),
                menuItemRequestDTO.getPrice(),
                menuItemRequestDTO.getImageUrl()
        );

        MenuItem savedItem= menuItemRepository.save(menuItem);

        return new MenuItem_ResponseDTO(
                savedItem.getName(),
                savedItem.getPrice(),
                savedItem.getImageUrl(),
                savedItem.isAvailable()
        );
    }

    public MenuItem_ResponseDTO getItem(Integer id){

        MenuItem menuItem= menuItemRepository.findById(id).orElseThrow(
              () -> new EntityNotFoundException("Item with this id does not exist")
        );

        return new MenuItem_ResponseDTO(
                menuItem.getName(),
                menuItem.getPrice(),
                menuItem.getImageUrl(),
                menuItem.isAvailable()
        );
    }
}
