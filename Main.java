import basis.*; 
import java.awt.*; 


public class Main
{
    private Fenster window;
    private Maus mausi;    
    private Gegenstand[] object;
    private int punkte;
    private Stift pen;
    private Knopf kEnde = new Knopf();
    private Knopf punkteAnzeige  = new Knopf("Punkte: 0", 1650, 100, 100, 100);
    private static int WIDTH = 1600;
    private static int HEIGHT = 900;
    private static int objectCount = Hilfe.zufall(30, 60);
    private static int size = 50;
    private Bild background;


    public Main(){
        window= new Fenster(1600+200,900); //200 sind überstand für buttons und counter
        object = new Gegenstand[objectCount];
        mausi = new Maus();
        punkte =  0;
        pen = new Stift();
        // background = new Bild("img/background.png");
        // background.setzePosition(0, 0);
        // background.setzeGroesse(1600, 900);
        
        run();
        // window.getMeinJFrame();
        // Graphics2D g2 = window.
    }
    //willkommen im Schlumpfdorf
    // private void repaint(){
        // window.loescheAlles();
        // pen.bewegeBis(WIDTH, HEIGHT);
        // pen.zeichneLinie(WIDTH, 0);
        // pen.bewegeBis(1620, 100);
        // pen.schreibeText("Punkte: " + punkte);
    // }


    private void run(){
        for (int i = 0; i<objectCount; i++){
            int j = Hilfe.zufall(0,10);
            Vector vec = rand();
            if(j<2){object[i] = new Bombe(vec.x, vec.y, -10, size);}
            else if(j<8){object[i] = new Muell(vec.x, vec.y, 1, size);}
            else{object[i] = new Schatz(vec.x, vec.y, 25, size);}
        }
        // repaint();
        gameLoop();
    }


    private void gameLoop(){
        while(!kEnde.wurdeGedrueckt()){
            Hilfe.kurzePause();
            int mx = mausi.hPosition();
            int my = mausi.vPosition();


            //Willkommen im Schlumpfdorf//Willkommen im Schlumpfdorf//Willkommen im Schlumpfdorf//Willkommen im Schlumpfdorf//Willkommen im Schlumpfdorf//Willkommen im Schlumpfdorf//Willkommen im Schlumpfdorf//Willkommen im Schlumpfdorf//Willkommen im Schlumpfdorf//Willkommen im Schlumpfdorf
            if (mausi.istGedrueckt()){
                while (mausi.istGedrueckt()){Hilfe.kurzePause();}
                for (int i = 0; i<objectCount; ++i){
                    punkte += object[i].reagiereAufMaus(mx, my);
                }
                // repaint();
                punkteAnzeige.setzeText("Punkte: " +  punkte);


            }


        }
    }
    public record Vector(int x, int y){}
    private Vector rand(){
        return new Vector(Hilfe.zufall(0, WIDTH-size), Hilfe.zufall(0, HEIGHT-size)); //das dann immer für die koordinaten beim konstruieren der arrays
    }
}