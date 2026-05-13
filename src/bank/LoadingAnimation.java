package bank;

public class LoadingAnimation {
    public static void loading(){
        try{
            int i = 4;
            while(i != 0){
                System.out.print(".");
                Thread.sleep(450);
                i--;
            }
            System.out.println();

        }
        catch (InterruptedException e){
            System.out.println(e.getMessage());
        }
    }
}
