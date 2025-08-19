/**
 * Copyright (c) 2025 Sami Menik, PhD. All rights reserved.
 * 
 * Unauthorized copying of this file, via any medium, is strictly prohibited.
 * This software is provided "as is," without warranty of any kind.
 */
package cs2725.examples;

import cs2725.api.List;
import cs2725.api.Map;
import cs2725.api.df.ColumnAggregate;
import cs2725.api.df.DataFrame;
import cs2725.api.df.Series;
import cs2725.impl.ArrayList;
import cs2725.impl.HashMap;
import cs2725.impl.df.DataFrameImpl;
import cs2725.impl.df.SeriesImpl;

/**
 * This class must be used to demonstrate the completed DataFrame project.
 */
public class DataFrameDemo {

        public static void main(String[] args) {
                // Load data from a CSV file. After loading all columns are of type String.
                DataFrame dataFrame = new DataFrameImpl()
                        .readCsv("resources/movies.csv");
        
                // Convert the String columns to their appropriate types as needed.
                dataFrame = dataFrame.mapValues("Month", (v) -> Integer.parseInt(v), String.class, Integer.class)
                        .mapValues("Day", (v) -> Integer.parseInt(v), String.class, Integer.class)
                        .mapValues("Year", (v) -> Integer.parseInt(v), String.class, Integer.class)
                        .mapValues("Rating", (v) -> Integer.parseInt(v), String.class, Integer.class);
        
                
        
                // Todo: Project 2: To be implemented
                // Implement the demo according to the instructions in the project description.
                //Find top 10 highest rated movies 
                DataFrame titleRating = dataFrame.columns(List.of("Title", "Rating"));
        
                // Find the top 10 highest rated movies
                ColumnAggregate<Integer, Double> avgRatings = new ColumnAggregate<Integer, Double>("Rating", "AvgRating", (v) -> v.mean(), Integer.class, Double.class); 
                DataFrame avgTitles = dataFrame.groupBy("Title")
                        .aggregate(List.of(avgRatings));
         
                
                
                Series<Double> ratingSeries = avgTitles.getColumn("AvgRating", Double.class);
                Series<String> titleSeries = avgTitles.getColumn("Title", String.class);
        
                Map<String, Double> titleToRating = new HashMap<>();
        
                for (int i = 0; i < avgTitles.size(); i++) {
                titleToRating.put(titleSeries.get(i), ratingSeries.get(i));
                }
                
                List<Map.Entry<String, Double>> sortedEntries = new ArrayList<>();
                for (Map.Entry<String, Double> entry : titleToRating.entrySet()) {
                        sortedEntries.insertItem(entry);
                }
        
                sortedEntries.sort((a, b) -> b.getValue().compareTo(a.getValue()));
                
                System.out.println("DataFrame 1: 10 highest rated movies");
                System.out.printf("%-5s %-50s %-10s\n", "Rank", "Title", "Avg Rating");
                System.out.println("---------------------------------------------------------------");
                
                List<String> topTen = new ArrayList<>();
                for (int i = 0; i < Math.min(10, sortedEntries.size()); i++) {
                        Map.Entry<String, Double> entry = sortedEntries.getItem(i);
                        topTen.insertItem(entry.getKey()); 
                        System.out.printf("%-5d %-50s %-10.2f\n", i + 1, entry.getKey(), entry.getValue());
                }
                

                //part 2
        System.out.println();
        System.out.println("DataFrame 2: 10 highest rated movies by age group ");
        List<Boolean> mask = new ArrayList<>();
        Series<String> titles = dataFrame.getColumn("Title", String.class);

        for (int i = 0; i < titles.size(); i++) {
            boolean bool = false;
            for (int j = 0; j < topTen.size(); j++) {
                if (topTen.getItem(j).equals(titles.get(i))) {
                    bool = true;
                    break;
                } 
            }
            mask.insertItem(bool);
        }
            
        Series<Boolean> masks = new SeriesImpl<>(mask);
        DataFrame data = dataFrame.selectByMask(masks);
        data = data.columns(List.of("Title", "Age", "Rating"));
        
         
        Series<String> title = data.getColumn("Title", String.class);
        Series<String> age = data.getColumn("Age", String.class);
        Series<Integer> ratings = data.getColumn("Rating", Integer.class);
        List<String> comb = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            comb.insertItem(title.get(i) + ", " + age.get(i));
        }
        Series<String> titleAge = new SeriesImpl<>(comb);
        
        DataFrame df = new DataFrameImpl();
        df = df.addColumn("Title and Age", String.class, titleAge);
        df = df.addColumn("Ratings", Integer.class, ratings);

        
        //System.out.println(df);
        System.out.println("\n");

        ColumnAggregate<Integer, Double> average = new ColumnAggregate<Integer, Double>("Ratings", "AvgRating By Age Group", (v) -> {
                List<Integer> rate = new ArrayList<>();
                for (int i = 0; i < v.size(); i++) {
                    //rate.insertItem(5);
                    rate.insertItem(ratings.get(v.index().getItem(i)));
                }
                Series<Integer> s = new SeriesImpl(rate);
                return s.mean();
            }, Integer.class, Double.class); 
        df = df.groupBy("Title and Age").aggregate(List.of(average));
        System.out.println(df);
            }
        
}
