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
public class TechnicianSkillId implements Serializable {

    @Column(name = "technician_id")
    private Integer technicianId;

    @Column(name = "skill", length = 80)
    private String skill;

    public TechnicianSkillId() { }

    public TechnicianSkillId(Integer technicianId, String skill) {
        this.technicianId = technicianId;
        this.skill = skill;
    }

    public Integer getTechnicianId() { return technicianId; }
    public void setTechnicianId(Integer technicianId) { this.technicianId = technicianId; }
    public String getSkill() { return skill; }
    public void setSkill(String skill) { this.skill = skill; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TechnicianSkillId)) return false;
        TechnicianSkillId that = (TechnicianSkillId) o;
        return Objects.equals(technicianId, that.technicianId) && Objects.equals(skill, that.skill);
    }

    @Override
    public int hashCode() {
        return Objects.hash(technicianId, skill);
    }
}
