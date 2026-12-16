package it.unibs.visite;

import it.unibs.visite.cli.CliApp;
import it.unibs.visite.cli.ConsoleIO;
import it.unibs.visite.persistence.ArchivioDati;
import it.unibs.visite.persistence.ArchivioJson;
import it.unibs.visite.service.AuthService;
import it.unibs.visite.service.ConfigService;

import java.nio.file.Path;
import java.time.Clock;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Clock clock = Clock.systemDefaultZone();
        ArchivioDati archivio = new ArchivioJson(Path.of("data"), clock);
        AuthService auth = new AuthService(archivio);
        ConfigService config = new ConfigService(archivio, clock);
        ConsoleIO io = new ConsoleIO(new Scanner(System.in), System.out);
        new CliApp(io, auth, config).avvia();
    }
}
