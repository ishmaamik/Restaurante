package com.restaurant_backend.menuItems.service;

import com.restaurant_backend.menuItems.dto.MenuItem_RequestDTO;
import com.restaurant_backend.menuItems.dto.MenuItem_ResponseDTO;
import com.restaurant_backend.menuItems.entity.MenuItem;
import com.restaurant_backend.menuItems.repository.MenuItemRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class MenuItemService {
    
    private final MenuItemRepository menuItemRepository;

    public MenuItemService(MenuItemRepository menuItemRepository){
        this.menuItemRepository= menuItemRepository;
    }

    public MenuItem_ResponseDTO createItem(MenuItem_RequestDTO menuItemRequestDTO){
        String name= menuItemRequestDTO.getName();

        boolean exists= menuItemRepository.existsByNameAndDeletedFalse(name);

        if(exists) throw new EntityExistsException("Item with this name already exists");

        MenuItem menuItem= new MenuItem(
                menuItemRequestDTO.getName(),
                menuItemRequestDTO.getPrice(),
                menuItemRequestDTO.getImageUrl()
        );

        MenuItem savedItem= menuItemRepository.save(menuItem);

        MenuItem_ResponseDTO response= new MenuItem_ResponseDTO(
                savedItem.getName(),
                savedItem.getPrice(),
                savedItem.getImageUrl(),
                savedItem.isAvailable()
        );
        response.setId(savedItem.getId());

        return response;
    }

    public MenuItem_ResponseDTO getItem(Integer id){

        MenuItem menuItem= menuItemRepository.findByIdAndDeletedFalse(id).orElseThrow(
              () -> new EntityNotFoundException("Item with this id does not exist")
        );

        MenuItem_ResponseDTO response= new MenuItem_ResponseDTO(
                menuItem.getName(),
                menuItem.getPrice(),
                menuItem.getImageUrl(),
                menuItem.isAvailable()
        );
        response.setId(menuItem.getId());

        return response;
    }

    public List<MenuItem_ResponseDTO> getAllItems(){
        List<MenuItem> itemsList= menuItemRepository.findByDeletedFalse();

        List<MenuItem_ResponseDTO> responses= new ArrayList<>();

        for(MenuItem items: itemsList){
            MenuItem_ResponseDTO menuItem_Response= new MenuItem_ResponseDTO(
                    items.getName(),
                    items.getPrice(),
                    items.getImageUrl(),
                    items.isAvailable()
            );
            
            menuItem_Response.setId(items.getId());
            responses.add(menuItem_Response);
        }

        return responses;
    }

    public MenuItem_ResponseDTO updateItem(Integer id, MenuItem_RequestDTO menuItemRequestDTO){

        MenuItem menuItem= menuItemRepository.findByIdAndDeletedFalse(id).orElseThrow(
                () -> new EntityNotFoundException("Item with this id does not exist")
        );

        String name= menuItemRequestDTO.getName();

        if(!name.equals(menuItem.getName()) && menuItemRepository.existsByNameAndDeletedFalse(name))
            throw new EntityExistsException("Item with this name already exists");

        menuItem.setName(name);
        menuItem.setPrice(menuItemRequestDTO.getPrice());
        menuItem.setImageUrl(menuItemRequestDTO.getImageUrl());

        menuItemRepository.save(menuItem);

        return getItem(id);
    }

    public MenuItem_ResponseDTO updateAvailability(Integer id, boolean available){

        MenuItem menuItem= menuItemRepository.findByIdAndDeletedFalse(id).orElseThrow(
                () -> new EntityNotFoundException("Item with this id does not exist")
        );

        menuItem.setAvailable(available);
        menuItemRepository.save(menuItem);

        return getItem(id);
    }

    // Soft delete, because past orders still refer to the item
    public void deleteItem(Integer id){

        MenuItem menuItem= menuItemRepository.findByIdAndDeletedFalse(id).orElseThrow(
                () -> new EntityNotFoundException("Item with this id does not exist")
        );

        menuItem.setDeleted(true);
        menuItem.setAvailable(false);
        menuItemRepository.save(menuItem);
    }
}
