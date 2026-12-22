package az.iktex.organization.structure.testders.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Check;

import java.math.BigDecimal;

// Cache-lənmir: maaş tez-tez dəyişir və eyni sətrə paralel yazılır (Hissə D),
// cache-dən köhnə maaş oxunsa, hesablama səhv olar
@Entity
@Table(name = "employees")
@Check(name = "chk_employee_salary", constraints = "salary > 0")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "surname", nullable = false, length = 50)
    private String surname;

    // double onluq kəsrləri dəqiq saxlamır (0.1 + 0.2 = 0.30000000000000004), pulda qəpik itə bilər. BigDecimal dəqiqdir
    @Column(name = "salary", nullable = false, precision = 10, scale = 2)
    private BigDecimal salary;

    // cascade yoxdur: işçi silinəndə departament və digər işçilər qalmalıdır
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_employee_department"))
    private Department department;
}
