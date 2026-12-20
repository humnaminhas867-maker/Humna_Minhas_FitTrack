package com.example.fittrack;

/**
 * Small helper class that keeps the BMI category data in one place.
 * Index: 0 = Underweight, 1 = Normal, 2 = Overweight, 3 = Obese
 */
public class BmiUtils {

    // Colour of each category (defined in colors.xml)
    public static final int[] CATEGORY_COLORS = {
            R.color.bmi_underweight,
            R.color.bmi_normal,
            R.color.bmi_overweight,
            R.color.bmi_obese
    };

    // Tips of each category (string-array in strings.xml)
    public static final int[] TIP_ARRAYS = {
            R.array.tips_underweight,
            R.array.tips_normal,
            R.array.tips_overweight,
            R.array.tips_obese
    };

    /** Returns the category index for a BMI value. */
    public static int getCategoryIndex(double bmi) {
        if (bmi < 18.5) {
            return 0;
        } else if (bmi < 25) {
            return 1;
        } else if (bmi < 30) {
            return 2;
        } else {
            return 3;
        }
    }
}
