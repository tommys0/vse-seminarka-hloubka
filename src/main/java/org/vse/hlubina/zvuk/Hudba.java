package org.vse.hlubina.zvuk;

import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.JavaSoundAudioDevice;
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

    private final float hlasitost;

    public Hudba(Path soubor) {
        this(soubor, 1.0);
    }

    /** hlasitost: 0 až 1, kolikrát hlasitější je nahrávka oproti původní (1 = beze změny). */
    public Hudba(Path soubor, double hlasitost) {
        this.soubor = soubor;
        this.hlasitost = (float) Math.max(0, Math.min(1, hlasitost));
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
                prehravac = new Player(in, new ZtlumenyZvuk(hlasitost));
                prehravac.play();
            } catch (IOException | RuntimeException | JavaLayerException e) {
                // bez zvukové karty nebo se špatným souborem hra pokračuje potichu
                hraje = false;
            }
        }
    }

    /** Zvuková karta, která před přehráním ztiší vzorky (JLayer sám hlasitost nemá). */
    private static class ZtlumenyZvuk extends JavaSoundAudioDevice {
        private final float hlasitost;

        ZtlumenyZvuk(float hlasitost) {
            this.hlasitost = hlasitost;
        }

        @Override
        protected void writeImpl(short[] samples, int offs, int len) throws JavaLayerException {
            short[] tisi = new short[len];
            for (int i = 0; i < len; i++) {
                tisi[i] = (short) (samples[offs + i] * hlasitost);
            }
            super.writeImpl(tisi, 0, len);
        }
    }
}
