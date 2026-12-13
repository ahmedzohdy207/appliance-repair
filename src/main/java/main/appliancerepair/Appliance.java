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

/** Table appliance. warranty_status is derived (see getWarrantyStatus), not stored. */
@Entity
@Table(name = "appliance",
       uniqueConstraints = @UniqueConstraint(name = "uq_appliance_id_customer", columnNames = {"appliance_id", "customer_id"}))
@Check(constraints = "warranty_expiry_date IS NULL OR warranty_expiry_date >= purchase_date")
public class Appliance {

    @Id
    @Column(name = "appliance_id")
    private Integer applianceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Customer customer;

    @Column(name = "type", nullable = false, length = 50)
    private String type;

    @Column(name = "brand", nullable = false, length = 50)
    private String brand;

    @Column(name = "model", nullable = false, length = 50)
    private String model;

    @Column(name = "serial_number", nullable = false, unique = true, length = 60)
    private String serialNumber;

    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;

    @Column(name = "warranty_expiry_date")
    private LocalDate warrantyExpiryDate;

    @OneToMany(mappedBy = "appliance", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ServiceRequest> requests = new ArrayList<>();

    public Appliance() { }

    /** Derived attribute: not stored in the database. */
    public String getWarrantyStatus() {
        if (warrantyExpiryDate == null) return "No warranty";
        return warrantyExpiryDate.isBefore(LocalDate.now()) ? "Expired" : "Active";
    }

    public Integer getApplianceId() { return applianceId; }
    public void setApplianceId(Integer applianceId) { this.applianceId = applianceId; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }
    public LocalDate getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDate purchaseDate) { this.purchaseDate = purchaseDate; }
    public LocalDate getWarrantyExpiryDate() { return warrantyExpiryDate; }
    public void setWarrantyExpiryDate(LocalDate warrantyExpiryDate) { this.warrantyExpiryDate = warrantyExpiryDate; }
    public List<ServiceRequest> getRequests() { return requests; }
    public void setRequests(List<ServiceRequest> requests) { this.requests = requests; }
}
