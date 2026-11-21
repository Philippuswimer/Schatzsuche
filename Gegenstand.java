import basis.*; 
import java.awt.*; 
abstract public class Gegenstand
{
    public int x,y; 
    protected int value; 
    public float size; 
    protected boolean hidden;
    protected Bild pic;


    public Gegenstand(int x, int y, int value, float size)
    {
        this.x = x;
        this.y = y;
        this.value = value;
        this.size = size;
        this.hidden = true; 
        
        
    }


    public void draw(){}


    public void react(){}




    public int reagiereAufMaus(int mx, int my){
        if (mx>this.x&& mx< this.size+this.x && my>this.y&& my< this.size+this.y) {
            this.show(); 
            Hilfe.warte(500);
            this.hide();
            return this.value;
        } 
        return 0;
    }


    public void hide(){
        this.hidden = true;
        pic.setzeSichtbar(false);
    }


    abstract public void show();


} 