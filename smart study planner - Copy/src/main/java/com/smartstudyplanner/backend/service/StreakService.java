package com.smartstudyplanner.backend.service;

import com.smartstudyplanner.backend.model.StudySessionLog;
import com.smartstudyplanner.backend.model.StudySessionLog.CompletionStatus;
import com.smartstudyplanner.backend.timer.SessionType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Calculates current and longest study streaks from completed focus sessions.
 */
public class StreakService {

    public int calculateCurrentStreak(List<StudySessionLog> sessions) {
        return calculateCurrentStreak(sessions, LocalDate.now());
    }

    public int calculateCurrentStreak(List<StudySessionLog> sessions, LocalDate referenceDate) {
        Set<LocalDate> studyDays = extractQualifyingStudyDays(sessions);
        if (studyDays.isEmpty()) {
            return 0;
        }

        LocalDate cursor;
        if (studyDays.contains(referenceDate)) {
            cursor = referenceDate;
        } else if (studyDays.contains(referenceDate.minusDays(1))) {
            cursor = referenceDate.minusDays(1);
        } else {
            return 0;
        }

        int streak = 0;
        while (studyDays.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    public int calculateLongestStreak(List<StudySessionLog> sessions) {
        Set<LocalDate> studyDays = extractQualifyingStudyDays(sessions);
        if (studyDays.isEmpty()) {
            return 0;
        }

        List<LocalDate> sortedDays = new ArrayList<>(studyDays);
        Collections.sort(sortedDays);

        int longest = 1;
        int current = 1;
        for (int i = 1; i < sortedDays.size(); i++) {
            if (sortedDays.get(i).equals(sortedDays.get(i - 1).plusDays(1))) {
                current++;
                if (current > longest) {
                    longest = current;
                }
            } else {
                current = 1;
            }
        }
        return longest;
    }

    public Set<LocalDate> extractQualifyingStudyDays(List<StudySessionLog> sessions) {
        Set<LocalDate> days = new TreeSet<>();
        if (sessions == null) {
            return days;
        }
        for (StudySessionLog log : sessions) {
            if (log != null
                    && log.getSessionType() == SessionType.FOCUS
                    && log.getCompletionStatus() == CompletionStatus.COMPLETED
                    && log.getStartTime() != null) {
                days.add(log.getStartTime().toLocalDate());
            }
        }
        return days;
    }
}
