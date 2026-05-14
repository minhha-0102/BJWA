package com.corporation.salary.service;

import com.corporation.salary.model.Employee;
import com.corporation.salary.repository.EmployeeRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Transactional(readOnly = true)
    public List<Employee> findAll(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return employeeRepository.findAll(Sort.by(Sort.Order.asc("fullName")));
        }
        return employeeRepository.searchByKeyword(keyword.trim());
    }

    @Transactional(readOnly = true)
    public Optional<Employee> findById(Long id) {
        return employeeRepository.findById(id);
    }

    @Transactional
    public Employee save(Employee employee) {
        normalize(employee);
        assertUniqueEmail(employee.getEmail(), employee.getId());
        return employeeRepository.save(employee);
    }

    private static void normalize(Employee employee) {
        if (employee.getFullName() != null) {
            employee.setFullName(employee.getFullName().trim());
        }
        if (employee.getEmail() != null) {
            employee.setEmail(employee.getEmail().trim().toLowerCase());
        }
        if (employee.getDepartment() != null) {
            employee.setDepartment(employee.getDepartment().trim());
        }
        if (employee.getPosition() != null) {
            employee.setPosition(employee.getPosition().trim());
        }
        if (employee.getPhone() != null) {
            String p = employee.getPhone().trim();
            employee.setPhone(p.isEmpty() ? null : p);
        }
    }

    @Transactional
    public void deleteById(Long id) {
        employeeRepository.deleteById(id);
    }

    private void assertUniqueEmail(String email, Long id) {
        if (email == null) {
            return;
        }
        String normalized = email.trim();
        boolean taken =
                id == null
                        ? employeeRepository.existsByEmailIgnoreCase(normalized)
                        : employeeRepository.existsByEmailIgnoreCaseAndIdNot(normalized, id);
        if (taken) {
            throw new DuplicateEmailException("Email is already used by another employee.");
        }
    }
}
