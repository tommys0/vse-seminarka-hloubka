package org.vse.hlubina.zvuk;

import javazoom.jl.player.Player;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Hudba na pozadí (MP3 přes JLayer). Hraje ve vlastním vlákně dokola, dokud se nezavolá {@link #zastav()}.
 * Když soubor chybí nebo se nepodaří přehrát, hra jede dál potichu a nikdy nespadne.
 */
public class Hudba {
    private final Path soubor;
    private volatile boolean hraje;
    private volatile Player prehravac;
    private Thread vlakno;

    public Hudba(Path soubor) {
        this.soubor = soubor;
    }

    /** Spustí hudbu. Vrací false, když není co přehrávat (chybí soubor) nebo už hraje. */
    public synchronized boolean spust() {
        if (hraje || soubor == null || !Files.isRegularFile(soubor)) {
            return false;
        }
        hraje = true;
        vlakno = new Thread(this::prehravejDokola, "hudba");
        vlakno.setDaemon(true);   // nebrání ukončení programu
        vlakno.start();
        return true;
    }

    public synchronized void zastav() {
        hraje = false;
        Player p = prehravac;
        if (p != null) {
            p.close();
        }
    }

    public boolean isHraje() {
        return hraje;
    }

    private void prehravejDokola() {
        while (hraje) {
            try (InputStream in = new BufferedInputStream(Files.newInputStream(soubor))) {
                prehravac = new Player(in);
                prehravac.play();
            } catch (IOException | RuntimeException | javazoom.jl.decoder.JavaLayerException e) {
                // bez zvukové karty nebo se špatným souborem hra pokračuje potichu
                hraje = false;
            }
        }
    }
}
