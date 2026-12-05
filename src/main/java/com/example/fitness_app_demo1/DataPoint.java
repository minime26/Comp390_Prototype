package com.example.fitness_app_demo1;

/*
Description:
    Simply holds x,y points for graphing.

 */

public record DataPoint<T, T2>(T x, T2 y) {}

// int x() | int y()    - for line chart
// String x() | Double y()  - for bar chart (goals)
