import basis.*; 
import java.awt.*; 
import java.util.Arrays;
import javax.sound.sampled.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;
import javax.swing.JOptionPane;

public class Main
{
    private Fenster window;
    private Maus mausi;    
    private Gegenstand[] object;
    private int punkte;
    private Stift pen;
    private Knopf kEnde; 
    private Knopf kScan;
    private BeschriftungsFeld  punkteAnzeige;
    private static int WIDTH = 1600;
    private static int HEIGHT = 900;
    private static int objectCount = Hilfe.zufall(30, 60); 
    private static int size = 50;
    private Bild background;
    private int[] objCounter; // 0: bombe, 1: schatz, 2: müll
    private BeschriftungsFeld  closeness;
    private BeschriftungsFeld closenessSentence;
    private BeschriftungsFeld objectCountText;
    private BeschriftungsFeld tObjInRange; 
    private Bild radarBild;

    public Main(){
        window = new Fenster(1600+300, 900, false);
        object = new Gegenstand[objectCount];
        mausi = new Maus();
        pen = new Stift();
        objCounter = new int[3];

        kEnde = new Knopf("Schließen", WIDTH + 50, 850, 100, 30);
        kScan = new Knopf("Scan (-5 Pkt.)", WIDTH + 50, 400, 200, 60);

        punkteAnzeige = new BeschriftungsFeld ("", WIDTH + 10, 10, 250, 30);
        closenessSentence = new BeschriftungsFeld ("", WIDTH + 10, 40, 250, 30);
        closeness = new BeschriftungsFeld ("", WIDTH + 10, 70, 250, 30);
        objectCountText = new BeschriftungsFeld("", WIDTH + 10, 100, 250, 120);
        tObjInRange = new BeschriftungsFeld("", WIDTH + 50, 500, 250, 100);

        pen.bewegeBis(WIDTH, HEIGHT);
        pen.zeichneLinie(WIDTH, 0);

        run();
    }

    private void run(){
        punkte = 0;
        punkteAnzeige.setzeSchriftGroesse(20);
        punkteAnzeige.setzeText("Punkte: " + punkte);
        closeness.setzeSchriftGroesse(20);
        closenessSentence.setzeSchriftGroesse(20);
        closenessSentence.setzeText("Klicke ins Spielfeld");
        tObjInRange.setzeSchriftGroesse(20);

        for (int i = 0; i<objectCount; i++){
            int j = Hilfe.zufall(0,10);
            Vector vec = rand();
            if(j<3){object[i] = new Bombe(vec.x, vec.y, -10, size);}
            else if(j<9){object[i] = new Muell(vec.x, vec.y, 1, size);}
            else{object[i] = new Schatz(vec.x, vec.y, 25, size);}
        }
        for (Gegenstand obj:object) {
            if(obj instanceof Bombe){objCounter[0] ++;} 
            else if(obj instanceof Schatz){objCounter[1] ++;} 
            else {objCounter[2] ++;} 
        }
        objectCountText.setzeSchriftGroesse(20);
        objectCountText.setzeText(
            "<html><b>Übrige Gegenstände:</b><br>" +
            "&bull; Bombe: " + objCounter[0] + "<br>" +
            "&bull; Schatz: " + objCounter[1] + "<br>" +
            "&bull; Müll: " + objCounter[2] +
            "</html>"
        );
        radarBild = new Bild("img/radar.png");
        radarBild.setzeSichtbar(false); 

        background = new Bild("img/background.png");
        background.setzePosition(0, 0);
        background.setzeGroesse(1600, 900);

        window.setzeSichtbar(true);
        gameLoop();

    }

    private void gameLoop(){
        boolean scanAktiv = false;
        while (!kEnde.wurdeGedrueckt()) {
            Hilfe.kurzePause();
            int mx = mausi.hPosition();
            int my = mausi.vPosition();

            if (kScan.wurdeGedrueckt() && punkte >= 5 && !scanAktiv) {
                scanAktiv = true;
                punkte -= 5;
                punkteAnzeige.setzeText("Punkte: " + punkte);
                tObjInRange.setzeText("<html><i>Radar bereit: Klicke ins Feld!</i></html>");
            }

            if (mausi.istGedrueckt()) {
                while (mausi.istGedrueckt()) {
                    Hilfe.kurzePause();
                }

                if(!scanAktiv){
                    int lastFinalPunkte = punkte;
                    closenessSentence.setzeText("<html><u>Nähe zum nächsten: </u></html>");
                    for (Gegenstand obj : object) {
                        int lastPunkteTemp = punkte;
                        if (!obj.gefunden) {
                            punkte += obj.reagiereAufMaus(mx, my);
                        }
                        if (punkte != lastPunkteTemp) {
                            if (obj instanceof Bombe) {
                                objCounter[0]--;
                                sprengeBombe((Bombe) obj); 
                            } 
                            else if (obj instanceof Schatz) { objCounter[1]--; } 
                            else { objCounter[2]--; }

                            objectCountText.setzeText(
                                "<html><b>Übrige Gegenstände:</b><br>" +
                                "&bull; Bombe: " + objCounter[0] + "<br>" +
                                "&bull; Schatz: " + objCounter[1] + "<br>" +
                                "&bull; Müll: " + objCounter[2] +
                                "</html>"
                            );
                        }
                    }

                    if (punkte == lastFinalPunkte) {
                        double lowestDistance = Double.MAX_VALUE;
                        for (Gegenstand obj : object) {
                            if (!obj.gefunden) {
                                double nearestX = Math.max(obj.x, Math.min(mx, obj.x + obj.size));
                                double nearestY = Math.max(obj.y, Math.min(my, obj.y + obj.size));
                                double distance = Hilfe.wurzel(Hilfe.quadrat(mx - nearestX) + Hilfe.quadrat(my - nearestY));

                                if (distance < lowestDistance) {
                                    lowestDistance = distance;
                                }
                            }
                        }

                        if (lowestDistance >= 450) { closeness.setzeText("<html><font color='#0055FF'>eiskalt</font></html>"); }
                        else if (lowestDistance >= 250) { closeness.setzeText("<html><font color='#00AAFF'>kalt</font></html>"); }
                        else if (lowestDistance >= 140) { closeness.setzeText("<html><font color='#00AA44'>lauwarm</font></html>"); }
                        else if (lowestDistance >= 70) { closeness.setzeText("<html><font color='#DDAA00'>warm</font></html>"); }
                        else if (lowestDistance >= 25) { closeness.setzeText("<html><font color='#FF6600'><b>heiß</b></font></html>"); }
                        else { closeness.setzeText("<html><font color='#E60000'><b>brennend heiß</b></font></html>"); }
                    }
                    punkteAnzeige.setzeText("Punkte: " + punkte);
                    if (objCounter[1] == 0) {
                        spielBeenden();
                        break;
                    }

                } else { //scan teil
                    this.spieleSound("sound/radar.wav");
                    starteRadarWelle(mx,my);
                    int[] inRangeCounter = new int[2]; // 0: bombe, 1: schatz
                    scanAktiv = false;

                    for (Gegenstand objInRange : object) {
                        if (!objInRange.gefunden) {
                            double nearestX = Math.max(objInRange.x, Math.min(mx, objInRange.x + objInRange.size));
                            double nearestY = Math.max(objInRange.y, Math.min(my, objInRange.y + objInRange.size));
                            double distance = Hilfe.wurzel(Hilfe.quadrat(mx - nearestX) + Hilfe.quadrat(my - nearestY));

                            if (distance < 250) {
                                if (objInRange instanceof Bombe) { inRangeCounter[0]++; }
                                else if (objInRange instanceof Schatz) { inRangeCounter[1]++; }
                            }
                        }
                    }

                    tObjInRange.setzeText(
                        "<html><b>Radar-Ergebnis:</b><br>" +
                        "&bull; Bomben: <font color='#E60000'>" + inRangeCounter[0] + "</font><br>" +
                        "&bull; Schätze: <font color='#00AA44'>" + inRangeCounter[1] + "</font>" +
                        "</html>"
                    );
                }
            }
        }
        window.gibFrei();
    }

    private void sprengeBombe(Bombe b) {
        double radius = 150;
        for (Gegenstand target : object) {
            if (!target.gefunden && target != b) {
                double distance = Hilfe.wurzel(Hilfe.quadrat(b.x - target.x) + Hilfe.quadrat(b.y - target.y));
                if (distance <= radius) {
                    target.gefunden = true;

                    if (target instanceof Bombe) {
                        objCounter[0]--;
                        target.show(); 
                        sprengeBombe((Bombe) target); 
                    } else if (target instanceof Schatz) {
                        objCounter[1]--;
                    } else {
                        objCounter[2]--;
                    }
                }
            }
        }
    }

    private void spieleSound(String dateipfad) {
        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(new File(dateipfad));
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.start();
        } catch (Exception e) {
            System.out.println("Sound konnte nicht abgespielt werden: " + e.getMessage());
        }
    }

    private void spielBeenden() {
        String name = JOptionPane.showInputDialog(
                window.getMeinJFrame(), 
                "Alle Schätze wurden gefunden oder zerstört!\nDeine Punktzahl: " + punkte + "\n\nDein Name für die Bestenliste:", 
                "Spielende", 
                JOptionPane.PLAIN_MESSAGE
            );

        if (name == null || name.trim().isEmpty()) {
            name = "Anonym";
        }

        String topListe = speichereUndZeigeHighscore(name.trim(), punkte);
        JOptionPane.showMessageDialog(window.getMeinJFrame(), topListe, "Top 5 Bestenliste", JOptionPane.INFORMATION_MESSAGE);
    }

    private String speichereUndZeigeHighscore(String neuerName, int neuePunkte) {
        File datei = new File("highscore.txt");
        java.util.List<String[]> eintraege = new ArrayList<>();

        if (datei.exists()) {
            try (Scanner sc = new Scanner(datei)) {
                while (sc.hasNextLine()) {
                    String zeile = sc.nextLine();
                    String[] teile = zeile.split(";");
                    if (teile.length == 2) {
                        eintraege.add(teile);
                    }
                }
            } catch (Exception e) {
                System.out.println("Fehler beim Lesen: " + e.getMessage());
            }
        }

        eintraege.add(new String[]{neuerName, String.valueOf(neuePunkte)});
        eintraege.sort((a, b) -> Integer.parseInt(b[1]) - Integer.parseInt(a[1]));

        StringBuilder ausgabe = new StringBuilder("=== BESTENLISTE (TOP 5) ===\n\n");
        try (PrintWriter writer = new PrintWriter(new FileWriter(datei))) {
            int limit = Math.min(5, eintraege.size());
            for (int i = 0; i < limit; i++) {
                String n = eintraege.get(i)[0];
                String p = eintraege.get(i)[1];
                writer.println(n + ";" + p);
                ausgabe.append((i + 1)).append(". ").append(n).append(" — ").append(p).append(" Punkte\n");
            }
        } catch (Exception e) {
            System.out.println("Fehler beim Speichern: " + e.getMessage());
        }

        return ausgabe.toString();
    }

    public void starteRadarWelle(double mitteX, double mitteY) {
        radarBild.setzeSichtbar(true);

        for (int radius = 10; radius <= 250; radius += 4) {
            radarBild.setzeSichtbar(false);
            int durchmesser = radius * 2;
            radarBild.setzeGroesse(durchmesser, durchmesser);
            radarBild.setzePosition(mitteX - radius, mitteY - radius);
            radarBild.setzeSichtbar(true);
            Hilfe.warte(15);
        }

        radarBild.setzeSichtbar(false); // Nach dem Scan wieder ausblenden
    }

    public record Vector(int x, int y){}
    private Vector rand(){
        return new Vector(Hilfe.zufall(0, WIDTH-size), Hilfe.zufall(0, HEIGHT-size)); 
    }
}
