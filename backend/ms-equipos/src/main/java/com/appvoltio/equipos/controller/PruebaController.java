package com.appvoltio.equipos.controller;

import com.appvoltio.equipos.dto.PruebaRequest;
import com.appvoltio.equipos.dto.PruebaResponse;
import com.appvoltio.equipos.service.PruebaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PruebaController {

    private final PruebaService pruebaService;

    public PruebaController(PruebaService pruebaService) {
        this.pruebaService = pruebaService;
    }

    @GetMapping("/equipos/{equipoId}/pruebas")
    public List<PruebaResponse> listarPorEquipo(@PathVariable Long equipoId) {
        return pruebaService.listarPorEquipo(equipoId);
    }

    @PostMapping("/equipos/{equipoId}/pruebas")
    @ResponseStatus(HttpStatus.CREATED)
    public PruebaResponse crear(@PathVariable Long equipoId, @Valid @RequestBody PruebaRequest request) {
        return pruebaService.crear(equipoId, request);
    }

    @GetMapping("/pruebas/{id}")
    public PruebaResponse obtener(@PathVariable Long id) {
        return pruebaService.obtener(id);
    }

    @PutMapping("/pruebas/{id}")
    public PruebaResponse actualizar(@PathVariable Long id, @Valid @RequestBody PruebaRequest request) {
        return pruebaService.actualizar(id, request);
    }

    @DeleteMapping("/pruebas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        pruebaService.eliminar(id);
    }
}
