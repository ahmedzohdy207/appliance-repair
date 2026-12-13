package main.appliancerepair;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Table spare_part. */
@Entity
@Table(name = "spare_part",
       uniqueConstraints = @UniqueConstraint(name = "uq_spare_part_name_brand", columnNames = {"part_name", "brand"}))
@Check(constraints = "unit_price >= 0 AND stock_quantity >= 0")
public class SparePart {

    @Id
    @Column(name = "part_id")
    private Integer partId;

    @Column(name = "part_name", nullable = false, length = 100)
    private String partName;

    @Column(name = "brand", nullable = false, length = 50)
    private String brand;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity;

    public SparePart() { }

    public Integer getPartId() { return partId; }
    public void setPartId(Integer partId) { this.partId = partId; }
    public String getPartName() { return partName; }
    public void setPartName(String partName) { this.partName = partName; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
}
