package se425.prijavakvarova;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ManagerController {
    private final ReportService reports;

    public ManagerController(ReportService reports) {
        this.reports = reports;
    }

    @GetMapping("/upravnik")
    public String list(Model model) {
        model.addAttribute("reports", reports.findAll());
        return "manager/list";
    }

    @GetMapping("/upravnik/prijave/{id}")
    public String details(@PathVariable long id, Model model) {
        Report report = reports.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("report", report);
        model.addAttribute("managerView", true);
        return "reports/details";
    }

    @PostMapping("/upravnik/prijave/{id}")
    public String update(@PathVariable long id, @RequestParam String status,
                         @RequestParam String priority, RedirectAttributes redirect) {
        reports.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        String error = reports.update(id, status, priority);
        if (error != null) {
            redirect.addFlashAttribute("error", error);
        } else {
            redirect.addFlashAttribute("success", "Измене су сачуване.");
        }
        return "redirect:/upravnik/prijave/" + id;
    }
}
