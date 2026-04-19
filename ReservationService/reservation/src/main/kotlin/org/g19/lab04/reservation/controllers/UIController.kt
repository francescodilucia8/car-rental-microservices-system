package org.g19.lab04.reservation.controllers

import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping

@Controller
class UIController {
    @GetMapping("/", "")
    fun getUI(): String {
        return "redirect:/ui/"
    }
}