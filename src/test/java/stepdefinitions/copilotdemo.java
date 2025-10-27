package stepdefinitions;
import lombok.Getter;
import lombok.Setter;

public class copilotdemo {

    @Getter
    @Setter
    private int a;

    @Getter
    @Setter
    private int b;

    public static void main(String[] args) {
        System.out.println("Hello, Copilot!");
        System.out.println("Sum of two numbers is "+ Add(2,3));
    }

    public static int Add(int a,int b) {
        return a + b;
    }
}
