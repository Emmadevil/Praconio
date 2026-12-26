import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import static java.util.Map.Entry.comparingByValue;

public class LogProcessor {

    /*public LogProcessor(LogParser logParser) {
        this.logParser = logParser;
    }*/
    List<ParseResult> lineTreatment()
    {
        List<ParseResult> parseResults = new ArrayList<>();
        try(ExecutorService executor = Executors.newFixedThreadPool(3))
        {
            /*List<ParseResult> parse = logParser.readAccess();
            for (ParseResult parseResult : parse) {
                Callable<ParseResult> callable = ()->parseResult;

            }*/
            LogParser logParser = new LogParser();
            List<String> stringList = logParser.readAccess();
            List<List<String>>list = logParser.repartList(stringList);

            List<Callable<List<ParseResult>>> callable = List.of(
                    ()-> logParser.parseLine(list.get(0)),
                    ()-> logParser.parseLine(list.get(1)),
                    ()-> logParser.parseLine(list.get(2))
            );
           List<Future<List<ParseResult>>>futureList = executor.invokeAll(callable);
            //List<ParseResult> parseResult = futureList.get();
            for (Future<List<ParseResult>> future : futureList){
                parseResults.addAll(future.get());
            }
            for (ParseResult parses : parseResults){
                IO.println( parses.toString());
            }

        }
        catch (ExecutionException e) {
            IO.println("Erreur pendant l'exécution d'une tâche : "
                    + e.getCause().getMessage());
        }
        catch (InterruptedException  e){
            Thread.currentThread().interrupt();
        }
        catch (Exception e) {
            IO.println("Erreur de la création de ExecutorService "+e.getMessage());
        }
        return parseResults;
    }
    //Le nombre de ligne valide
    int countValidLine(List<ParseResult> parseResult){
        return parseResult.stream()
                .mapToInt(e->{
                    if (e.entry().isPresent()) {
                        return 1;
                    }
                    return 0;
                })
                .sum();
    }

    //Le nombre de ligne invalide
    int countInValidLine(List<ParseResult> parseResult){
        return parseResult.stream()
                .mapToInt(e->{
                    if (e.error().isPresent()) {
                        return 1;
                    }
                    return 0;
                }).sum();
    }

    //La durée totale des activités de chaque utilisateur
    Map<String, Long>totalDurationByUser(List<ParseResult> parseResult){
        return parseResult.stream()
                .filter(e-> e.entry().isPresent())
                .map(e->e.entry().get())
                .collect(Collectors.groupingBy(LogEntry::user, Collectors.summingLong(LogEntry::durationMs)));
    }

    //La durée moyenne des activités pour chaque action
    Map<Action, Double>averrageActivityByAction(List<ParseResult> parseResult){
        return parseResult.stream()
                .filter(e->e.entry().isPresent())
                .map(e->e.entry().get())
                .collect(Collectors.groupingBy(LogEntry::action, Collectors.averagingLong(LogEntry::durationMs)));
    }

    //L'activité plus longue
    Optional<LogEntry>maxLongActivity(List<ParseResult> parseResult){
        return parseResult.stream()
                .filter(e->e.entry().isPresent())
                .map(e-> e.entry().get())
                .max(Comparator.comparingLong(LogEntry::durationMs));
    }

    //Le nombe d'activité par action classé par ordre décroissant du nombre d'activité, puis par ordre alphabétique de l'action en cas d'égalité
    Map<Action, Long>activityByAction(List<ParseResult> parseResult){
        return parseResult.stream()
                .filter(e-> e.entry().isPresent())
                .map(e-> e.entry().get())
                .collect(Collectors.groupingBy(LogEntry::action, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<Action, Long>comparingByValue().reversed()
                        .thenComparing(e->e.getKey().name()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b)->a,
                        LinkedHashMap::new
                ));
    }

//    private final LogParser logParser;
}
