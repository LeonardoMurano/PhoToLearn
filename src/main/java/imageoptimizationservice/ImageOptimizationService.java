package imageoptimizationservice;

import exception.FotografiaException;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Objects;

public class ImageOptimizationService {

    private static final double LARGHEZZA_MASSIMA = 3000;
    private static final double ALTEZZA_MASSIMA = 2000;

    private static final float QUALITA_JPEG = 0.85f;

    public byte[] ottimizza(byte[] contenutoOriginale) {

        // Verifica che contenutoOriginale sia valido
        Objects.requireNonNull(contenutoOriginale);
        if (contenutoOriginale.length == 0) {
            throw new IllegalArgumentException("Il contenuto dell'immagine non può essere vuoto.");
        }

        try{
            /** Decodifica dell'immagine originale:
            * ImageIO.read interpreta i byte immessi in ByteArrayInputStream
            * in formato JPEG e ricostruisce l'immagine.
            * Restituisce null se il formato dell'immagine non è compatibile.
            */
            BufferedImage immagineOriginale = ImageIO.read(
                    new ByteArrayInputStream(contenutoOriginale)
            );

            // Verifica se l'immagine è stata decodificata correttamente
            if (immagineOriginale == null) {
                throw new FotografiaException("Impossibile decodificare l'immagine.");
            }

            // Recupera le dimensioni dell'immagine decodificata
            int larghezzaOriginale = immagineOriginale.getWidth();
            int altezzaOriginale = immagineOriginale.getHeight();

            // Calcola il fattore di ridimensionamento dell'immagine decodificata
            double fattoreRidimensionamento = Math.min(
                    LARGHEZZA_MASSIMA / larghezzaOriginale,
                    ALTEZZA_MASSIMA / altezzaOriginale
            );

            // Se un'immagine ha dimensioni inferiori alle massime consentite,
            // non viene ridimensionata
            fattoreRidimensionamento = Math.min(
                    fattoreRidimensionamento,
                    1.0
            );


            /** Calcolo nuove dimensioni effettive dell'immagine:
            * (1) Math.round() restituisce un long arrotondato per eccesso a valore intero;
            * (2) il valore restituito viene castato ad intero (int);
            * (3) Math.max() serve per garantire che la nuova larghezza/altezza sia >=1
            */
            int nuovaLarghezza = Math.max(
                    1,
                    (int) Math.round(larghezzaOriginale * fattoreRidimensionamento)
            );

            int nuovaAltezza = Math.max(
                    1,
                    (int) Math.round(altezzaOriginale * fattoreRidimensionamento)
            );

            // Crea nuova immagine RGB vuota in memoria, con le dimensioni calcolate
            BufferedImage immagineOttimizzata = new BufferedImage(
                    nuovaLarghezza,
                    nuovaAltezza,
                    BufferedImage.TYPE_INT_RGB      /* tipo di rappresentazione dei pixel */
            );

            // Metodo che restituisce oggetto Graphics2D:
            // consente di disegnare su immagineOttimizzata
            Graphics2D graphics = immagineOttimizzata.createGraphics();

            try {
                // 1 - Impostazione qualità campionamento:
                // il valore di un pixel viene calcolato in funzione di quello dei pixel circostanti
                graphics.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BICUBIC
                );

                // 2 - Impostazione qualità del rendering:
                // si privilegia la qualità piuttosto che la velocità
                graphics.setRenderingHint(
                        RenderingHints.KEY_RENDERING,
                        RenderingHints.VALUE_RENDER_QUALITY
                );

                // 3 - Setting antialiasing:
                // riduce la percezione dei bordi seghettati
                graphics.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                // 4 - Disegna su immagineOttimizzata, utilizzando le grafiche impostate
                // riferimento a ImageObserver null: l'operazione avviene in maniera sincrona
                graphics.drawImage(
                        immagineOriginale,
                        0,
                        0,
                        nuovaLarghezza,
                        nuovaAltezza,
                        null
                );
            } finally {
                // Rilascio delle risorse grafiche
                graphics.dispose();
            }

            // Restituisce la nuova immagine codificata in formato JPEG
            return codificaJPEG(immagineOttimizzata);

        } catch (IOException ex) {
            throw new FotografiaException("Ottimizzazione fotografia non riuscita.", ex);
        }
    }

    private byte[] codificaJPEG(BufferedImage immagine) throws IOException {

        // Recupera encoder per la codifica in JPEG
        Iterator<ImageWriter> writers =
                ImageIO.getImageWritersByFormatName("jpeg");

        // Verifica disponibilità di almeno un encoder
        if (!writers.hasNext()) {
            throw new IOException(
                    "Non è disponibile un encoder JPEG."
            );
        }

        // Recupera il primo encoder tra quelli disponibili
        ImageWriter writer = writers.next();


        /** ByteArrayOutputStream: stream di scrittura di byte[] in memoria;
         *  createImageOutputStream: stream orientato alla scrittura di dati immagine;
         *  Il primo viene wrappato nel secondo: lo stream risultante è orientato alla
         *  scrittura di dati immagine sottoforma di byte[] in memoria.
         */
        try (
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                ImageOutputStream imageOutputStream = ImageIO.createImageOutputStream(outputStream)
        ) {

            // Verifica esito creazione stream
            if (imageOutputStream == null) {
                throw new IOException(
                        "Impossibile creare lo stream di output JPEG."
                );
            }

            // Associazione dell'encoder allo stream in cui scrivere i dati prodotti
            writer.setOutput(imageOutputStream);

            // Recupera i parametri di default dell'encoder
            ImageWriteParam parametri = writer.getDefaultWriteParam();


            // Se l'encoder supporta la compressione configurabile,
            // disattiva la scelta automatica della qualità di compressione dell'immagine
            if (parametri.canWriteCompressed()) {
                parametri.setCompressionMode(
                        ImageWriteParam.MODE_EXPLICIT
                );

                // Imposta la qualità di compressione
                parametri.setCompressionQuality(QUALITA_JPEG);
            }

            /** Codifica dell'immagine in formato JPEG:
             *  (1) i metadati di gestione del flusso utilizzati sono default;
             *  (2) IIOImage rappresenta l'immagine da codificare in JPEG:
             *  viene creato passandogli l'immagine da codificare, escludendo metadati e senza miniature;
             *  (3) oggetto contenente le impostazioni da utilizzare nella scrittura.
             */
            writer.write(
                    null,
                    new IIOImage(immagine, null, null),
                    parametri
            );

            // forza la scrittura sullo stream wrappato
            imageOutputStream.flush();

            // restituisce una copia dell'array contenente il JPEG generato
            return outputStream.toByteArray();

        } finally {
            // Rilascio risorse allocate per l'encoder
            writer.dispose();
        }
    }
}
