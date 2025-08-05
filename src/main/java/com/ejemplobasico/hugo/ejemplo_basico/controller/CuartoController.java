package com.ejemplobasico.hugo.ejemplo_basico.controller;

import com.ejemplobasico.hugo.ejemplo_basico.dto.CuartoDTO;
import com.ejemplobasico.hugo.ejemplo_basico.model.Cuarto;
import com.ejemplobasico.hugo.ejemplo_basico.model.Usuario;
import com.ejemplobasico.hugo.ejemplo_basico.repository.CuartoRepository;
import com.ejemplobasico.hugo.ejemplo_basico.repository.ReservacionRepository;
import com.ejemplobasico.hugo.ejemplo_basico.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.method.P;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/cuartos")
public class CuartoController {

    private final ReservacionRepository reservacionRepository;

    private final CuartoRepository cuartoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;


    public CuartoController(CuartoRepository cuartoRepository, ReservacionRepository reservacionRepository) {
        this.cuartoRepository = cuartoRepository;
        this.reservacionRepository = reservacionRepository;
    }

    @GetMapping("/listar")
    public List<Cuarto> listarCuartos() {
        return cuartoRepository.findAll();
    }

    @GetMapping("/disponibles")
    public List<Cuarto> obtenerCuartosDisponibles(
            @RequestParam String tipo,
            @RequestParam int capacidad,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin
    ) {
        List<Cuarto> posibles = cuartoRepository.findByTipoAndCapacidadGreaterThanEqual(tipo, capacidad);

        System.out.println("✅ Se llamó al método de cuartos disponibles");

        return posibles.stream()
                .filter(cuarto -> !reservacionRepository.existsByCuartoAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(
                        cuarto, fin, inicio))
                .collect(Collectors.toList());
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<?> obtenerCuartoPorId(@PathVariable Long id) {
        Optional<Cuarto> cuarto = cuartoRepository.findById(id);
        if (cuarto.isPresent()) {
            return ResponseEntity.ok(cuarto.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cuarto no encontrado");
        }
    }


    @GetMapping("/admin/todos")
    public ResponseEntity<?> obtenerTodosLosCuartos(Principal principal) {
        String email = principal.getName();

        // Buscar el usuario en la base de datos
        Usuario user = usuarioRepository.findByEmail(email).orElse(null);

        if (user == null || !"ADMIN".equals(user.getRol())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No autorizado");
        }

        return ResponseEntity.ok(cuartoRepository.findAll());
    }

    @GetMapping("/admin/ocupado")
    public boolean estaOcupado(
            @RequestParam Long cuartoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha
    ) {
        Cuarto cuarto = cuartoRepository.findById(cuartoId).orElseThrow();
        return reservacionRepository.existsByCuartoAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(
                cuarto, fecha, fecha
        );
    }



    // 🔐 Solo admin puede crear
    @PostMapping("/admin/crear")
    public ResponseEntity<?> crearCuarto(@RequestBody CuartoDTO dto, Principal principal) {
        String email = principal.getName();

        // Buscar el usuario en la base de datos
        Usuario user = usuarioRepository.findByEmail(email).orElse(null);

        if (user == null || !"ADMIN".equals(user.getRol())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No autorizado");
        }

        Cuarto cuarto = new Cuarto();
        cuarto.setNumero(dto.numero);
        cuarto.setTipo(dto.tipo);
        cuarto.setCapacidad(dto.capacidad);
        cuarto.setPrecio(dto.precio);
        cuarto.setDescripcion(dto.descripcion);
        cuarto.setImagenUrl(dto.imagenUrl);
        return ResponseEntity.ok(cuartoRepository.save(cuarto));
    }

    // 🔐 Solo admin puede editar
    @PutMapping("/admin/editar/{id}")
    public ResponseEntity<?> editarCuarto(@PathVariable Long id, @RequestBody CuartoDTO dto, Principal principal) {
        String email = principal.getName();

        // Buscar el usuario en la base de datos
        Usuario user = usuarioRepository.findByEmail(email).orElse(null);

        if (user == null || !"ADMIN".equals(user.getRol())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No autorizado en la edicion");
        }

        Cuarto cuarto = cuartoRepository.findById(id).orElseThrow();
        cuarto.setNumero(dto.numero);
        cuarto.setTipo(dto.tipo);
        cuarto.setCapacidad(dto.capacidad);
        cuarto.setPrecio(dto.precio);
        cuarto.setDescripcion(dto.descripcion);
        cuarto.setImagenUrl(dto.imagenUrl);
        return ResponseEntity.ok(cuartoRepository.save(cuarto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerCuartoPorId(@PathVariable Long id, Principal principal) {
        String email = principal.getName();

        Usuario user = usuarioRepository.findByEmail(email).orElse(null);
        if (user == null || !"ADMIN".equals(user.getRol())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No autorizado");
        }

        Cuarto cuarto = cuartoRepository.findById(id).orElse(null);

        if (cuarto == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cuarto no encontrado");
        }

        return ResponseEntity.ok(cuarto);
    }




    // 🔐 Solo admin puede eliminar
    @DeleteMapping("/admin/eliminar/{id}")
    public ResponseEntity<?> eliminarCuarto(@PathVariable Long id, Principal principal) {
        String email = principal.getName();

        // Buscar el usuario en la base de datos
        Usuario user = usuarioRepository.findByEmail(email).orElse(null);

        if (user == null || !"ADMIN".equals(user.getRol())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No autorizado en la eliminacion");
        }
        if (!cuartoRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Cuarto no encontrado");
        }

        cuartoRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
