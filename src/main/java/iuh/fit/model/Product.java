package iuh.fit.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "product")
@Data
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "Tên sản phẩm không được để trống")
    @Size(max = 100, message = "Tên sản phẩm không được vượt quá 100 ký tự")
    @Pattern(
            regexp = "^[A-Z][A-Za-z0-9\\s]*$",
            message = "Tên sản phẩm phải bắt đầu bằng chữ cái viết hoa và chỉ được chứa chữ, số và khoảng trắng"
    )
    private String name;

    @NotNull(message = "Giá sản phẩm không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Giá sản phẩm phải lớn hơn 0")
    @Digits(integer = 10, fraction = 2, message = "Giá sản phẩm không hợp lệ (tối đa 2 chữ số thập phân)")
    private BigDecimal price;

    @NotNull(message = "Trạng thái kho hàng không được để trống")
    private Boolean inStock;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comment> comments;
}
