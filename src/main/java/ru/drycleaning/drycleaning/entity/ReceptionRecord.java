
package ru.drycleaning.drycleaning.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "reception_records")
@Getter
@Setter
public class ReceptionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private User employee;

    @Column(length = 2000)
    private String conditionDescription;

    @Column(length = 2000)
    private String defects;

    @Column(length = 500)
    private String photoPath;

    @Column(nullable = false)
    private LocalDateTime receivedAt = LocalDateTime.now();
}
