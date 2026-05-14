package com.corporation.salary.repository;

import com.corporation.salary.model.Employee;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Query(
            "SELECT e FROM Employee e WHERE "
                    + "LOWER(e.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
                    + "LOWER(e.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
                    + "LOWER(e.department) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
                    + "LOWER(e.position) LIKE LOWER(CONCAT('%', :keyword, '%')) "
                    + "ORDER BY e.fullName ASC")
    List<Employee> searchByKeyword(@Param("keyword") String keyword);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByEmailIgnoreCase(String email);
}
