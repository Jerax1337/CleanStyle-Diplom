
package ru.drycleaning.drycleaning.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Введите имя")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String name;

    @NotBlank(message = "Введите email")
    @Email(message = "Некорректный email")
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @NotBlank(message = "Введите пароль")
    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 30)
    private String role = "CLIENT";

    @Column(nullable = false)
    private boolean active = true;
}
