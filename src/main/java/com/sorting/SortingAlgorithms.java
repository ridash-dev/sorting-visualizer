package com.sorting;

import java.util.Arrays;

/**
 * A class containing basic sorting algorithms.
 * It is completely separated from the UI logic.
 */
public class SortingAlgorithms {

    /**
     * Bubble Sort manually implementation
     * Compares adjacent elements and swaps them if they are in the wrong order.
     * Records every swap step.
     */
    public static String bubbleSort(int[] arr) {
        StringBuilder steps = new StringBuilder();
        int n = arr.length;
        
        steps.append("Initial array: ").append(Arrays.toString(arr)).append("\n\n");
        
        // Outer loop for passes
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            
            // Inner loop for adjacent comparisons
            for (int j = 0; j < n - 1 - i; j++) {
                if (arr[j] > arr[j + 1]) {
                    // Swap arr[j] and arr[j+1]
                    int temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;
                    swapped = true;
                    
                    steps.append("Pass ").append(i + 1).append(" - Swapped ").append(temp).append(" and ").append(arr[j]).append(": ");
                    steps.append(Arrays.toString(arr)).append("\n");
                }
            }
            
            // If no two elements were swapped by inner loop, then break (Array is sorted)
            if (!swapped) break;
            steps.append("\n"); // add an empty line after every pass
        }
        
        steps.append("Sorted array: ").append(Arrays.toString(arr)).append("\n");
        return steps.toString();
    }

    /**
     * Selection Sort manually implementation
     * Finds the minimum element from the unsorted part and puts it at the beginning.
     * Records every step.
     */
    public static String selectionSort(int[] arr) {
        StringBuilder steps = new StringBuilder();
        int n = arr.length;
        
        steps.append("Initial array: ").append(Arrays.toString(arr)).append("\n\n");

        for (int i = 0; i < n - 1; i++) {
            int minIdx = i; // Assume current element is the minimum
            
            // Find the minimum element in unsorted array
            for (int j = i + 1; j < n; j++) {
                if (arr[j] < arr[minIdx]) {
                    minIdx = j;
                }
            }
            
            // Swap the found minimum element with the first element
            if (minIdx != i) {
                int temp = arr[minIdx];
                arr[minIdx] = arr[i];
                arr[i] = temp;
                
                steps.append("Step ").append(i + 1).append(" - Swapped ").append(arr[minIdx]).append(" with ").append(arr[i]).append(": ");
            } else {
                steps.append("Step ").append(i + 1).append(" - No swap needed: ");
            }
            steps.append(Arrays.toString(arr)).append("\n");
        }
        
        steps.append("\nSorted array: ").append(Arrays.toString(arr)).append("\n");
        return steps.toString();
    }

    /**
     * Insertion Sort manually implementation
     * Builds the final sorted array one item at a time.
     * Records every step.
     */
    public static String insertionSort(int[] arr) {
        StringBuilder steps = new StringBuilder();
        int n = arr.length;
        
        steps.append("Initial array: ").append(Arrays.toString(arr)).append("\n\n");

        for (int i = 1; i < n; i++) {
            int key = arr[i]; // Element to be inserted
            int j = i - 1;
            
            // Move elements of arr[0..i-1], that are greater than key,
            // to one position ahead of their current position
            while (j >= 0 && arr[j] > key) {
                arr[j + 1] = arr[j];
                j = j - 1;
            }
            arr[j + 1] = key;
            
            steps.append("Step ").append(i).append(" - Inserted ").append(key).append(" into correct position: ");
            steps.append(Arrays.toString(arr)).append("\n");
        }
        
        steps.append("\nSorted array: ").append(Arrays.toString(arr)).append("\n");
        return steps.toString();
    }
}
