package org.example.bai4.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(name = "promotions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Mã khuyến mãi không được để trống")
    @Column(unique = true, nullable = false)
    private String code;

    @NotNull(message = "Phần trăm giảm giá không được để trống")
    @Min(value = 1, message = "Phần trăm giảm giá phải từ 1%")
    @Max(value = 100, message = "Phần trăm giảm giá không được vượt quá 100%")
    @Column(nullable = false)
    private Integer discountPercent;

    @Column(nullable = false)
    private Boolean isActive;
}
