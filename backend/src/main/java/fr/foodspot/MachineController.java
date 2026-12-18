package fr.foodspot;

import fr.foodspot.Model.*;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/machines")
public class MachineController {
    // Position de démo : près de la place Darcy, Dijon.
    private static final String DEMO_LAT = "47.3234";
    private static final String DEMO_LNG = "5.03245";

    private final MachineService service;
    private final List<Report> reports = new CopyOnWriteArrayList<>();
    private final AtomicLong sequence = new AtomicLong();

    public MachineController(MachineService service) {
        this.service = service;
    }

    @GetMapping
    public List<MachineView> search(@RequestParam(required = false) List<Category> category,
                                    @RequestParam(required = false) Integer maxPrice,
                                    @RequestParam(required = false) List<Payment> payment,
                                    @RequestParam(required = false) Integer maxDistance,
                                    @RequestParam(defaultValue = DEMO_LAT) double lat,
                                    @RequestParam(defaultValue = DEMO_LNG) double lng) {
        if ((maxPrice != null && maxPrice < 0) || (maxDistance != null && maxDistance < 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Les maximums doivent être positifs");
        }
        return service.search(category, maxPrice, payment, maxDistance, lat, lng);
    }

    @GetMapping("/{id}")
    public MachineView one(@PathVariable String id,
                           @RequestParam(defaultValue = DEMO_LAT) double lat,
                           @RequestParam(defaultValue = DEMO_LNG) double lng) {
        return service.find(id, lat, lng)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping("/{id}/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public Report report(@PathVariable String id, @RequestBody ReportRequest request) {
        if (!service.exists(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if (request.type() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type de problème obligatoire");
        }
        Report report = new Report(sequence.incrementAndGet(), id, request.type(), request.comment(), Instant.now());
        reports.add(report);
        return report;
    }
}
