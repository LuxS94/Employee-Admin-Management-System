package com.example.lab.utils;

import java.time.LocalDate;
import java.time.Period;

public class ValidationUtils {

    public static boolean isMaggiorenne(LocalDate nascita) {
        if (nascita == null) {
            return false;
        }
        return Period.between(nascita, LocalDate.now()).getYears() >= 18;
    }

    public static int getEta(LocalDate nascita) {
        if (nascita == null) {
            return 0;
        }
        return Period.between(nascita, LocalDate.now()).getYears();

    }

}
