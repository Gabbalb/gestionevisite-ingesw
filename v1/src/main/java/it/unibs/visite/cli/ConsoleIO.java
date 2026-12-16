package it.unibs.visite.cli;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Helper minimale per I/O testuale su stream.
 */
public class ConsoleIO {
    private final Scanner in;
    private final PrintStream out;

    public ConsoleIO(Scanner in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    public void println(String s) { out.println(s); }

    public String leggiTesto(String prompt) {
        out.print(prompt + ": ");
        return in.nextLine().trim();
    }

    public int leggiIntero(String prompt) {
        while (true) {
            out.print(prompt + ": ");
            String line = in.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                out.println("Inserire un numero intero valido.");
            }
        }
    }

    public List<String> leggiLista(String prompt) {
        String line = leggiTesto(prompt + " (separati da virgola)");
        return Arrays.stream(line.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
    }
}
