package cs2725.examples;

import java.util.Comparator;

import cs2725.api.List;
import cs2725.api.df.ColumnAggregate;
import cs2725.api.df.DataFrame;
import cs2725.impl.df.DataFrameImpl;



public class ExtraCredit {
    public static void main(String[] args) {
        DataFrame dataFrame = new DataFrameImpl().readCsv("resources/movies.csv");

        // Convert types
        dataFrame = dataFrame.mapValues("Year", (v) -> Integer.parseInt(v), String.class, Integer.class)
                            .mapValues("Rating", (v) -> Integer.parseInt(v), String.class, Integer.class);

        
        // Step 1: Group by Year and Genre — calculate average and std deviation
        ColumnAggregate<Integer, Double> avgRating = new ColumnAggregate<>(
            "Rating", "AvgRating", (g) -> g.mean(), Integer.class, Double.class
        );
        ColumnAggregate<Integer, Double> stdDevRating = new ColumnAggregate<>(
            "Rating", "StdDevRating", (g) -> g.std(), Integer.class, Double.class
        );

        // group by Year 
        DataFrame YearStats = dataFrame.groupBy("Year")
            .aggregate(List.of(avgRating, stdDevRating));

        System.out.println("year rating stats:");
        System.out.println(YearStats);

        

        //  Genre only — compute average standard deviation across years
        DataFrame genreStats = dataFrame.groupBy("Genres")
            .aggregate(List.of(avgRating, stdDevRating));

        System.out.println("Genre-year rating stats:");
        System.out.println(genreStats);


    
        ColumnAggregate<Double, Double> avgStdDevAcrossYears = new ColumnAggregate<>(
            "StdDevRating", "AvgStdDevAcrossYears", (g) -> g.mean(), Double.class, Double.class
        );

    
        DataFrame avgGenreStdDev = genreStats.groupBy("Genres")
            .aggregate(List.of(avgStdDevAcrossYears));

        System.out.println("Average Std Dev per genre (across years):");
        System.out.println(avgGenreStdDev);

        // get top 3 most consistent genres (i.e., lowest avg std dev)- lowest change from average
        DataFrame mostConsistentGenres = avgGenreStdDev
            .sortBy("AvgStdDevAcrossYears", Comparator.naturalOrder(), Double.class)
            .rows(0, 3);

        System.out.println("Top 3 most consistent genres by rating (lowest std dev):");
        System.out.println(mostConsistentGenres);
   
    }
}
