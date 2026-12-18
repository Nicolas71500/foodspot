package fr.foodspot;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class MachineApiTest {
    @Autowired MockMvc mvc;

    @Test void sansFiltreToutesLesMachinesSontListees() throws Exception {
        mvc.perform(get("/api/machines")).andExpect(jsonPath("$.length()").value(7))
                .andExpect(jsonPath("$[0].id").value("gare"));
    }

    @Test void filtreParType() throws Exception {
        mvc.perform(get("/api/machines?category=PIZZA")).andExpect(jsonPath("$.length()").value(3));
    }

    @Test void unPrixEgalAuMaximumEstInclus() throws Exception {
        mvc.perform(get("/api/machines?maxPrice=9")).andExpect(jsonPath("$.length()").value(2));
    }

    @Test void filtreParPaiement() throws Exception {
        mvc.perform(get("/api/machines?payment=ESPECES")).andExpect(jsonPath("$.length()").value(2));
    }

    @Test void lesFiltresSeCombinent() throws Exception {
        mvc.perform(get("/api/machines?category=PIZZA&maxDistance=1000"))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test void uneValeurNegativeEstRefusee() throws Exception {
        mvc.perform(get("/api/machines?maxPrice=-1")).andExpect(status().isBadRequest());
    }

    @Test void unSignalementEstEnregistre() throws Exception {
        mvc.perform(post("/api/machines/gare/reports").contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"MACHINE_EN_PANNE\"}")).andExpect(status().isCreated());
    }

    @Test void chaqueMachineASaCarteFidelite() throws Exception {
        mvc.perform(get("/api/machines/gare")).andExpect(jsonPath("$.stamps").value(3));
    }

    @Test void machineInconnue() throws Exception {
        mvc.perform(get("/api/machines/inconnue")).andExpect(status().isNotFound());
    }
}
