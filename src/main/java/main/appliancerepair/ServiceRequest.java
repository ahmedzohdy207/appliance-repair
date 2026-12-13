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

/**
 * Table service_request. total_cost is derived (see getTotalCost), not stored.
 * The composite foreign key (appliance_id, customer_id) -> appliance is added by
 * SchemaExtras.addCompositeForeignKey(), which ApplianceRepair.main calls after Hibernate creates the tables.
 */
@Entity
@Table(name = "service_request")
@Check(constraints = "status IN ('Pending','Assigned','In Progress','Completed','Cancelled') "
        + "AND priority IN ('Low','Medium','High','Urgent') "
        + "AND labor_cost >= 0 "
        + "AND (scheduled_date IS NULL OR scheduled_date >= request_date) "
        + "AND (completion_date IS NULL OR completion_date >= request_date) "
        + "AND NOT (status = 'Completed' AND completion_date IS NULL)")
public class ServiceRequest {

    @Id
    @Column(name = "request_id")
    private Integer requestId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "appliance_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Appliance appliance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "technician_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Technician technician;

    @Column(name = "request_date", nullable = false)
    private LocalDate requestDate;

    @Column(name = "issue_description", nullable = false, columnDefinition = "TEXT")
    private String issueDescription;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "priority", nullable = false, length = 10)
    private String priority;

    @Column(name = "scheduled_date")
    private LocalDate scheduledDate;

    @Column(name = "completion_date")
    private LocalDate completionDate;

    @Column(name = "labor_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal laborCost;

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RequestPart> parts = new ArrayList<>();

    @OneToOne(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true)
    private Payment payment;

    public ServiceRequest() { }

    public void addPayment(Payment payment) {
        this.payment = payment;
        payment.setRequest(this);
    }

    public void addPart(SparePart part, int quantity, BigDecimal unitPriceAtTime) {
        parts.add(new RequestPart(this, part, quantity, unitPriceAtTime));
    }

    /** Derived attribute: labor_cost + sum(quantity_used * unit_price_at_time). Not stored. */
    public BigDecimal getTotalCost() {
        BigDecimal total = laborCost == null ? BigDecimal.ZERO : laborCost;
        for (RequestPart rp : parts) {
            total = total.add(rp.getUnitPriceAtTime().multiply(BigDecimal.valueOf(rp.getQuantityUsed())));
        }
        return total;
    }

    public Integer getRequestId() { return requestId; }
    public void setRequestId(Integer requestId) { this.requestId = requestId; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public Appliance getAppliance() { return appliance; }
    public void setAppliance(Appliance appliance) { this.appliance = appliance; }
    public Technician getTechnician() { return technician; }
    public void setTechnician(Technician technician) { this.technician = technician; }
    public LocalDate getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDate requestDate) { this.requestDate = requestDate; }
    public String getIssueDescription() { return issueDescription; }
    public void setIssueDescription(String issueDescription) { this.issueDescription = issueDescription; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public LocalDate getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(LocalDate scheduledDate) { this.scheduledDate = scheduledDate; }
    public LocalDate getCompletionDate() { return completionDate; }
    public void setCompletionDate(LocalDate completionDate) { this.completionDate = completionDate; }
    public BigDecimal getLaborCost() { return laborCost; }
    public void setLaborCost(BigDecimal laborCost) { this.laborCost = laborCost; }
    public List<RequestPart> getParts() { return parts; }
    public void setParts(List<RequestPart> parts) { this.parts = parts; }
    public Payment getPayment() { return payment; }
    public void setPayment(Payment payment) { this.payment = payment; }
}
