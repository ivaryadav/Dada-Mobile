package com.ravi.mobileshop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Phone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String brand;
    private String model;
    private String ram;
    private String storage;
    private String color;

    private double purchasePrice;
    private double sellingPrice;

    private int quantity;

    private LocalDate purchaseDate;
}
