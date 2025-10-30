package com.virtuehire.controller;

import com.virtuehire.model.Hr;
import com.virtuehire.service.HrService;
import com.virtuehire.service.PaymentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final HrService hrService;
    private final PaymentService paymentService;

    public AdminController(HrService hrService, PaymentService paymentService) {
        this.hrService = hrService;
        this.paymentService = paymentService;
    }

    // Admin dashboard - show HR verification list and payment stats
    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        List<Hr> allHrs = hrService.findAll();

        // Separate verified and unverified HRs
        long totalHrs = allHrs.size();
        long verifiedHrs = allHrs.stream().filter(Hr::getVerified).count();
        long unverifiedHrs = totalHrs - verifiedHrs;

        // Get payment statistics
        Map<String, Object> paymentStats = paymentService.getPaymentStatistics();

        model.addAttribute("hrs", allHrs);
        model.addAttribute("totalHrs", totalHrs);
        model.addAttribute("verifiedHrs", verifiedHrs);
        model.addAttribute("unverifiedHrs", unverifiedHrs);
        model.addAttribute("paymentStats", paymentStats);

        return "admin-dashboard";
    }

    // Show all HRs for verification
    @GetMapping("/hrs")
    public String showAllHrs(
            @RequestParam(required = false, defaultValue = "all") String filter,
            Model model) {

        List<Hr> hrs;

        if ("verified".equals(filter)) {
            hrs = hrService.findAll().stream()
                    .filter(Hr::getVerified)
                    .collect(java.util.stream.Collectors.toList());
        } else if ("unverified".equals(filter)) {
            hrs = hrService.findAll().stream()
                    .filter(hr -> !hr.getVerified())
                    .collect(java.util.stream.Collectors.toList());
        } else {
            hrs = hrService.findAll();
        }

        model.addAttribute("hrs", hrs);
        model.addAttribute("currentFilter", filter);
        return "hr-list";
    }

    // Verify HR
    @PostMapping("/verify/{id}")
    public String verifyHr(@PathVariable Long id, Model model) {
        Hr hr = hrService.findById(id).orElse(null);
        if (hr != null) {
            hr.setVerified(true);
            hrService.save(hr);
            model.addAttribute("message", "HR verified successfully!");
        } else {
            model.addAttribute("error", "HR not found!");
        }
        return "redirect:/admin/hrs";
    }

    // Unverify HR
    @PostMapping("/unverify/{id}")
    public String unverifyHr(@PathVariable Long id, Model model) {
        Hr hr = hrService.findById(id).orElse(null);
        if (hr != null) {
            hr.setVerified(false);
            hrService.save(hr);
            model.addAttribute("message", "HR unverified!");
        } else {
            model.addAttribute("error", "HR not found!");
        }
        return "redirect:/admin/hrs";
    }
}
