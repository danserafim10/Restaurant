package org.example.laandrei.service;

import org.example.laandrei.Bautura;
import org.example.laandrei.Mancare;
import org.example.laandrei.Produs;
import org.example.laandrei.model.ComandaItem;
import org.example.laandrei.repository.OfertaRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service pentru calcularea reducerilor bazate pe ofertele active.
 * SEPARARE MVC: Logică complexă de calcul NU e în controller!
 *
 * Implementează cele 3 strategii de oferte:
 * 1. Happy Hour: A doua băutură -50%
 * 2. Meal Deal: Pizza + desert → desert -25%
 * 3. Party Pack: 4 pizza → cea mai ieftină gratis
 */
public class OfertaService {

    private static final String COD_HAPPY_HOUR = "HAPPY_HOUR";
    private static final String COD_MEAL_DEAL = "MEAL_DEAL";
    private static final String COD_PARTY_PACK = "PARTY_PACK";

    private final OfertaRepository ofertaRepository;

    public OfertaService(OfertaRepository ofertaRepository) {
        this.ofertaRepository = ofertaRepository;
    }

    /**
     * Aplică toate ofertele active pe lista de items.
     * Modifică obiectele ComandaItem direct (setează reducere și descriere).
     */
    public void aplicaOferte(List<ComandaItem> items) {
        // Reset reduceri înainte de recalculare
        items.forEach(item -> {
            item.setReducere(0.0);
            item.setDescriereReducere(null);
        });

        // Aplică fiecare ofertă activă
        if (ofertaRepository.isOfertaActiva(COD_HAPPY_HOUR)) {
            aplicaHappyHour(items);
        }

        if (ofertaRepository.isOfertaActiva(COD_MEAL_DEAL)) {
            aplicaMealDeal(items);
        }

        if (ofertaRepository.isOfertaActiva(COD_PARTY_PACK)) {
            aplicaPartyPack(items);
        }
    }

    /**
     * HAPPY HOUR: Fiecare a doua băutură are reducere 50%.
     * Algorit: Sortează băuturile după preț (crescător), aplică 50% reducere la fiecare a doua.
     */
    private void aplicaHappyHour(List<ComandaItem> items) {
        // Extrage toate băuturile și extinde lista cu cantitățile
        List<ComandaItem> bauturi = new ArrayList<>();
        for (ComandaItem item : items) {
            if (item.getProdus() instanceof Bautura) {
                for (int i = 0; i < item.getCantitate(); i++) {
                    bauturi.add(item);
                }
            }
        }

        if (bauturi.size() < 2) {
            return; // Nu se aplică dacă nu sunt cel puțin 2 băuturi
        }

        // Sortează băuturile după preț (crescător) - cele mai ieftine primesc reducere
        bauturi.sort(Comparator.comparingDouble(item -> item.getPretUnitar()));

        // Aplică 50% reducere la fiecare a doua băutură
        for (int i = 1; i < bauturi.size(); i += 2) {
            ComandaItem item = bauturi.get(i);
            double reducere = item.getPretUnitar() * 0.5;
            item.setReducere(item.getReducere() + reducere);
            item.setDescriereReducere("Happy Hour: -50% la a doua băutură");
        }
    }

    /**
     * MEAL DEAL: La orice Pizza comandată, cel mai ieftin desert are reducere 25%.
     * Algorit: Dacă există pizza ȘI desert, aplică 25% reducere la cel mai ieftin desert.
     */
    private void aplicaMealDeal(List<ComandaItem> items) {
        // Verifică dacă există pizza
        boolean arePizza = items.stream()
                .anyMatch(item -> {
                    Produs p = item.getProdus();
                    return p instanceof Mancare && p.getNume().toLowerCase().contains("pizza");
                });

        if (!arePizza) {
            return; // Nu se aplică dacă nu e pizza
        }

        // Găsește cel mai ieftin desert
        items.stream()
                .filter(item -> {
                    Produs p = item.getProdus();
                    return p instanceof Mancare &&
                           p.getCategorie() != null &&
                           p.getCategorie().equalsIgnoreCase("Desert");
                })
                .min(Comparator.comparingDouble(ComandaItem::getPretUnitar))
                .ifPresent(desertItem -> {
                    double reducere = desertItem.getPretUnitar() * 0.25;
                    desertItem.setReducere(desertItem.getReducere() + reducere);
                    desertItem.setDescriereReducere("Meal Deal: -25% la desert cu Pizza");
                });
    }

    /**
     * PARTY PACK: La 4 Pizza comandate, una (cea mai ieftină) este gratuită.
     * Algorit: Numără pizza, dacă >= 4, cea mai ieftină devine gratis.
     */
    private void aplicaPartyPack(List<ComandaItem> items) {
        // Extrage toate pizza-urile și extinde lista cu cantitățile
        List<ComandaItem> pizzas = new ArrayList<>();
        for (ComandaItem item : items) {
            Produs p = item.getProdus();
            if (p instanceof Mancare && p.getNume().toLowerCase().contains("pizza")) {
                for (int i = 0; i < item.getCantitate(); i++) {
                    pizzas.add(item);
                }
            }
        }

        if (pizzas.size() < 4) {
            return; // Nu se aplică dacă nu sunt cel puțin 4 pizza
        }

        // Găsește cea mai ieftină pizza
        ComandaItem celMaiIeftinPizza = pizzas.stream()
                .min(Comparator.comparingDouble(ComandaItem::getPretUnitar))
                .orElse(null);

        if (celMaiIeftinPizza != null) {
            double reducere = celMaiIeftinPizza.getPretUnitar();
            celMaiIeftinPizza.setReducere(celMaiIeftinPizza.getReducere() + reducere);
            celMaiIeftinPizza.setDescriereReducere("Party Pack: Pizza GRATIS la 4 comandate!");
        }
    }

    /**
     * Calculează reducerea totală pentru o listă de items.
     */
    public double calculeazaTotalReduceri(List<ComandaItem> items) {
        return items.stream()
                .mapToDouble(ComandaItem::getReducere)
                .sum();
    }
}

