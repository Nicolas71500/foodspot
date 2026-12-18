package fr.foodspot;

import java.time.Instant;
import java.util.List;
import java.util.Set;

public final class Model {
    private Model() {}

    public enum Category { PIZZA, SALADE, PLAT }

    public enum Payment { CB, SANS_CONTACT, APPLE_PAY, ESPECES }

    public enum ReportType { MACHINE_EN_PANNE, PAIEMENT_REFUSE, PRODUIT_INCORRECT, AUTRE }

    /** stock == null : disponible sans limite connue ; 0 : épuisé. */
    public record Item(String name, String ingredients, int price, Integer stock) {}

    public record Machine(String id, String name, String address, double lat, double lng,
                          Category category, boolean open, int stamps, Set<Payment> payments, List<Item> items) {
        public int minPrice() {
            return items.stream().mapToInt(Item::price).min().orElse(0);
        }
    }

    /** Vue envoyée à l'application : la machine, son prix d'appel et sa distance. */
    public record MachineView(String id, String name, String address, double lat, double lng,
                              Category category, boolean open, int stamps, Set<Payment> payments, List<Item> items,
                              int minPrice, int distanceMeters, int walkMinutes) {}

    public record ReportRequest(ReportType type, String comment) {}

    public record Report(long id, String machineId, ReportType type, String comment, Instant createdAt) {}
}
