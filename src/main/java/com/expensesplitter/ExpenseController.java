package com.expensesplitter;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class ExpenseController {
    private final ExpenseCalculator calculator = new ExpenseCalculator();

    @GetMapping("/")
    public String home() { return "index"; }

    @PostMapping("/split")
    public String split(@RequestParam String participants,
                       @RequestParam String totalAmount,
                       @RequestParam String paidBy,
                       Model model) {
        try {
            List<String> names = Arrays.stream(participants.split("[,\\n]"))
                    .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
            double total = Double.parseDouble(totalAmount.trim());
            calculator.validateAmount(total);
            List<String> validNames = calculator.validateParticipants(names);
            String payer = calculator.resolvePayer(validNames, paidBy);
            double share = calculator.calculateEqualShare(total, validNames.size());
            List<Settlement> settlements = calculator.calculateSettlements(validNames, total, payer);

            model.addAttribute("participants", validNames);
            model.addAttribute("total", total);
            model.addAttribute("payer", payer);
            model.addAttribute("share", share);
            model.addAttribute("settlements", settlements);
            model.addAttribute("formattedTotal", String.format("%,.2f", total));
            model.addAttribute("formattedShare", String.format("%,.2f", share));
            return "result";
        } catch (NumberFormatException ex) {
            model.addAttribute("error", "Enter a valid numeric expense amount.");
            return "index";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "index";
        }
    }
}
