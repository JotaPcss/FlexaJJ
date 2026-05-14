package com.flexa.jiujitsu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;



@Controller
public class HomeController {
	
	@GetMapping("/teste")
	@ResponseBody
	public String teste() {
	    return "Login funcionou!";
	}

	/*
    @GetMapping("/")
    public String home() {
        return "index"; 
    }*/
}