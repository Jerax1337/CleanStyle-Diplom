
package ru.drycleaning.drycleaning.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "deliveries")
@Getter
@Setter
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "courier_id")
    private User courier;

    @Column(nullable = false, length = 300)
    private String address;

    @Column(length = 30)
    private String phone;

    @Column(length = 100)
    private String deliveryType;

    @Column(nullable = false, length = 50)
    private String status = "PENDING";

    private LocalDateTime deliveryDate;

    @Column(length = 1000)
    private String comment;
}
