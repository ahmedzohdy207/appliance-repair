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

/** Junction table request_part (M:N Service_Request uses Spare_Part) with its two relationship attributes. */
@Entity
@Table(name = "request_part")
@Check(constraints = "quantity_used > 0 AND unit_price_at_time >= 0")
public class RequestPart {

    @EmbeddedId
    private RequestPartId id = new RequestPartId();

    @MapsId("requestId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private ServiceRequest request;

    @MapsId("partId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "part_id", nullable = false)
    private SparePart part;

    @Column(name = "quantity_used", nullable = false)
    private Integer quantityUsed;

    @Column(name = "unit_price_at_time", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPriceAtTime;

    public RequestPart() { }

    public RequestPart(ServiceRequest request, SparePart part, int quantityUsed, BigDecimal unitPriceAtTime) {
        this.request = request;
        this.part = part;
        this.id = new RequestPartId(request.getRequestId(), part.getPartId());
        this.quantityUsed = quantityUsed;
        this.unitPriceAtTime = unitPriceAtTime;
    }

    public RequestPartId getId() { return id; }
    public void setId(RequestPartId id) { this.id = id; }
    public ServiceRequest getRequest() { return request; }
    public void setRequest(ServiceRequest request) { this.request = request; }
    public SparePart getPart() { return part; }
    public void setPart(SparePart part) { this.part = part; }
    public Integer getQuantityUsed() { return quantityUsed; }
    public void setQuantityUsed(Integer quantityUsed) { this.quantityUsed = quantityUsed; }
    public BigDecimal getUnitPriceAtTime() { return unitPriceAtTime; }
    public void setUnitPriceAtTime(BigDecimal unitPriceAtTime) { this.unitPriceAtTime = unitPriceAtTime; }
}
