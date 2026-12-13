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

/** Table customer_phone: multivalued attribute "phone" of Customer. PK = (customer_id, phone). */
@Entity
@Table(name = "customer_phone")
public class CustomerPhone {

    @EmbeddedId
    private CustomerPhoneId id = new CustomerPhoneId();

    @MapsId("customerId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Customer customer;

    public CustomerPhone() { }

    public CustomerPhone(Customer customer, String phone) {
        this.customer = customer;
        this.id = new CustomerPhoneId(customer.getCustomerId(), phone);
    }

    public String getPhone() { return id.getPhone(); }

    public CustomerPhoneId getId() { return id; }
    public void setId(CustomerPhoneId id) { this.id = id; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
}
