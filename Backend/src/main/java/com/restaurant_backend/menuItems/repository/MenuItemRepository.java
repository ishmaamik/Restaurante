package com.restaurant_backend.menuItems.repository;

import com.restaurant_backend.menuItems.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MenuItemRepository extends JpaRepository<MenuItem, Integer>{

    boolean existsByName(String name);

    boolean existsByNameAndAvailableTrue(String name);

    List<MenuItem> findByAvailableTrue();

    boolean existsByNameAndDeletedFalse(String name);

    Optional<MenuItem> findByIdAndDeletedFalse(Integer id);

    List<MenuItem> findByDeletedFalse();
}
