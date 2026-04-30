package com.supplychain.controller;

import com.supplychain.service.BlockchainService;
import com.supplychain.repository.ProductEventRepository;
import com.supplychain.model.ProductEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
public class TrackingController {

    @Autowired
    private BlockchainService blockchainService;

    @Autowired
    private ProductEventRepository eventRepository;

    @GetMapping("/")
    public String index() { return "index"; }

    @PostMapping("/addEvent")
    public String addEvent(@RequestParam String productId,
                           @RequestParam String role, 
                           @RequestParam(required = false) String customRole,
                           @RequestParam String status,
                           RedirectAttributes redirectAttributes) {
        
        String finalActor = "Custom".equalsIgnoreCase(role) ? customRole : role;

        try {
            blockchainService.recordProductEvent(productId, status, finalActor);
            redirectAttributes.addFlashAttribute("message", "Success! Blockchain updated for " + productId);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/";
    }

    @GetMapping("/track")
    public String track(@RequestParam String productId, Model model) {
        List<ProductEvent> events = eventRepository.findByProductId(productId);
        
        // Prevent 500 Error if list is null
        if (events == null) { events = new ArrayList<>(); }
        
        model.addAttribute("events", events);
        model.addAttribute("searchedId", productId);
        return "index";
    }
}
