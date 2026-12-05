package org.example;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests du chargement des fichiers de configuration du sprint 5 :
 * fichier valide, fichier manquant, config incomplete, JSON casse,
 * priorite du fichier disque sur la copie embarquee dans le jar.
 */
class ConfigLoaderTest {

    @TempDir
    Path dossier;

    private Path ecrire(String nom, String contenu) throws IOException {
        Path fichier = dossier.resolve(nom);
        Files.writeString(fichier, contenu, StandardCharsets.UTF_8);
        return fichier;
    }

    @Test
    void chargeUneConfigComplete() throws IOException {
        Path fichier = ecrire("config_complete.json", """
                {
                  "spawnInterval": 1.5,
                  "superChargePerKill": 10,
                  "heartInterval": 12.0,
                  "difficulty": 0.8
                }
                """);

        GameConfig config = ConfigLoader.load(fichier);

        assertEquals(1.5, config.spawnInterval, 1e-9);
        assertEquals(10, config.superChargePerKill);
        assertEquals(12.0, config.heartInterval, 1e-9);
        assertEquals(0.8, config.difficulty, 1e-9);
    }

    @Test
    void fichierManquantDonneLesValeursParDefaut() {
        // Nom sans copie embarquee dans le jar : le loader retombe sur les defauts du GameConfig
        GameConfig config = ConfigLoader.load(dossier.resolve("config_absente.json"));

        assertEquals(2.0, config.spawnInterval, 1e-9);
        assertEquals(20, config.superChargePerKill);
        assertEquals(15.0, config.heartInterval, 1e-9);
        assertEquals(1.0, config.difficulty, 1e-9);
    }

    @Test
    void configIncompleteGardeLesDefautsPourLesClesAbsentes() throws IOException {
        Path fichier = ecrire("config_partielle.json", "{\"spawnInterval\": 1.5}");

        GameConfig config = ConfigLoader.load(fichier);

        assertEquals(1.5, config.spawnInterval, 1e-9, "La cle presente est bien lue");
        assertEquals(20, config.superChargePerKill, "Cle absente -> valeur par defaut du GameConfig");
        assertEquals(15.0, config.heartInterval, 1e-9);
        assertEquals(1.0, config.difficulty, 1e-9);
    }

    @Test
    void jsonInvalideRetombeSurLesDefautsSansPlanter() throws IOException {
        Path fichier = ecrire("config_cassee.json", "{ ceci n'est pas du json ");

        GameConfig config = ConfigLoader.load(fichier);

        assertEquals(2.0, config.spawnInterval, 1e-9);
        assertEquals(20, config.superChargePerKill);
    }

    @Test
    void leFichierDisqueEstPrioritaireSurLaRessourceEmbarquee() throws IOException {
        // La copie embarquee dans le jar vaut 10 : le fichier a cote du jar doit gagner
        Path fichier = ecrire("config.json", "{\"superChargePerKill\": 7}");

        GameConfig config = ConfigLoader.load(fichier);

        assertEquals(7, config.superChargePerKill,
                "Le fichier disque passe avant la ressource embarquee dans le jar");
    }

    @Test
    void chargeLesVagues() throws IOException {
        Path fichier = ecrire("waves.json", """
                {"waves": [
                  {"type": "RAPIDE", "count": 4, "interval": 0.5},
                  {"type": "TANK", "count": 2, "interval": 1.5}
                ]}
                """);

        WavesConfig waves = ConfigLoader.loadWaves(fichier);

        assertEquals(2, waves.waves.size());
        assertEquals("RAPIDE", waves.waves.get(0).type);
        assertEquals(4, waves.waves.get(0).count);
        assertEquals(0.5, waves.waves.get(0).interval, 1e-9);
        assertEquals("TANK", waves.waves.get(1).type);
        assertEquals(2, waves.waves.get(1).count);
        assertEquals(1.5, waves.waves.get(1).interval, 1e-9);
    }

    @Test
    void vaguesManquantesDonnentUneConfigVide() {
        WavesConfig waves = ConfigLoader.loadWaves(dossier.resolve("waves_absentes.json"));

        assertNotNull(waves, "On ne doit jamais renvoyer null");
        assertTrue(waves.waves.isEmpty());
    }
}
