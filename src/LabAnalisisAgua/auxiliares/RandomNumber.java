package LabAnalisisAgua.auxiliares;
import java.util.Random;


public class RandomNumber {
    public RandomNumber() {}

    public static int random(int min, int max) {
        Random random = new Random();
        if (min < max) {
            return random.nextInt(max - min + 1) + min;
        } else {
            return random.nextInt(min - max + 1) + max;
        }
    }
}
