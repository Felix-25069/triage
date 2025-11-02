package com.triage.company.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class FaviconController {

    /**
     * Handles browser requests for /favicon.ico
     * and returns nothing to prevent warnings in logs.
     */
    @RequestMapping("favicon.ico")
    @ResponseBody
    void returnNoFavicon() {
        // Intentionally empty — avoids 404 warnings in logs
    }
}