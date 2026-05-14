package com.corporation.salary.web;

import com.corporation.salary.model.Employee;
import com.corporation.salary.service.DuplicateEmailException;
import com.corporation.salary.service.EmployeeService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public String list(
            @RequestParam(value = "q", required = false) String keyword, Model model) {
        List<Employee> employees = employeeService.findAll(keyword);
        model.addAttribute("employees", employees);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("pageTitle", "Employees — Salary management");
        return "employees/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("employee", new Employee());
        model.addAttribute("formTitle", "Add employee");
        model.addAttribute("formAction", "/employees");
        model.addAttribute("pageTitle", "Add employee — Salary management");
        return "employees/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("employee") Employee employee,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("formTitle", "Add employee");
            model.addAttribute("formAction", "/employees");
            model.addAttribute("pageTitle", "Add employee — Salary management");
            return "employees/form";
        }
        try {
            employeeService.save(employee);
        } catch (DuplicateEmailException ex) {
            bindingResult.rejectValue("email", "duplicate.email", ex.getMessage());
            model.addAttribute("formTitle", "Add employee");
            model.addAttribute("formAction", "/employees");
            model.addAttribute("pageTitle", "Add employee — Salary management");
            return "employees/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Employee created successfully.");
        return "redirect:/employees";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return employeeService
                .findById(id)
                .map(employee -> {
                    model.addAttribute("employee", employee);
                    model.addAttribute("formTitle", "Edit employee");
                    model.addAttribute("formAction", "/employees/" + id);
                    model.addAttribute("pageTitle", "Edit employee — Salary management");
                    return "employees/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Employee not found.");
                    return "redirect:/employees";
                });
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("employee") Employee employee,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        employee.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("formTitle", "Edit employee");
            model.addAttribute("formAction", "/employees/" + id);
            model.addAttribute("pageTitle", "Edit employee — Salary management");
            return "employees/form";
        }
        try {
            employeeService.save(employee);
        } catch (DuplicateEmailException ex) {
            bindingResult.rejectValue("email", "duplicate.email", ex.getMessage());
            model.addAttribute("formTitle", "Edit employee");
            model.addAttribute("formAction", "/employees/" + id);
            model.addAttribute("pageTitle", "Edit employee — Salary management");
            return "employees/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Employee updated successfully.");
        return "redirect:/employees";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (employeeService.findById(id).isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Employee not found.");
        } else {
            employeeService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Employee deleted.");
        }
        return "redirect:/employees";
    }
}
