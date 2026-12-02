package hu.szatomi.votes;

import java.time.LocalDate;
import java.time.Period;
import java.util.IntSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class VoteSummary {
    private final List<Vote> votes;
    private final IntSummaryStatistics ages;

    public VoteSummary(List<Vote> votes, LocalDate today) {
        this.votes = votes;
        this.ages = votes.stream()
                .mapToInt(vote -> Period.between(vote.getBirthday(), today).getYears())
                .summaryStatistics();
    }

    public int displayed() {
        return votes.size();
    }

    public String party(String party) {
        long count = votes.stream().filter(vote -> vote.getVotedParty().equals(party)).count();
        double percentage = votes.isEmpty() ? 0 : count * 100.0 / votes.size();

        return String.format(Locale.US, "%d (%.1f%%)", count, percentage);
    }

    public String averageAge() {
        return votes.isEmpty() ? "-" : String.valueOf(Math.round(ages.getAverage()));
    }

    public String youngest() {
        return votes.isEmpty() ? "-" : String.valueOf(ages.getMin());
    }

    public String oldest() {
        return votes.isEmpty() ? "-" : String.valueOf(ages.getMax());
    }

    public String mostCommonTown() {
        Map<String, Integer> towns = new LinkedHashMap<>();
        votes.forEach(vote -> towns.merge(vote.getTown(), 1, Integer::sum));

        String best = "-";
        int bestCount = 0;

        for (Map.Entry<String, Integer> town : towns.entrySet()) {
            if (town.getValue() > bestCount) {
                best = town.getKey();
                bestCount = town.getValue();
            }
        }

        return best;
    }
}
