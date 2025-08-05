package com.ejemplobasico.hugo.ejemplo_basico.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/hola")
    public String hola() {
        return "¡Hola, todo funciona bien!";
    }
}
