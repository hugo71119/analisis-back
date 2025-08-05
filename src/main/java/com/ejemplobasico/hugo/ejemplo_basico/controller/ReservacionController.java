package com.ejemplobasico.hugo.ejemplo_basico.controller;

import com.ejemplobasico.hugo.ejemplo_basico.dto.ReservacionRequest;
import com.ejemplobasico.hugo.ejemplo_basico.dto.ReservacionUpdateRequest;
import com.ejemplobasico.hugo.ejemplo_basico.model.Cuarto;
import com.ejemplobasico.hugo.ejemplo_basico.model.Reservacion;
import com.ejemplobasico.hugo.ejemplo_basico.model.Usuario;
import com.ejemplobasico.hugo.ejemplo_basico.repository.CuartoRepository;
import com.ejemplobasico.hugo.ejemplo_basico.repository.ReservacionRepository;
import com.ejemplobasico.hugo.ejemplo_basico.repository.UsuarioRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reservaciones")
public class ReservacionController {

    private final CuartoRepository cuartoRepo;
    private final UsuarioRepository usuarioRepo;
    private final ReservacionRepository reservacionRepo;

    public ReservacionController(CuartoRepository cuartoRepo, UsuarioRepository usuarioRepo, ReservacionRepository reservacionRepo) {
        this.cuartoRepo = cuartoRepo;
        this.usuarioRepo = usuarioRepo;
        this.reservacionRepo = reservacionRepo;
    }

    @PostMapping
    public ResponseEntity<?> crearReservacion(@RequestBody ReservacionRequest request,
                                            @AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = usuarioRepo.findByEmail(userDetails.getUsername()).orElseThrow();
        Cuarto cuarto = cuartoRepo.findById(request.cuartoId).orElseThrow();

        //  Validar orden de fechas
        if (request.fechaFin.isBefore(request.fechaInicio)) {
            return ResponseEntity.badRequest().body("La fecha final no puede ser antes que la fecha de inicio.");
        }

        //  Validar disponibilidad
        boolean ocupado = reservacionRepo.existsByCuartoAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(
                cuarto, request.fechaFin, request.fechaInicio);

        if (ocupado) {
            return ResponseEntity.status(409).body("El cuarto ya está reservado en esas fechas.");
        }

        Reservacion nueva = new Reservacion(request.fechaInicio, request.fechaFin, usuario, cuarto);
        reservacionRepo.save(nueva);
        return ResponseEntity.ok("Reservación creada con éxito");
    }


    @GetMapping("/mias")
    public List<Reservacion> obtenerMisReservas(@AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = usuarioRepo.findByEmail(userDetails.getUsername()).orElseThrow();
        return reservacionRepo.findByUsuarioId(usuario.getId());
    }

    @PutMapping("/editar/{id}")
    public ResponseEntity<?> actualizarReservacion(@PathVariable Long id,
                                                @RequestBody ReservacionUpdateRequest request,
                                                @AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = usuarioRepo.findByEmail(userDetails.getUsername()).orElseThrow();
        Reservacion reservacion = reservacionRepo.findById(id).orElse(null);

        if (reservacion == null) {
            return ResponseEntity.status(404).body("La reservación no existe.");
        }

        if (!reservacion.getUsuario().getId().equals(usuario.getId())) {
            return ResponseEntity.status(403).body("No puedes editar una reservación que no es tuya.");
        }

        if (reservacion.getFechaFin().isBefore(LocalDate.now())) {
            return ResponseEntity.status(400).body("No puedes editar una reservación que ya ha finalizado.");
        }

        if (request.fechaFin.isBefore(request.fechaInicio)) {
            return ResponseEntity.badRequest().body("La fecha final no puede ser antes que la fecha de inicio.");
        }

        // Verificar que no haya otra reservación que se cruce con las nuevas fechas
        boolean hayConflicto = reservacionRepo.existsByCuartoAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(
                reservacion.getCuarto(), request.fechaFin, request.fechaInicio);

        // Importante: ignoramos su propia reservación actual
        if (hayConflicto && 
            !(request.fechaInicio.equals(reservacion.getFechaInicio()) && request.fechaFin.equals(reservacion.getFechaFin()))) {
            return ResponseEntity.status(409).body("Ya hay una reservación en ese cuarto para esas fechas.");
        }

        reservacion.setFechaInicio(request.fechaInicio);
        reservacion.setFechaFin(request.fechaFin);
        reservacionRepo.save(reservacion);

        return ResponseEntity.ok("Reservación actualizada correctamente.");
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelarReservacion(@PathVariable Long id,
                                                @AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = usuarioRepo.findByEmail(userDetails.getUsername()).orElseThrow();

        Reservacion reservacion = reservacionRepo.findById(id)
                .orElse(null);

        if (reservacion == null) {
            return ResponseEntity.status(404).body("La reservación no existe.");
        }


        // Verificar si la reserva pertenece al usuario autenticado
        if (!reservacion.getUsuario().getId().equals(usuario.getId())) {
            return ResponseEntity.status(403).body("No puedes cancelar una reservación que no es tuya.");
        }

        if (reservacion.getFechaFin().isBefore(LocalDate.now())) {
            return ResponseEntity.status(400).body("No puedes cancelar una reservación que ya ha finalizado.");
        }

        reservacionRepo.delete(reservacion);
        return ResponseEntity.ok("Reservación cancelada correctamente.");
    }

}
