package com.lms.web.controller;

import com.lms.web.service.LibraryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    private final LibraryService service;

    public PageController(LibraryService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("defaultLoanDays", LibraryService.DEFAULT_LOAN_DAYS);
        model.addAttribute("finePerDay", LibraryService.FINE_PER_DAY);
        return "index";
    }
}
