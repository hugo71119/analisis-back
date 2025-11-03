package com.ejemplobasico.hugo.ejemplo_basico.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import com.ejemplobasico.hugo.ejemplo_basico.model.Usuario;
import com.ejemplobasico.hugo.ejemplo_basico.model.Reservacion;
import com.ejemplobasico.hugo.ejemplo_basico.repository.UsuarioRepository;
import com.ejemplobasico.hugo.ejemplo_basico.repository.ReservacionRepository;
import java.security.Principal;
import java.util.List;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/analyst")
public class AnalystController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ReservacionRepository reservacionRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getAnalystDashboard(Principal principal) {
        String email = principal.getName();
        
        // Buscar el usuario en la base de datos
        Usuario user = usuarioRepository.findByEmail(email).orElse(null);

        if (user == null || !"ANALYST".equals(user.getRol())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No autorizado para acceder al dashboard");
        }

        // Aquí irá la lógica para el dashboard del analista
        return ResponseEntity.ok("Analyst Dashboard Data");
    }

    @GetMapping("/reports")
    public ResponseEntity<?> getAnalystReports(Principal principal) {
        String email = principal.getName();
        
        // Buscar el usuario en la base de datos
        Usuario user = usuarioRepository.findByEmail(email).orElse(null);

        if (user == null || !"ANALYST".equals(user.getRol())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No autorizado para acceder a los reportes");
        }

        // Aquí irá la lógica para los reportes del analista
        return ResponseEntity.ok("Analyst Reports Data");
    }

    @GetMapping("/reservaciones/download")
    public ResponseEntity<?> downloadReservaciones(Principal principal) {
        String email = principal.getName();
        
        // Buscar el usuario en la base de datos
        Usuario user = usuarioRepository.findByEmail(email).orElse(null);

        if (user == null || !"ANALYST".equals(user.getRol())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No autorizado para descargar reservaciones");
        }

        // Obtener todas las reservaciones
        List<Reservacion> reservaciones = reservacionRepository.findAll();
        
        // Crear el contenido del CSV
        StringBuilder csvContent = new StringBuilder();
        csvContent.append("ID,Fecha Inicio,Fecha Fin,Usuario,Email Usuario,Número de Cuarto,Tipo de Cuarto,Precio\n");

        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;
        
        for (Reservacion reservacion : reservaciones) {
            csvContent.append(String.format("%d,%s,%s,%s,%s,%s,%s,%.2f\n",
                reservacion.getId(),
                reservacion.getFechaInicio().format(formatter),
                reservacion.getFechaFin().format(formatter),
                reservacion.getUsuario().getNombre(),
                reservacion.getUsuario().getEmail(),
                reservacion.getCuarto().getNumero(),
                reservacion.getCuarto().getTipo(),
                reservacion.getCuarto().getPrecio()
            ));
        }

        // Configurar la respuesta HTTP
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", "reservaciones.csv");

        return ResponseEntity.ok()
            .headers(headers)
            .body(csvContent.toString());
    }
}