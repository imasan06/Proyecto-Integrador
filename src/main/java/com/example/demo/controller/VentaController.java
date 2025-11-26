package com.example.demo.controller;

import com.example.demo.dto.VentaRequestDTO;
import com.example.demo.entity.Venta;
import com.example.demo.service.VentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ventas")
@CrossOrigin(origins = "*")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @GetMapping
    public List<Venta> listar() {
        return ventaService.listar();
    }

    @GetMapping("/{id}")
    public Venta obtener(@PathVariable Long id) {
        return ventaService.obtener(id);
    }

    @PostMapping
    public Venta registrar(@RequestBody VentaRequestDTO dto) {
        return ventaService.registrarVenta(dto);
    }
}
