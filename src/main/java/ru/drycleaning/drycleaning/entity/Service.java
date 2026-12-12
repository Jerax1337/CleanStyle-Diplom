
package ru.drycleaning.drycleaning.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "services")
@Getter
@Setter
public class Service {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Введите название услуги")
    @Size(max = 150, message = "Название не должно превышать 150 символов")
    @Column(nullable = false, length = 150)
    private String name;

    @Size(max = 1000, message = "Описание не должно превышать 1000 символов")
    @Column(length = 1000)
    private String description;

    @NotNull(message = "Укажите стоимость")
    @DecimalMin(value = "0.01", message = "Стоимость должна быть больше нуля")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @NotBlank(message = "Укажите категорию")
    @Size(max = 50, message = "Категория не должна превышать 50 символов")
    @Column(nullable = false, length = 50)
    private String category;

    @Column(nullable = false)
    private boolean active = true;
}
