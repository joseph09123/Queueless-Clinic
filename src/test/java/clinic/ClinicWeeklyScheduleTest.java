package clinic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ClinicWeeklyScheduleTest {
    @TempDir
    Path temporaryDirectory;

    private String previousDataDirectory;

    @BeforeEach
    void configureTemporaryStorage() {
        previousDataDirectory = System.getProperty("clinic.data.dir");
        System.setProperty("clinic.data.dir", temporaryDirectory.toString());
    }

    @AfterEach
    void restoreStorage() {
        if (previousDataDirectory == null) System.clearProperty("clinic.data.dir");
        else System.setProperty("clinic.data.dir", previousDataDirectory);
    }

    @Test
    void defaultsAreMondayThroughSaturdaySevenToFiveWithOneHourSlotsAndOneHourLunch() {
        ClinicWeeklyScheduleStore scheduleStore = new ClinicWeeklyScheduleStore();
        var days = scheduleStore.getSchedules();
        assertEquals(7, days.size());
        for (var day : days) {
            assertEquals(day.day() != DayOfWeek.SUNDAY, day.open());
            assertEquals(LocalTime.of(7, 0), day.openingTime());
            assertEquals(LocalTime.of(17, 0), day.closingTime());
            assertEquals(LocalTime.of(12, 0), day.lunchStart());
            assertEquals(LocalTime.of(13, 0), day.lunchEnd());
            assertEquals(60, day.durationMinutes());
            assertEquals(1, day.capacity());
        }
    }

    @Test
    void generatesWeeklySlotsAndExcludesLunchAndClosedSunday() {
        ClinicWeeklyScheduleStore scheduleStore = new ClinicWeeklyScheduleStore();
        ClinicService clinicService = new ClinicService();
        clinicService.setWeeklyScheduleStore(scheduleStore);

        LocalDate monday = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        var slots = clinicService.getAvailableSlots(monday, "General Checkup");

        assertEquals(9, slots.size());
        assertEquals(LocalTime.of(7, 0), slots.get(0).getStartTime());
        assertEquals(LocalTime.of(16, 0), slots.get(8).getStartTime());
        assertTrue(slots.stream().noneMatch(slot ->
                slot.getStartTime().isBefore(LocalTime.of(13, 0))
                        && slot.getEndTime().isAfter(LocalTime.NOON)));

        LocalDate sunday = monday.with(TemporalAdjusters.next(DayOfWeek.SUNDAY));
        assertTrue(clinicService.getAvailableSlots(sunday, "General Checkup").isEmpty());
    }
}
