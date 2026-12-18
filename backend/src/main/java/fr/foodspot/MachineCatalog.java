package fr.foodspot;

import fr.foodspot.Model.*;
import java.util.EnumSet;
import java.util.List;
import org.springframework.stereotype.Component;

/** Données fictives reprises des maquettes (y compris les tampons de fidélité). */
@Component
public class MachineCatalog {
    private final List<Machine> machines = List.of(
            new Machine("gare", "Gare de Dijon-Ville", "Cour de la Gare, 21000 Dijon",
                    47.3234, 5.0272, Category.PIZZA, true, 3,
                    EnumSet.of(Payment.CB, Payment.SANS_CONTACT, Payment.APPLE_PAY), List.of(
                    new Item("Chèvre-miel", "Chèvre, miel, mozzarella", 12, null),
                    new Item("Poulet", "Poulet, poivrons, crème", 12, null),
                    new Item("Margherita", "Tomate, mozzarella, basilic", 10, 2),
                    new Item("4 fromages", "Mozzarella, bleu, chèvre", 13, 0),
                    new Item("Reine", "Jambon, champignons, mozzarella", 11, null),
                    new Item("Pepperoni", "Tomate, mozzarella, pepperoni", 12, 3),
                    new Item("Végétarienne", "Poivrons, champignons, olives", 11, null),
                    new Item("Savoyarde", "Reblochon, lardons, oignons", 13, 1))),
            new Machine("toison-dor", "Toison d’Or", "Route de Langres, 21000 Dijon",
                    47.343, 5.05, Category.PIZZA, true, 0,
                    EnumSet.of(Payment.CB, Payment.SANS_CONTACT, Payment.APPLE_PAY), List.of(
                    new Item("Margherita", "Tomate, mozzarella, basilic", 10, null),
                    new Item("4 fromages", "Mozzarella, bleu, chèvre", 13, null),
                    new Item("Poulet", "Poulet, poivrons, crème", 12, 1),
                    new Item("Chèvre-miel", "Chèvre, miel, mozzarella", 12, 0),
                    new Item("Reine", "Jambon, champignons, mozzarella", 11, null),
                    new Item("Pepperoni", "Tomate, mozzarella, pepperoni", 12, 3),
                    new Item("Végétarienne", "Poivrons, champignons, olives", 11, null),
                    new Item("Savoyarde", "Reblochon, lardons, oignons", 13, 1))),
            new Machine("universite", "Université", "Esplanade Erasme, 21000 Dijon",
                    47.3125, 5.068, Category.PIZZA, true, 7,
                    EnumSet.of(Payment.CB, Payment.SANS_CONTACT, Payment.APPLE_PAY), List.of(
                    new Item("Poulet", "Poulet, poivrons, crème", 12, null),
                    new Item("Margherita", "Tomate, mozzarella, basilic", 10, null),
                    new Item("Chèvre-miel", "Chèvre, miel, mozzarella", 12, null),
                    new Item("4 fromages", "Mozzarella, bleu, chèvre", 13, 3),
                    new Item("Reine", "Jambon, champignons, mozzarella", 11, null),
                    new Item("Pepperoni", "Tomate, mozzarella, pepperoni", 12, 3),
                    new Item("Végétarienne", "Poivrons, champignons, olives", 11, null),
                    new Item("Savoyarde", "Reblochon, lardons, oignons", 13, 1))),
            new Machine("republique", "Place de la République", "Place de la République, 21000 Dijon",
                    47.3285, 5.044, Category.SALADE, true, 5,
                    EnumSet.of(Payment.CB, Payment.SANS_CONTACT, Payment.APPLE_PAY), List.of(
                    new Item("César", "Poulet, parmesan, croûtons", 9, null),
                    new Item("Chèvre chaud", "Chèvre, miel, noix", 10, null),
                    new Item("Grecque", "Tomate, concombre, feta", 9, 2),
                    new Item("Niçoise", "Thon, œuf, olives", 10, 0),
                    new Item("Saumon avocat", "Saumon, avocat, sésame", 11, null),
                    new Item("Quinoa veggie", "Quinoa, courge, chou rouge", 9, 3))),
            new Machine("port-du-canal", "Port du Canal", "Quai Nicolas Rolin, 21000 Dijon",
                    47.3135, 5.029, Category.SALADE, true, 0,
                    EnumSet.of(Payment.CB, Payment.SANS_CONTACT, Payment.APPLE_PAY, Payment.ESPECES), List.of(
                    new Item("Saumon avocat", "Saumon, avocat, sésame", 11, null),
                    new Item("Quinoa veggie", "Quinoa, courge, chou rouge", 9, 3),
                    new Item("César", "Poulet, parmesan, croûtons", 9, null),
                    new Item("Niçoise", "Thon, œuf, olives", 10, 0),
                    new Item("Chèvre chaud", "Chèvre, miel, noix", 10, null),
                    new Item("Grecque", "Tomate, concombre, feta", 9, 2))),
            new Machine("wilson", "Place Wilson", "Place du Président Wilson, 21000 Dijon",
                    47.316, 5.0435, Category.PLAT, true, 1,
                    EnumSet.of(Payment.CB, Payment.SANS_CONTACT, Payment.APPLE_PAY), List.of(
                    new Item("Bœuf bourguignon", "Bœuf, carottes, champignons", 12, null),
                    new Item("Lasagnes", "Bœuf, tomate, béchamel", 11, null),
                    new Item("Poulet curry", "Poulet, curry doux, riz", 11, 2),
                    new Item("Carbonara", "Pâtes, lardons, œuf", 10, 0),
                    new Item("Saumon et riz", "Saumon, riz, citron", 12, null),
                    new Item("Couscous", "Semoule, légumes, pois chiches", 10, 1))),
            new Machine("clemenceau", "Clemenceau", "Boulevard Clemenceau, 21000 Dijon",
                    47.332, 5.053, Category.PLAT, true, 2,
                    EnumSet.of(Payment.CB, Payment.SANS_CONTACT, Payment.APPLE_PAY, Payment.ESPECES), List.of(
                    new Item("Lasagnes", "Bœuf, tomate, béchamel", 11, null),
                    new Item("Saumon et riz", "Saumon, riz, citron", 12, null),
                    new Item("Couscous", "Semoule, légumes, pois chiches", 10, 1),
                    new Item("Carbonara", "Pâtes, lardons, œuf", 10, 0),
                    new Item("Bœuf bourguignon", "Bœuf, carottes, champignons", 12, null),
                    new Item("Poulet curry", "Poulet, curry doux, riz", 11, 2))));

    public List<Machine> all() {
        return machines;
    }
}
