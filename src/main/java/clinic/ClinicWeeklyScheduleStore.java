package clinic;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ClinicWeeklyScheduleStore {
    public record DaySchedule(DayOfWeek day, boolean open, LocalTime openingTime, LocalTime closingTime,
                              LocalTime lunchStart, LocalTime lunchEnd, int durationMinutes, int capacity) {}

    private final List<DaySchedule> schedules = new ArrayList<>();

    public ClinicWeeklyScheduleStore() {
        load();
    }

    private synchronized void load() {
        List<List<String>> rows = ClinicCsvStore.read("weekly_schedule.csv");
        if (rows.isEmpty()) {
            for (DayOfWeek day : DayOfWeek.values()) {
                boolean open = day != DayOfWeek.SUNDAY;
                schedules.add(new DaySchedule(day, open, LocalTime.of(7, 0), LocalTime.of(17, 0),
                        LocalTime.of(12, 0), LocalTime.of(13, 0), 60, 1));
            }
            save();
            return;
        }
        for (List<String> row : rows) {
            if (row.size() < 8) continue;
            schedules.add(new DaySchedule(DayOfWeek.valueOf(row.get(0)), Boolean.parseBoolean(row.get(1)),
                    LocalTime.parse(row.get(2)), LocalTime.parse(row.get(3)), LocalTime.parse(row.get(4)),
                    LocalTime.parse(row.get(5)), Integer.parseInt(row.get(6)), Integer.parseInt(row.get(7))));
        }
        if (schedules.size() == 7 && schedules.stream().allMatch(item ->
                item.openingTime().equals(LocalTime.of(8, 0)) && item.closingTime().equals(LocalTime.of(17, 0))
                        && item.lunchStart().equals(LocalTime.of(12, 0)) && item.lunchEnd().equals(LocalTime.of(13, 0))
                        && item.durationMinutes() == 60)) {
            schedules.replaceAll(item -> new DaySchedule(item.day(), item.day() != DayOfWeek.SUNDAY,
                    LocalTime.of(7, 0), LocalTime.of(17, 0), LocalTime.of(12, 0), LocalTime.of(13, 0),
                    60, item.capacity()));
            save();
        }
        if (schedules.size() != 7) {
            schedules.clear();
            for (DayOfWeek day : DayOfWeek.values()) {
                boolean open = day != DayOfWeek.SUNDAY;
                schedules.add(new DaySchedule(day, open, LocalTime.of(7, 0), LocalTime.of(17, 0),
                        LocalTime.of(12, 0), LocalTime.of(13, 0), 60, 1));
            }
            save();
        }
    }

    public synchronized List<DaySchedule> getSchedules() {
        return schedules.stream().sorted(Comparator.comparing(DaySchedule::day)).toList();
    }

    public synchronized List<DaySchedule> update(List<DaySchedule> updated) {
        if (updated == null || updated.size() != 7) throw new IllegalArgumentException("Configure all seven days of the week.");
        boolean[] seen = new boolean[8];
        for (DaySchedule item : updated) {
            if (item == null || item.day() == null || seen[item.day().getValue()])
                throw new IllegalArgumentException("Each day of the week must appear exactly once.");
            seen[item.day().getValue()] = true;
            if (item.day() == DayOfWeek.SUNDAY && item.open())
                throw new IllegalArgumentException("ClinicQ is closed on Sundays. Only Monday through Saturday can be open.");
            if (item.openingTime() == null || item.closingTime() == null || item.lunchStart() == null || item.lunchEnd() == null)
                throw new IllegalArgumentException("Operating and lunch times are required for every day, including closed days.");
            if (item.durationMinutes() < 5 || item.durationMinutes() > 240)
                throw new IllegalArgumentException("Appointment duration must be between 5 and 240 minutes.");
            if (item.capacity() < 1 || item.capacity() > 500)
                throw new IllegalArgumentException("Appointment capacity must be between 1 and 500.");
            if (!item.open()) continue;
            if (!item.closingTime().isAfter(item.openingTime())
                    || !item.lunchStart().isAfter(item.openingTime())
                    || !item.lunchEnd().isAfter(item.lunchStart())
                    || !item.closingTime().isAfter(item.lunchEnd()))
                throw new IllegalArgumentException("For open days, lunch break must be inside the clinic's opening and closing times.");
            long morning = java.time.Duration.between(item.openingTime(), item.lunchStart()).toMinutes();
            long afternoon = java.time.Duration.between(item.lunchEnd(), item.closingTime()).toMinutes();
            if (morning % item.durationMinutes() != 0 || afternoon % item.durationMinutes() != 0)
                throw new IllegalArgumentException("Each clinic period before and after lunch must divide evenly by the appointment duration.");
        }
        schedules.clear();
        schedules.addAll(updated);
        save();
        return getSchedules();
    }

    private void save() {
        ClinicCsvStore.write("weekly_schedule.csv", "day,open,opening_time,closing_time,lunch_start,lunch_end,duration_minutes,capacity",
                schedules.stream().sorted(Comparator.comparing(DaySchedule::day)).map(s -> List.of(
                        s.day().name(), Boolean.toString(s.open()), s.openingTime().toString(), s.closingTime().toString(),
                        s.lunchStart().toString(), s.lunchEnd().toString(), Integer.toString(s.durationMinutes()),
                        Integer.toString(s.capacity()))).toList());
    }
}
