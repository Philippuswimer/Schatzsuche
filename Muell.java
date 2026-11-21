import basis.*;
import java.awt.*;


public class Muell extends Gegenstand
{
    public Muell(int x, int y, int value, float size)
    {
        super(x,y,value,size);
        pic = new Bild("img/dirt.png");
        pic.setzeSichtbar(false);
        pic.setzePosition(x, y);
        pic.setzeGroesse(size, size);


        this.hide();
    }


    @Override public void show(){
        this.hidden = false;
        this.spieleSound("sound/dirt.wav");
        pic.setzeSichtbar(true);
        
    }    
    
}
