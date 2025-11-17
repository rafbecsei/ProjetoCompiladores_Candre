import java.util.Scanner;

public class Code {
public static void main(String[] args) {
int  x = 0 ;
int  y = 0 ;
int  z = 0 ;
int  w = 0 ;
int  resultado = 0 ;
System.out.println ( "digite o primeiro valor:" ) ;
Scanner sc = new Scanner(System.in);
 x = sc.nextInt()  ;
System.out.println ( "digite o segundo valor:" ) ;
 y = sc.nextInt()  ;
System.out.println ( "digite o terceiro valor:" ) ;
 z = sc.nextInt()  ;
System.out.println ( "digite o quarto valor:" ) ;
 w = sc.nextInt()  ;
resultado = ( x + y ) * z - w ;
System.out.println ( resultado ) ;
}
}