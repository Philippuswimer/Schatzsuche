import basis.*; 
import java.awt.*; 
import javax.sound.sampled.*;
import java.io.File;
abstract public class Gegenstand
{
    public int x,y; 
    protected int value; 
    public float size; 
    protected boolean hidden;
    protected Bild pic;
    protected boolean gefunden;

    public Gegenstand(int x, int y, int value, float size)
    {
        this.x = x;
        this.y = y;
        this.value = value;
        this.size = size;
        this.hidden = true; 
        this.gefunden = false;

    }
    public int reagiereAufMaus(int mx, int my){
        if (mx>this.x&& mx< this.size+this.x && my>this.y&& my< this.size+this.y) {
            this.show(); 
            Hilfe.warte(500);
            this.hide();
            this.gefunden = true;
            return this.value;
        } 
        return 0;
    }

    public void hide(){
        this.hidden = true;
        pic.setzeSichtbar(false);
    }

    abstract public void show();

    protected void spieleSound(String dateipfad) {
        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(new File(dateipfad));
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.start();
        } catch (Exception e) {
            System.out.println("Sound-Fehler: " + e.getMessage());
        }
    }
} 