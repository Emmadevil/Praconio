import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class LogParser {
    public List<String> readAccess()
    {
        Path path = Path.of("src", "access.log");
        List<String> list =  new ArrayList<>();
        try(Stream<String> files = Files.lines(path))
        {
            files.map(String::trim)
                    .forEach(list::add);
        }
        catch (IOException e) {
            IO.println("Lecture du fichier impossible "+e.getMessage());
        }
        return list;
    }

    List<List<String>> repartList(List<String> list)
    {
        List<List<String>> repart = new ArrayList<>();
        int taille  =  list.size();
        int debut = 0;
        for(int i = 0; i < 3; i++)
        {
            int nTaille = taille/3;
            if (i<taille%3) nTaille++;

            int fin = debut + nTaille;
            repart.add(new ArrayList<>(list.subList(debut, fin)));
            debut = fin;
        }
        return repart;
    }

    List<ParseResult>parseLine(List<String> lines){
        List<ParseResult> list = new ArrayList<>();

        lines.forEach(line -> {
            String[] fields = line.split("\\|");
            if (fields.length == 4){
                try{
                    LogEntry entry = new LogEntry(
                            Instant.parse(fields[0]),
                            fields[1],
                            Action.valueOf(fields[2]),
                            Long.parseLong(fields[3])
                    );
                    list.add(ParseResult.success(entry));
                }
                catch(Exception e){
                    ParseResult error = ParseResult.error("Erreur de lecture d'une ligne Raison : "+e.getMessage());
                    list.add(error);
                }
            }
            else {
                ParseResult error = ParseResult.error("Nombre de champs invalide");
                list.add(error);
            }
        });
        return list;
    }

    void main()
    {
        LogProcessor logProcessor = new LogProcessor();
        logProcessor.lineTreatment();
    }

}
