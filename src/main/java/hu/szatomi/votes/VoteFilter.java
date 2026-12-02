package hu.szatomi.votes;

import java.time.LocalDate;
import java.util.function.Predicate;

public class VoteFilter {
    public static final String ALL_PARTIES = "All";

    public static boolean isValidRange(LocalDate from, LocalDate to) {
        return from == null || to == null || !to.isBefore(from);
    }

    public static Predicate<Vote> create(String name, String party, LocalDate from, LocalDate to) {
        String search = name.strip().toLowerCase();

        return vote -> matchesName(vote, search)
                && (ALL_PARTIES.equals(party) || vote.getVotedParty().equals(party))
                && (from == null || !vote.getBirthday().isBefore(from))
                && (to == null || !vote.getBirthday().isAfter(to));
    }

    private static boolean matchesName(Vote vote, String search) {
        String firstLast = (vote.getFirstName() + " " + vote.getLastName()).toLowerCase();
        String lastFirst = (vote.getLastName() + " " + vote.getFirstName()).toLowerCase();

        return firstLast.contains(search) || lastFirst.contains(search);
    }
}
