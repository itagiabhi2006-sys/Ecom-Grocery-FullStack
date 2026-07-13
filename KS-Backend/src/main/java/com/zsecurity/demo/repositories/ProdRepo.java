package com.zsecurity.demo.repositories;

import com.zsecurity.demo.entity.Products;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProdRepo extends JpaRepository<Products,Integer> {

    Optional<Products> findByTitleIgnoreCase(String title);

    List<Products> findByCategories_Id(Integer categoryId);
}
