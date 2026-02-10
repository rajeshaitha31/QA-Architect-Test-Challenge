package utils;

import java.util.List;

public class PriceCalculator {

 public static double total(List<Double> prices) {
  return prices.stream().mapToDouble(Double::doubleValue).sum();
 }

 public static double tax(double total) {
  return Math.round(total * 0.08 * 100.0) / 100.0;
 }
}