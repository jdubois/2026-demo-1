package com.jdubois.ticketmanager.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {

    @GetMapping({"/", "/tickets", "/tickets/new", "/tickets/{id}/edit"})
    public String forwardToIndex() {
        return "forward:/index.html";
    }
}
