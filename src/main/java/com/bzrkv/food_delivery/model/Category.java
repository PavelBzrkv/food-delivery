package com.bzrkv.food_delivery.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;
@Entity
@Table(name = "categories")
@Getter
@Setter
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    // Связь: одна категория содержит список из многих блюд
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL)
    private List<Dish> dishes;

}
