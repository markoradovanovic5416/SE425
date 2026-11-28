package se425.prijavakvarova;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;

@Controller
public class ReportController {
    private final ReportService reports;

    public ReportController(ReportService reports) {
        this.reports = reports;
    }

    @GetMapping("/prijave")
    public String list(Model model) {
        model.addAttribute("reports", reports.findAll());
        model.addAttribute("pageTitle", "Све пријаве");
        return "reports/list";
    }

    @GetMapping("/prijave/moje")
    public String mine(Principal principal, Model model) {
        model.addAttribute("reports", reports.findByAuthor(principal.getName()));
        model.addAttribute("pageTitle", "Моје пријаве");
        return "reports/list";
    }

    @GetMapping("/prijave/nova")
    public String newReport(Model model) {
        model.addAttribute("reportForm", new ReportForm());
        return "reports/form";
    }

    @PostMapping("/prijave")
    public String create(@ModelAttribute ReportForm reportForm, BindingResult errors,
                         RedirectAttributes redirect, Principal principal) {
        if (reportForm.getTitle().length() < 5 || reportForm.getTitle().length() > 100) {
            errors.rejectValue("title", "length", "Назив треба да садржи од 5 до 100 знакова.");
        }
        if (reportForm.getDescription().length() < 10 || reportForm.getDescription().length() > 2000) {
            errors.rejectValue("description", "length", "Опис треба да садржи од 10 до 2000 знакова.");
        }
        if (reportForm.getLocation().length() < 2 || reportForm.getLocation().length() > 150) {
            errors.rejectValue("location", "length", "Локација треба да садржи од 2 до 150 знакова.");
        }
        if (errors.hasErrors()) {
            return "reports/form";
        }
        Report report = reports.create(reportForm, principal.getName());
        redirect.addFlashAttribute("success", "Пријава је успешно поднета.");
        return "redirect:/prijave/" + report.getId();
    }

    @GetMapping("/prijave/{id}")
    public String details(@PathVariable long id, Model model) {
        Report report = reports.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("report", report);
        return "reports/details";
    }
}
