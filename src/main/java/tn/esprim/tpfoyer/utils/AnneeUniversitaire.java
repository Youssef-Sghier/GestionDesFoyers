package tn.esprim.tpfoyer.utils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public final class AnneeUniversitaire {
    private AnneeUniversitaire() {}

    public static LocalDate debut(LocalDate d) {
        int y = d.getMonthValue() >= 9 ? d.getYear() : d.getYear() - 1;
        return LocalDate.of(y, 9, 1);
    }
    public static LocalDate fin(LocalDate d) {
        return debut(d).plusYears(1).minusDays(1);
    }
    public static String libelle(LocalDate d) {          // "2026-2027"
        int y = debut(d).getYear();
        return y + "-" + (y + 1);
    }
    public static LocalDate toLocalDate(Date date) {
        return Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
    }
    public static Date toDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}