package com.bzrkv.food_delivery.repository;

import com.bzrkv.food_delivery.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

//Аннотацию @Repository можно не писать
public interface CategoryRepository extends JpaRepository<Category,Long> {

}
