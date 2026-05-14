package com.corporation.salary.config;

import com.corporation.salary.model.Employee;
import com.corporation.salary.repository.EmployeeRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoDataLoader {

    @Bean
    CommandLineRunner loadSampleEmployees(EmployeeRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            Employee e1 = new Employee();
            e1.setFullName("Nguyen Van An");
            e1.setEmail("an.nguyen@corp.demo");
            e1.setDepartment("Engineering");
            e1.setPosition("Senior Developer");
            e1.setSalary(new BigDecimal("2850.00"));
            e1.setHireDate(LocalDate.of(2021, 3, 15));
            e1.setPhone("+84 90 123 4567");

            Employee e2 = new Employee();
            e2.setFullName("Tran Thi Binh");
            e2.setEmail("binh.tran@corp.demo");
            e2.setDepartment("Human Resources");
            e2.setPosition("HR Specialist");
            e2.setSalary(new BigDecimal("2100.50"));
            e2.setHireDate(LocalDate.of(2022, 7, 1));
            e2.setPhone("028-3777-8899");

            Employee e3 = new Employee();
            e3.setFullName("Le Hoang Cuong");
            e3.setEmail("cuong.le@corp.demo");
            e3.setDepartment("Engineering");
            e3.setPosition("QA Engineer");
            e3.setSalary(new BigDecimal("1950.00"));
            e3.setHireDate(LocalDate.of(2023, 1, 10));
            e3.setPhone("");

            repository.save(e1);
            repository.save(e2);
            repository.save(e3);
        };
    }
}
