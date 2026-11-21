import basis.*;
import java.awt.*;


public class Schatz extends Gegenstand
{
    public Schatz(int x, int y, int value, float size)
    {
        super(x,y,value,size);


        pic = new Bild("img/treasure.png");
        pic.setzeSichtbar(false);


        pic.setzePosition(x, y);
        pic.setzeGroesse(size, size);


        this.hide();


    }


    @Override public void show(){
        this.hidden = false;
        this.spieleSound("sound/treasure.wav");
        pic.setzeSichtbar(true);
    }    


}