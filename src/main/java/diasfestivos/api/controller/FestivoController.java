package diasfestivos.api.controller;

import diasfestivos.api.dto.FestivoRequest;
import diasfestivos.api.model.Festivo;
import diasfestivos.api.model.Pais;
import diasfestivos.api.model.TipoFestivo;
import diasfestivos.api.repository.FestivoRepository;
import diasfestivos.api.repository.PaisRepository;
import diasfestivos.api.repository.TipoFestivoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/festivos")
public class FestivoController {

    private final FestivoRepository festivoRepo;
    private final PaisRepository paisRepo;
    private final TipoFestivoRepository tipoRepo;

    public FestivoController(FestivoRepository festivoRepo,
                             PaisRepository paisRepo,
                             TipoFestivoRepository tipoRepo) {
        this.festivoRepo = festivoRepo;
        this.paisRepo = paisRepo;
        this.tipoRepo = tipoRepo;
    }

    // Obtener todos los festivos
    @GetMapping
    public List<Festivo> getAll() {
        return festivoRepo.findAll();
    }

    // Obtener un festivo por ID
    @GetMapping("/{id}")
    public ResponseEntity<Festivo> getById(@PathVariable Integer id) {
        return festivoRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Crear un festivo
    @PostMapping
    public ResponseEntity<?> create(@RequestBody FestivoRequest rq) {
        Optional<Pais> p = paisRepo.findById(rq.getPaisId());
        Optional<TipoFestivo> t = tipoRepo.findById(rq.getTipoId());

        if (p.isEmpty() || t.isEmpty()) {
            return ResponseEntity.badRequest().body("Pais o TipoFestivo no encontrados (ids inválidos).");
        }

        Festivo f = new Festivo();
        f.setNombre(rq.getNombre());
        f.setDia(rq.getDia());
        f.setMes(rq.getMes());
        f.setDiaspascua(rq.getDiaspascua());
        f.setPais(p.get());
        f.setTipoFestivo(t.get());

        return ResponseEntity.ok(festivoRepo.save(f));
    }

    // Actualizar un festivo
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody FestivoRequest rq) {
        return festivoRepo.findById(id).map(existing -> {
            Optional<Pais> p = paisRepo.findById(rq.getPaisId());
            Optional<TipoFestivo> t = tipoRepo.findById(rq.getTipoId());
            if (p.isEmpty() || t.isEmpty()) {
                return ResponseEntity.badRequest().body("Pais o TipoFestivo no encontrados.");
            }
            existing.setNombre(rq.getNombre());
            existing.setDia(rq.getDia());
            existing.setMes(rq.getMes());
            existing.setDiaspascua(rq.getDiaspascua());
            existing.setPais(p.get());
            existing.setTipoFestivo(t.get());
            return ResponseEntity.ok(festivoRepo.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    // Eliminar un festivo
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        if (!festivoRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        festivoRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
@GetMapping("/validar")
public ResponseEntity<?> validarFestivo(
        @RequestParam Integer paisId,
        @RequestParam String fecha) {
    try {
        // Convertir fecha de String a LocalDate
        LocalDate localDate = LocalDate.parse(fecha);

        int dia = localDate.getDayOfMonth();
        int mes = localDate.getMonthValue();

        // Buscar si existe un festivo con ese país, día y mes
        boolean existe = festivoRepo.existsByPais_IdAndDiaAndMes(paisId, dia, mes);

        if (existe) {
            return ResponseEntity.ok(Map.of("mensaje", "Es Festivo"));
        } else {
            return ResponseEntity.ok(Map.of("mensaje", "No es Festivo"));
        }

    } catch (DateTimeParseException e) {
        // Aquí entra si ponen una fecha inválida (ej: 2023-02-35)
        return ResponseEntity.badRequest().body(
                Map.of("error", "La fecha es inválida o no existe. Usa formato yyyy-MM-dd")
        );
    } catch (Exception e) {
        // Aquí cualquier otro error que no sea de fecha
        return ResponseEntity.internalServerError().body(
                Map.of("error", "Error inesperado en el servidor")
        );
    }
}
// Obtener los festivos de un país para un año específico
@GetMapping("/por-anio")
public ResponseEntity<?> listarFestivosPorAnio(
        @RequestParam Integer paisId,
        @RequestParam Integer anio) {
             System.out.println("📢 paisId = " + paisId + ", año = " + anio);

    try {
        // Aquí sí usamos el repositorio
        List<Festivo> festivos = festivoRepo.findByPais_Id(paisId);

        LocalDate pascua = calcularDomingoPascua(anio);
        List<Map<String, Object>> resultado = new java.util.ArrayList<>();

        for (Festivo f : festivos) {
            LocalDate fechaFestivo = null;

            switch (f.getTipoFestivo().getId()) {
                case 1 -> fechaFestivo = LocalDate.of(anio, f.getMes(), f.getDia()); // Fijo
                case 2 -> fechaFestivo = moverALunes(LocalDate.of(anio, f.getMes(), f.getDia())); // Puente
                case 3 -> fechaFestivo = pascua.plusDays(f.getDiaspascua()); // Pascua
                case 4 -> fechaFestivo = moverALunes(pascua.plusDays(f.getDiaspascua())); // Pascua + Puente
            }

            if (fechaFestivo != null) {
                resultado.add(Map.of(
                        "nombre", f.getNombre(),
                        "fecha", fechaFestivo.toString(),
                        "diaSemana", fechaFestivo.getDayOfWeek().toString()
                ));
            }
        }

        return ResponseEntity.ok(resultado);

    } catch (Exception e) {
        return ResponseEntity.internalServerError().body(
                Map.of("error", "Ocurrió un error al calcular los festivos")
        );
    }
}

// ==================== MÉTODOS AUXILIARES ====================

private LocalDate calcularDomingoPascua(int year) {
    int a = year % 19;
    int b = year % 4;
    int c = year % 7;
    int d = (19 * a + 24) % 30;
    int dias = d + (2 * b + 4 * c + 6 * d + 5) % 7;
    LocalDate domingoRamos = LocalDate.of(year, 3, 15).plusDays(dias);
    return domingoRamos.plusDays(7); // Pascua = Domingo Ramos + 7
}

private LocalDate moverALunes(LocalDate fecha) {
    if (fecha.getDayOfWeek() != java.time.DayOfWeek.MONDAY) {
        return fecha.with(java.time.temporal.TemporalAdjusters.next(java.time.DayOfWeek.MONDAY));
    }
    return fecha;
}

}

