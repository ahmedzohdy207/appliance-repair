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

/** Composite primary key. */
@Embeddable
public class RequestPartId implements Serializable {

    @Column(name = "request_id")
    private Integer requestId;

    @Column(name = "part_id")
    private Integer partId;

    public RequestPartId() { }

    public RequestPartId(Integer requestId, Integer partId) {
        this.requestId = requestId;
        this.partId = partId;
    }

    public Integer getRequestId() { return requestId; }
    public void setRequestId(Integer requestId) { this.requestId = requestId; }
    public Integer getPartId() { return partId; }
    public void setPartId(Integer partId) { this.partId = partId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RequestPartId)) return false;
        RequestPartId that = (RequestPartId) o;
        return Objects.equals(requestId, that.requestId) && Objects.equals(partId, that.partId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(requestId, partId);
    }
}
