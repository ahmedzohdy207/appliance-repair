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

/** Table technician_skill: multivalued attribute "skills" of Technician. PK = (technician_id, skill). */
@Entity
@Table(name = "technician_skill")
public class TechnicianSkill {

    @EmbeddedId
    private TechnicianSkillId id = new TechnicianSkillId();

    @MapsId("technicianId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "technician_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Technician technician;

    public TechnicianSkill() { }

    public TechnicianSkill(Technician technician, String skill) {
        this.technician = technician;
        this.id = new TechnicianSkillId(technician.getTechnicianId(), skill);
    }

    public String getSkill() { return id.getSkill(); }

    public TechnicianSkillId getId() { return id; }
    public void setId(TechnicianSkillId id) { this.id = id; }
    public Technician getTechnician() { return technician; }
    public void setTechnician(Technician technician) { this.technician = technician; }
}
