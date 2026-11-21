import basis.*;
import java.awt.*;


public class Bombe extends Gegenstand
{
    private Bild explosionPic;
    public Bombe(int x, int y, int value, float size)
    {
        super(x,y,value,size);


        pic = new Bild("img/bomb.png");
        pic.setzeSichtbar(false);


        pic.setzePosition(x, y);
        pic.setzeGroesse(size, size);


        explosionPic = new Bild("img/explosion.png");
        explosionPic.setzePosition(x-125, y-125);
        explosionPic.setzeGroesse(300, 300); //explosionsradius war 150 deshalb hier 300
        explosionPic.setzeSichtbar(false);


        this.hide();
    }
    
    
    @Override public void show(){
        this.hidden = false;
        pic.setzeSichtbar(true);
        
        Hilfe.warte(500);
        pic.setzeSichtbar(false);
        explosionPic.setzeSichtbar(true);
        this.spieleSound("sound/bomb.wav");
        Hilfe.warte(500);
        explosionPic.setzeSichtbar(false);
        //hier jetzt die bombe löschen und gucken was flasch läuft


        
    }    
}