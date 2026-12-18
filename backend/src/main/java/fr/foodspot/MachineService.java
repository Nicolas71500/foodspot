package fr.foodspot;

import fr.foodspot.Model.*;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class MachineService {
    private static final double EARTH_RADIUS_M = 6_371_000;
    private static final double WALK_METERS_PER_MINUTE = 80;

    private final MachineCatalog catalog;

    public MachineService(MachineCatalog catalog) {
        this.catalog = catalog;
    }

    /** Les filtres se cumulent (ET) ; à l'intérieur d'un filtre, les choix s'additionnent (OU). */
    public List<MachineView> search(List<Category> categories, Integer maxPrice, List<Payment> payments,
                                    Integer maxDistance, double lat, double lng) {
        return catalog.all().stream()
                .filter(m -> categories == null || categories.isEmpty() || categories.contains(m.category()))
                // Une machine ne vend qu'une catégorie : le prix porte donc bien sur le type choisi.
                .filter(m -> maxPrice == null || m.minPrice() <= maxPrice)
                .filter(m -> payments == null || payments.isEmpty()
                        || payments.stream().anyMatch(m.payments()::contains))
                .map(m -> view(m, lat, lng))
                .filter(v -> maxDistance == null || v.distanceMeters() <= maxDistance)
                .sorted(Comparator.comparingInt(MachineView::distanceMeters))
                .toList();
    }

    public Optional<MachineView> find(String id, double lat, double lng) {
        return catalog.all().stream().filter(m -> m.id().equals(id)).findFirst().map(m -> view(m, lat, lng));
    }

    public boolean exists(String id) {
        return catalog.all().stream().anyMatch(m -> m.id().equals(id));
    }

    private MachineView view(Machine m, double lat, double lng) {
        int meters = (int) Math.round(distance(lat, lng, m.lat(), m.lng()));
        int minutes = Math.max(1, (int) Math.ceil(meters / WALK_METERS_PER_MINUTE));
        return new MachineView(m.id(), m.name(), m.address(), m.lat(), m.lng(), m.category(), m.open(), m.stamps(),
                m.payments(), m.items(), m.minPrice(), meters, minutes);
    }

    /** Distance à vol d'oiseau (formule de haversine). */
    static double distance(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.pow(Math.sin(dLng / 2), 2);
        return 2 * EARTH_RADIUS_M * Math.asin(Math.sqrt(a));
    }
}
