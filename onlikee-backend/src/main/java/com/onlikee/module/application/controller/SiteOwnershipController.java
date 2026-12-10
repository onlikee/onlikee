package com.onlikee.module.application.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/onlikee-verify")
public class SiteOwnershipController {
    @GetMapping(value = "/UnderHear1", produces = MediaType.TEXT_PLAIN_VALUE)
    public String verifyOwnership() {
        return "True";
    }
}
