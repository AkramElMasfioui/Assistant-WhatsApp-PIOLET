package com.piolet.piolet_whats.admin.controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminController {

    @GetMapping("/admin")
    public String admin() {
        return "Bienvenue dans l'espace administrateur PIOLET";
    }
}