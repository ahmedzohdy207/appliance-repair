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

/** Table technician. Self-reference: supervisor_id -> technician (ON DELETE SET NULL). */
@Entity
@Table(name = "technician")
@Check(constraints = "salary > 0 AND (supervisor_id IS NULL OR supervisor_id <> technician_id)")
public class Technician {

    @Id
    @Column(name = "technician_id")
    private Integer technicianId;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(name = "specialty", nullable = false, length = 80)
    private String specialty;

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @Column(name = "salary", nullable = false, precision = 10, scale = 2)
    private BigDecimal salary;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supervisor_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Technician supervisor;

    @OneToMany(mappedBy = "technician", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TechnicianSkill> skills = new ArrayList<>();

    // no cascade: deleting a supervisor only sets supervisor_id to NULL
    @OneToMany(mappedBy = "supervisor")
    private List<Technician> subordinates = new ArrayList<>();

    // no cascade: deleting a technician only un-assigns his requests (ON DELETE SET NULL)
    @OneToMany(mappedBy = "technician")
    private List<ServiceRequest> requests = new ArrayList<>();

    public Technician() { }

    public void addSkill(String skill) {
        skills.add(new TechnicianSkill(this, skill));
    }

    /** Derived attribute: not stored in the database. */
    public int getYearsOfExperience() {
        return hireDate == null ? 0 : java.time.Period.between(hireDate, LocalDate.now()).getYears();
    }

    public Integer getTechnicianId() { return technicianId; }
    public void setTechnicianId(Integer technicianId) { this.technicianId = technicianId; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }
    public Technician getSupervisor() { return supervisor; }
    public void setSupervisor(Technician supervisor) { this.supervisor = supervisor; }
    public List<TechnicianSkill> getSkills() { return skills; }
    public void setSkills(List<TechnicianSkill> skills) { this.skills = skills; }
    public List<Technician> getSubordinates() { return subordinates; }
    public void setSubordinates(List<Technician> subordinates) { this.subordinates = subordinates; }
    public List<ServiceRequest> getRequests() { return requests; }
    public void setRequests(List<ServiceRequest> requests) { this.requests = requests; }
}
